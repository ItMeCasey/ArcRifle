package com.itmecasey.arcweapons.client;

import com.itmecasey.arcdriller.Augments;
import com.itmecasey.arcweapons.Chips;
import com.itmecasey.arcweapons.menu.WeaponSettingsMenu;
import com.itmecasey.barelycore.api.client.Canvas;
import com.itmecasey.barelycore.api.client.screen.CoreContainerScreen;
import com.itmecasey.barelycore.api.client.widget.ColorWheel;
import com.itmecasey.barelycore.api.client.widget.TextButton;
import com.itmecasey.barelycore.api.client.widget.ValueSlider;
import com.itmecasey.barelycore.api.theme.Theme.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Sneak and use with a weapon: its color, its volume, who it targets, a slider for each chip that can be turned down on this
 * weapon, and the fitted chips.
 */
public class WeaponSettingsScreen extends CoreContainerScreen<WeaponSettingsMenu> {
    private static final int WIDTH = 262;
    private static final int HEIGHT = 268;
    private static final int LABEL = 8;
    private static final int CONTROL = 64;
    private static final int WHEEL = 64;
    private static final int WHEEL_X = 176;

    private record Label(String setting, int y) {
    }

    private final List<Label> labels = new ArrayList<>();
    private TextButton targeting;

    public WeaponSettingsScreen(WeaponSettingsMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    /** What the weapon does now, with the settings; null once it has left the hand. */
    private Chips now() {
        return menu.chips(minecraft.player);
    }

    private void send(String setting, int value) {
        sendButton(WeaponSettingsMenu.button(setting, value));
    }

    private static Component name(String setting) {
        return Component.translatable("gui.arcweapons." + setting);
    }

    @Override
    protected void initWidgets() {
        labels.clear();
        targeting = null;
        if (now() == null) {
            return;
        }
        int y = panelTop() + 18;
        // the color has a column of its own on the right
        addRenderableWidget(new ColorWheel(panelLeft() + WHEEL_X, y + 12, WHEEL, () -> now() == null ? 0 : now().color(),
                rgb -> send("color", rgb), name("color")));
        addRenderableWidget(new TextButton(panelLeft() + WHEEL_X, y + 16 + ColorWheel.heightFor(WHEEL), ColorWheel.widthFor(WHEEL),
                name("color.default"), () -> send("color", WeaponSettingsMenu.OWN_COLOR)));
        if (now().fitted().getOrDefault("targeting", 0) > 0) {
            targeting = addRenderableWidget(new TextButton(panelLeft() + CONTROL, y, 104, Component.empty(), () -> send("targeting", 0)));
            labels.add(new Label("targeting", y + 2));
            y += 16;
        }
        addRenderableWidget(new ValueSlider(panelLeft() + CONTROL, y, 104, 0, 100, () -> now() == null ? 0 : Math.round(now().volume() * 100),
                v -> send("volume", v), name("volume")));
        labels.add(new Label("volume", y + 2));
        y += 14;
        y = slider(y, "range", 1, Chips::range);
        y = slider(y, "jumps", 0, Chips::chainHops);
        y = slider(y, "pierce", 0, Chips::pierceTargets);
        y = slider(y, "ricochet", 0, Chips::ricochets);
        y = slider(y, "overdrive", 0, Chips::overdrive);
        slider(y, "arrows", 1, Chips::arrows);
    }

    /** A slider from {@code least} to what the chips allow; none when they allow nothing to turn. */
    private int slider(int y, String setting, int least, ToIntFunction<Chips> value) {
        int most = value.applyAsInt(new Chips(now().weapon(), now().fitted()));
        if (most <= least) {
            return y;
        }
        addRenderableWidget(new ValueSlider(panelLeft() + CONTROL, y, 104, least, most,
                () -> now() == null ? least : value.applyAsInt(now()), v -> send(setting, v), name(setting)));
        labels.add(new Label(setting, y + 2));
        return y + 14;
    }

    @Override
    protected void updateWidgets() {
        if (targeting != null && now() != null) {
            targeting.setMessage(Component.translatable("gui.arcweapons.targeting." + now().targeting()));
        }
    }

    /** The name and level of the fitted chip under the mouse. */
    @Override
    protected void drawLabels(Canvas canvas, int mouseX, int mouseY) {
        super.drawLabels(canvas, mouseX, mouseY);
        Chips now = now();
        if (now == null) {
            return;
        }
        int index = 0;
        for (String augment : now.weapon().slots) {
            int level = now.fitted().getOrDefault(augment, 0);
            if (level <= 0) {
                continue;
            }
            int left = panelLeft() + LABEL + index % 9 * 18;
            int top = panelTop() + 146 + index / 9 * 18;
            if (mouseX >= left && mouseX < left + 18 && mouseY >= top && mouseY < top + 18) {
                Component chip = new ItemStack(Augments.chip(augment)).getHoverName();
                canvas.tooltip(List.of(level > 1 ? chip.copy().append(" " + level) : chip), mouseX, mouseY);
            }
            index++;
        }
    }

    @Override
    protected void drawBackground(Canvas canvas, int mouseX, int mouseY, float partialTick) {
        super.drawBackground(canvas, mouseX, mouseY, partialTick);
        int x = panelLeft() + LABEL;
        canvas.text(name("color"), panelLeft() + WHEEL_X, panelTop() + 20, canvas.color(Color.TEXT));
        for (Label label : labels) {
            canvas.text(name(label.setting()), x, label.y(), canvas.color(Color.TEXT));
        }
        Chips now = now();
        if (now == null) {
            return;
        }
        // the fitted chips, each with its level
        int index = 0;
        Map<String, Integer> chips = now.fitted();
        for (String augment : now.weapon().slots) {
            int level = chips.getOrDefault(augment, 0);
            if (level <= 0) {
                continue;
            }
            int left = x + index % 9 * 18;
            int top = panelTop() + 146 + index / 9 * 18;
            canvas.fakeItem(new ItemStack(Augments.chip(augment)), left, top);
            if (level > 1) {
                canvas.nextLayer();
                canvas.fill(left + 9, top + 7, left + 17, top + 17, 0xE0101016);
                canvas.shadowText(Component.literal(Integer.toString(level)), left + 11, top + 9, 0xFFFFFFFF);
            }
            index++;
        }
    }
}

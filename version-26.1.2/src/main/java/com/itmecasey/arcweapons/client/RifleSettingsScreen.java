package com.itmecasey.arcweapons.client;

import com.itmecasey.arcdriller.Augments;
import com.itmecasey.arcweapons.RifleNames;
import com.itmecasey.arcweapons.RifleUpgrades;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import com.itmecasey.arcweapons.menu.RifleSettingsMenu;
import com.itmecasey.barelycore.api.client.Canvas;
import com.itmecasey.barelycore.api.client.screen.CoreContainerScreen;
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

/** Shift and use with the rifle: volume, range, jumps and pierce, who it targets, and the fitted chips. */
public class RifleSettingsScreen extends CoreContainerScreen<RifleSettingsMenu> {
    private static final int WIDTH = 176;
    private static final int HEIGHT = 232;
    private static final int LABEL = 8;
    private static final int CONTROL = 68;

    private record Label(String setting, int y) {
    }

    private final List<Label> labels = new ArrayList<>();
    private TextButton targeting;

    public RifleSettingsScreen(RifleSettingsMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    private ItemStack rifle() {
        return menu.rifle(minecraft.player);
    }

    /** What the rifle does now, with the settings. */
    private RifleUpgrades now() {
        return ArcRifleItem.upgrades(rifle());
    }

    /** What the fitted chips allow, before anything is turned down. */
    private RifleUpgrades fitted() {
        return new RifleUpgrades(now().fitted());
    }

    private void send(String setting, int value) {
        sendButton(RifleSettingsMenu.button(setting, value));
    }

    private static Component name(String setting) {
        return Component.translatable("gui.arcweapons." + setting);
    }

    @Override
    protected void initWidgets() {
        labels.clear();
        int y = panelTop() + 18;
        targeting = null;
        if (now().fitted().getOrDefault("targeting", 0) > 0) {
            targeting = addRenderableWidget(new TextButton(panelLeft() + CONTROL, y, 100, Component.empty(), () -> send("targeting", 0)));
            labels.add(new Label("targeting", y + 2));
            y += 16;
        }
        addRenderableWidget(new ValueSlider(panelLeft() + CONTROL, y, 100, 0, 100, () -> Math.round(now().volume() * 100),
                v -> send("volume", v), name("volume")));
        labels.add(new Label("volume", y + 2));
        y += 14;
        y = slider(y, "range", 1, RifleUpgrades::range);
        y = slider(y, "jumps", 0, RifleUpgrades::chainHops);
        slider(y, "pierce", 0, RifleUpgrades::pierceTargets);
    }

    /** A slider from {@code least} to what the chips allow; none when they allow nothing to turn. */
    private int slider(int y, String setting, int least, ToIntFunction<RifleUpgrades> value) {
        int most = value.applyAsInt(fitted());
        if (most <= least) {
            return y;
        }
        addRenderableWidget(new ValueSlider(panelLeft() + CONTROL, y, 100, least, most,
                () -> value.applyAsInt(now()), v -> send(setting, v), name(setting)));
        labels.add(new Label(setting, y + 2));
        return y + 14;
    }

    @Override
    protected void updateWidgets() {
        if (targeting != null) {
            targeting.setMessage(Component.translatable("gui.arcweapons.targeting." + now().targeting()));
        }
    }

    @Override
    protected void drawBackground(Canvas canvas, int mouseX, int mouseY, float partialTick) {
        super.drawBackground(canvas, mouseX, mouseY, partialTick);
        int x = panelLeft() + LABEL;
        for (Label label : labels) {
            canvas.text(name(label.setting()), x, label.y(), canvas.color(Color.TEXT));
        }
        // the fitted chips, each with its level
        int index = 0;
        Map<String, Integer> chips = now().fitted();
        for (String augment : RifleNames.SLOTS) {
            int level = chips.getOrDefault(augment, 0);
            if (level <= 0) {
                continue;
            }
            int left = x + index % 9 * 18;
            int top = panelTop() + 110 + index / 9 * 18;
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

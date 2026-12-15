package com.itmecasey.arcrifle;

import com.itmecasey.arcdriller.item.UpgradeChipItem;
import com.itmecasey.arcrifle.item.ArcRifleItem;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;

/** Every item the mod adds. The chips are Arc Driller's {@link UpgradeChipItem}; the shared ones are Arc Driller's own. */
public final class ModContent {
    public static final String MODID = "arcrifle";

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    private static final Map<String, SoundEvent> SOUNDS = new LinkedHashMap<>();

    public static final SoundEvent SHOT = sound("rifle_shot");
    public static final SoundEvent JUMP = sound("chain_jump");
    public static final SoundEvent EMPTY = sound("rifle_empty");
    public static final SoundEvent LIFE_DRAW = sound("life_draw");

    public static final ArcRifleItem RIFLE;

    static {
        RIFLE = LoaderHooks.rifleFactory.apply(itemProps(RifleNames.RIFLE).stacksTo(1));
        ITEMS.put(RifleNames.RIFLE, RIFLE);
        for (String name : RifleNames.PARTS) {
            ITEMS.put(name, new Item(itemProps(name)));
        }
        // a stack of chips is one level a chip
        RifleNames.OWN.forEach((augment, levels) -> {
            String name = augment + "_upgrade";
            ITEMS.put(name, new UpgradeChipItem(itemProps(name).stacksTo(levels), augment));
        });
    }

    private ModContent() {
    }

    private static SoundEvent sound(String name) {
        SoundEvent event = SoundEvent.createVariableRangeEvent(id(name));
        SOUNDS.put(name, event);
        return event;
    }

    public static Map<String, SoundEvent> sounds() {
        return SOUNDS;
    }

    private static Item.Properties itemProps(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(name)));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public static Map<String, Item> items() {
        return ITEMS;
    }
}

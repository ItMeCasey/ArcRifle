package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.item.UpgradeChipItem;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;

/** Every item the mod adds. The chips are Arc Driller's {@link UpgradeChipItem}; the shared ones are Arc Driller's own. */
public final class ModContent {
    public static final String MODID = "arcweapons";

    /** What the player chose on the rifle's settings page: setting name to value. */
    public static final DataComponentType<Map<String, Integer>> SETTINGS = DataComponentType.<Map<String, Integer>>builder()
            .persistent(Codec.unboundedMap(Codec.STRING, Codec.INT))
            .networkSynchronized(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)).build();

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    private static final Map<String, SoundEvent> SOUNDS = new LinkedHashMap<>();

    public static final SoundEvent SHOT = sound("rifle_shot");
    public static final SoundEvent JUMP = sound("chain_jump");
    public static final SoundEvent EMPTY = sound("rifle_empty");
    public static final SoundEvent LIFE_DRAW = sound("life_draw");

    public static final ArcRifleItem RIFLE;

    static {
        RIFLE = LoaderHooks.rifleFactory.apply(new Item.Properties().stacksTo(1));
        ITEMS.put(RifleNames.RIFLE, RIFLE);
        for (String name : RifleNames.PARTS) {
            ITEMS.put(name, new Item(new Item.Properties()));
        }
        // a stack of chips is one level a chip
        RifleNames.OWN.forEach((augment, levels) -> {
            String name = augment + "_upgrade";
            ITEMS.put(name, new UpgradeChipItem(new Item.Properties().stacksTo(levels), augment));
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

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static Map<String, Item> items() {
        return ITEMS;
    }
}

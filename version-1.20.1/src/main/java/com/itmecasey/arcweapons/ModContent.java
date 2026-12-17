package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.StackData;
import com.itmecasey.arcdriller.item.UpgradeChipItem;
import com.itmecasey.arcweapons.item.ArcBowItem;
import com.itmecasey.arcweapons.item.ArcGunItem;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import com.itmecasey.arcweapons.item.ArcSwordItem;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import com.mojang.serialization.Codec;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;

/** Every item the mod adds. The chips are Arc Driller's {@link UpgradeChipItem}; the shared ones are Arc Driller's own. */
public final class ModContent {
    public static final String MODID = "arcweapons";

    /** What the player chose on a weapon's settings page: setting name to value, kept in the stack's NBT. */
    public static final StackData<Map<String, Integer>> SETTINGS = new StackData<>("arcweapons_settings",
            Codec.unboundedMap(Codec.STRING, Codec.INT));
    /** Shots left in a pistol's or an SMG's magazine; none while absent. */
    public static final StackData<Integer> AMMO = new StackData<>("arcweapons_ammo", Codec.INT);
    /** Ticks left of the reload a gun is doing; absent while it is not reloading. */
    public static final StackData<Integer> RELOAD = new StackData<>("arcweapons_reload", Codec.INT);

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    private static final Map<String, SoundEvent> SOUNDS = new LinkedHashMap<>();

    static {
        WeaponNames.SOUNDS.forEach(name -> SOUNDS.put(name, SoundEvent.createVariableRangeEvent(id(name))));
    }

    public static final ArcRifleItem RIFLE;
    public static final ArcGunItem PISTOL;
    public static final ArcGunItem SMG;
    public static final ArcBowItem BOW;
    public static final ArcSwordItem SWORD;
    public static final Item ENERGY_CELL;

    static {
        RIFLE = new ArcRifleItem(weaponProps());
        PISTOL = LoaderHooks.gunFactory.apply(weaponProps(), Weapon.PISTOL);
        SMG = LoaderHooks.gunFactory.apply(weaponProps(), Weapon.SMG);
        BOW = new ArcBowItem(weaponProps());
        SWORD = new ArcSwordItem(weaponProps());
        for (ArcWeaponItem weapon : new ArcWeaponItem[] {RIFLE, PISTOL, SMG, BOW, SWORD}) {
            ITEMS.put(weapon.weapon().item, weapon);
        }
        for (String name : WeaponNames.PARTS) {
            ITEMS.put(name, new Item(new Item.Properties()));
        }
        ENERGY_CELL = ITEMS.get("energy_cell");
        // a stack of chips is one level a chip
        WeaponNames.OWN.forEach((augment, levels) ->
                ITEMS.put(augment + "_upgrade", new UpgradeChipItem(new Item.Properties().stacksTo(levels), augment)));
    }

    private ModContent() {
    }

    public static SoundEvent sound(String name) {
        return SOUNDS.get(name);
    }

    public static Map<String, SoundEvent> sounds() {
        return SOUNDS;
    }

    private static Item.Properties weaponProps() {
        return new Item.Properties().stacksTo(1);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }

    public static Map<String, Item> items() {
        return ITEMS;
    }
}

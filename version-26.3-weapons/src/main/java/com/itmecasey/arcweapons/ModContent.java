package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.item.UpgradeChipItem;
import com.itmecasey.arcweapons.item.ArcBowItem;
import com.itmecasey.arcweapons.item.ArcGunItem;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import com.itmecasey.arcweapons.item.ArcSwordItem;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.UseEffects;

/** Every item the mod adds. The chips are Arc Driller's {@link UpgradeChipItem}; the shared ones are Arc Driller's own. */
public final class ModContent {
    public static final String MODID = "arcweapons";

    /** What the player chose on a weapon's settings page: setting name to value. */
    public static final DataComponentType<Map<String, Integer>> SETTINGS = DataComponentType.<Map<String, Integer>>builder()
            .persistent(Codec.unboundedMap(Codec.STRING, Codec.INT))
            .networkSynchronized(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)).build();
    /** Shots left in a pistol's or an SMG's magazine; none while absent. */
    public static final DataComponentType<Integer> AMMO = DataComponentType.<Integer>builder()
            .persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build();
    /** Ticks left of the reload a gun is doing; absent while it is not reloading. */
    public static final DataComponentType<Integer> RELOAD = DataComponentType.<Integer>builder()
            .persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build();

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
        RIFLE = new ArcRifleItem(weaponProps(Weapon.RIFLE));
        PISTOL = LoaderHooks.gunFactory.apply(weaponProps(Weapon.PISTOL), Weapon.PISTOL);
        // full auto is held down like a bow, but must not slow the player to a crawl
        SMG = LoaderHooks.gunFactory.apply(weaponProps(Weapon.SMG).component(DataComponents.USE_EFFECTS, new UseEffects(true, false, 0.8F)), Weapon.SMG);
        BOW = new ArcBowItem(weaponProps(Weapon.BOW));
        SWORD = new ArcSwordItem(weaponProps(Weapon.SWORD).attributes(ArcSwordItem.attributes())
                // the game only tells an item about a hit it landed if the item is a weapon
                .component(DataComponents.WEAPON, new net.minecraft.world.item.component.Weapon(0)));
        for (ArcWeaponItem weapon : new ArcWeaponItem[] {RIFLE, PISTOL, SMG, BOW, SWORD}) {
            ITEMS.put(weapon.weapon().item, weapon);
        }
        for (String name : WeaponNames.PARTS) {
            ITEMS.put(name, new Item(itemProps(name)));
        }
        ENERGY_CELL = ITEMS.get("energy_cell");
        // a stack of chips is one level a chip
        WeaponNames.OWN.forEach((augment, levels) -> {
            String name = augment + "_upgrade";
            ITEMS.put(name, new UpgradeChipItem(itemProps(name).stacksTo(levels), augment));
        });
    }

    private ModContent() {
    }

    public static SoundEvent sound(String name) {
        return SOUNDS.get(name);
    }

    public static Map<String, SoundEvent> sounds() {
        return SOUNDS;
    }

    private static Item.Properties weaponProps(Weapon weapon) {
        return itemProps(weapon.item).stacksTo(1);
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

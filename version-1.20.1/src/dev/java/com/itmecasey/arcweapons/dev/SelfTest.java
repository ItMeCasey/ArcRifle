package com.itmecasey.arcweapons.dev;

import com.itmecasey.arcdriller.Augments;
import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcdriller.menu.AssemblyTableMenu;
import com.itmecasey.arcweapons.Blade;
import com.itmecasey.arcweapons.Bolts;
import com.itmecasey.arcweapons.Chips;
import com.itmecasey.arcweapons.Guns;
import com.itmecasey.arcweapons.Menus;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.PlasmaArrows;
import com.itmecasey.arcweapons.RifleShot;
import com.itmecasey.arcweapons.ScriptReads;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponNames;
import com.itmecasey.arcweapons.WeaponRules;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import com.itmecasey.arcweapons.client.QuadRotation;
import com.itmecasey.arcweapons.item.ArcSwordItem;
import com.itmecasey.arcweapons.menu.WeaponSettingsMenu;
import com.itmecasey.barelycore.api.compat.BarelyCoreEnergyStorage;
import com.itmecasey.barelycore.api.compat.BarelyCoreTransfers;
import com.itmecasey.barelycore.api.event.BarelyCoreEvents;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Headless server check of all five weapons, run once at server start. Ends with {@code SELFTEST DONE failures=N} and stops the server. */
public final class SelfTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("ArcWeapons");
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;
    private static int failures;
    private static ServerPlayer fake;

    private SelfTest() {
    }

    public static void install() {
        BarelyCoreEvents.serverStarted(server -> {
            try {
                run(server);
            } catch (RuntimeException | LinkageError ex) {
                LOGGER.error("self test crashed", ex);
                check("no_crash", false);
            }
            LOGGER.info("SELFTEST DONE failures={}", failures);
            server.halt(false);
        });
    }

    /** A player that is never added to the world; its connection just collects packets. */
    private static ServerPlayer fakePlayer(ServerLevel level) {
        if (fake == null) {
            var profile = new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("arcweapons-selftest".getBytes()), "ArcWeaponsTest");
            fake = new ServerPlayer(level.getServer(), level, profile);
            fake.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),
                    new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), fake);
        }
        fake.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        return fake;
    }

    private static void check(String name, boolean ok) {
        if (!ok) {
            failures++;
        }
        LOGGER.info("SELFTEST {} {}", ok ? "PASS" : "FAIL", name);
    }

    private static ItemStack chip(String augment, int count) {
        return new ItemStack(Augments.chip(augment), count);
    }

    private static ArcWeaponItem item(Weapon weapon) {
        return (ArcWeaponItem) ModContent.items().get(weapon.item);
    }

    /** A weapon with these chips, full of energy or of rounds. */
    private static ItemStack make(ServerLevel level, Weapon weapon, Map<String, Integer> augments) {
        ItemStack stack = new ItemStack(item(weapon));
        item(weapon).applyAugments(stack, augments, level.registryAccess());
        if (weapon.usesCells()) {
            ModContent.AMMO.set(stack, new Chips(weapon, augments).magazine());
        } else {
            ArcDrillItem.setEnergy(stack, Integer.MAX_VALUE);
        }
        return stack;
    }

    private static <T extends LivingEntity> T spawn(ServerLevel level, EntityType<T> type, double x, double y, double z) {
        // a mob far down the line stands in another chunk, which has to be loaded first
        level.getChunk(BlockPos.containing(x, y, z));
        T mob = type.create(level);
        mob.setPos(x, y, z);
        if (mob instanceof net.minecraft.world.entity.Mob m) {
            m.setNoAi(true);
        }
        mob.setHealth(mob.getMaxHealth());
        level.addFreshEntity(mob);
        return mob;
    }

    private static float lost(LivingEntity mob) {
        return mob.getMaxHealth() - mob.getHealth();
    }

    private static boolean unhurt(LivingEntity mob) {
        return mob.getHealth() == mob.getMaxHealth();
    }

    private static void face(ServerPlayer player, float yaw, float pitch) {
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
        player.yHeadRotO = yaw;
        player.yRotO = yaw;
        player.xRotO = pitch;
    }

    private static void run(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = level.getSharedSpawnPos().atY(200);
        level.getChunk(base);
        ServerPlayer player = fakePlayer(level);
        player.setPos(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        face(player, 0.0F, 0.0F);
        player.getInventory().clearContent();

        names(level);
        rotations();
        table(level, player, base);
        crafting(server, player);
        settings(level, player);
        power(level, player, base);
        heldEnergy(level, player);
        hands(player);
        rifle(level, player, base);
        magazine(level, player, base);
        pistol(level, player, base);
        ricochet(level, player, base);
        smg(level, player, base);
        bow(level, player, base);
        sword(level, player, base);
        parry(level, player, base);
        reads(level, player);
    }

    private static void names(ServerLevel level) {
        boolean all = true;
        for (String name : WeaponNames.ITEMS) {
            all &= BuiltInRegistries.ITEM.containsKey(ModContent.id(name)) && BuiltInRegistries.ITEM.get(ModContent.id(name)) == ModContent.items().get(name);
        }
        check("names_match_content", all);
        boolean sounds = true;
        for (String name : WeaponNames.SOUNDS) {
            sounds &= BuiltInRegistries.SOUND_EVENT.containsKey(ModContent.id(name));
        }
        check("sounds_registered", sounds);
        check("arc_effects_is_loaded", com.itmecasey.barelycore.api.compat.BarelyCoreMods.isLoaded("arceffects"));
        // only in a run with ModJS installed (-PmodjsJar=<jar>)
        String probe = ModJsProbe.run();
        if (probe != null) {
            LOGGER.info("ModJS probe: {}", probe.isEmpty() ? "ok" : probe);
            check("modjs_global_and_events", probe.isEmpty());
        }
        if (java.nio.file.Files.exists(level.getServer().getServerDirectory().toPath().resolve("modjs/server_scripts/arcweapons_check.js"))) {
            check("modjs_recipe_added", level.getServer().getRecipeManager()
                    .byKey(new net.minecraft.resources.ResourceLocation("arctest", "rifle_dirt")).isPresent());
        }
        boolean recipes = true;
        for (String name : WeaponNames.ITEMS) {
            boolean here = level.getServer().getRecipeManager().byKey(ModContent.id("assembly/" + name)).isPresent();
            if (!here) {
                LOGGER.info("missing recipe {}", name);
            }
            recipes &= here;
        }
        check("assembly_recipes_load", recipes);
        boolean stacks = true;
        for (var own : WeaponNames.OWN.entrySet()) {
            stacks &= new ItemStack(ModContent.items().get(own.getKey() + "_upgrade")).getMaxStackSize() == own.getValue();
        }
        check("chips_stack_to_their_levels", stacks);
    }

    /** Each weapon goes in the bay, shows its own chip slots, takes each of its chips and refuses the ones it does not take. */
    private static void table(ServerLevel level, ServerPlayer player, BlockPos pos) {
        List<String> every = new ArrayList<>(WeaponNames.SHARED);
        every.addAll(WeaponNames.OWN.keySet());
        for (Weapon weapon : Weapon.values()) {
            String key = weapon.key();
            player.getInventory().clearContent();
            AssemblyTableMenu menu = new AssemblyTableMenu(1, player.getInventory(), ContainerLevelAccess.create(level, pos));
            check(key + "_goes_in_the_bay", menu.getSlot(AssemblyTableMenu.DRILL_SLOT).mayPlace(new ItemStack(item(weapon))));
            menu.getSlot(AssemblyTableMenu.DRILL_SLOT).set(new ItemStack(item(weapon)));
            check(key + "_table_shows_its_chips", menu.augments().equals(weapon.slots) && weapon.slots.size() <= 12);
            boolean takes = true;
            boolean refuses = true;
            for (int i = 0; i < weapon.slots.size(); i++) {
                takes &= menu.getSlot(AssemblyTableMenu.FIRST_CHIP + i).mayPlace(chip(weapon.slots.get(i), 1));
            }
            for (String augment : every) {
                if (!weapon.slots.contains(augment)) {
                    for (int i = 0; i < weapon.slots.size(); i++) {
                        refuses &= !menu.getSlot(AssemblyTableMenu.FIRST_CHIP + i).mayPlace(chip(augment, 1));
                    }
                }
            }
            check(key + "_takes_each_of_its_chips", takes);
            check(key + "_refuses_the_other_chips", refuses);
            int looting = weapon.slots.indexOf("looting");
            int life = weapon.slots.indexOf("life_draw");
            menu.getSlot(AssemblyTableMenu.FIRST_CHIP + looting).set(chip("looting", 2));
            menu.getSlot(AssemblyTableMenu.FIRST_CHIP + life).set(chip("life_draw", 3));
            ItemStack held = menu.getSlot(AssemblyTableMenu.DRILL_SLOT).getItem();
            check(key + "_fitting_writes_the_weapon", Map.of("looting", 2, "life_draw", 3).equals(com.itmecasey.arcdriller.ModContent.AUGMENTS.get(held)));
            ItemStack preview = item(weapon).previewStack(held);
            check(key + "_preview_is_a_marked_copy", preview != held && preview.getTag().getInt("CustomModelData") == 1
                    && item(weapon).fittedAugments(preview).equals(item(weapon).fittedAugments(held))
                    && (held.getTag() == null || !held.getTag().contains("CustomModelData")));
            check(key + "_looting_chip_is_the_enchantment", EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MOB_LOOTING, held) == 2);
            if (weapon != Weapon.RIFLE) {
                check(key + "_every_chip_has_model_parts", everyChipShows(level, weapon));
            }
            menu.clickMenuButton(player, AssemblyTableMenu.EJECT);
            check(key + "_eject_returns_it", player.getInventory().countItem(item(weapon)) == 1);
            menu.removed(player);
        }
        player.getInventory().clearContent();
    }

    /**
     * With every chip fitted at its top level the stack carries each level, and there is a model file for every level of every
     * slot: as held, in the table's picture and, for the bow and the sword, in the cradle. No model keeps an element rotation this
     * version cannot load, and every rotation taken out of one is listed.
     */
    private static boolean everyChipShows(ServerLevel level, Weapon weapon) {
        Map<String, Integer> all = new java.util.HashMap<>();
        weapon.slots.forEach(name -> all.put(name, WeaponNames.maxLevel(name)));
        ItemStack stack = new ItemStack(item(weapon));
        item(weapon).applyAugments(stack, all, level.registryAccess());
        if (!all.equals(item(weapon).fittedAugments(stack))) {
            return false;
        }
        List<String> paths = new ArrayList<>(List.of(weapon.item, "preview/" + weapon.item));
        boolean docks = weapon == Weapon.BOW || weapon == Weapon.SWORD;
        if (docks) {
            paths.add(weapon.item + "_dock");
        }
        if (weapon == Weapon.BOW) {
            for (int stage = 0; stage < 3; stage++) {
                paths.add("arc_bow_pulling_" + stage);
            }
        }
        for (String name : weapon.slots) {
            for (int t = 1; t <= WeaponNames.maxLevel(name); t++) {
                paths.add("augment/" + weapon.item + "/" + name + "_" + t);
                paths.add("preview/augment/" + weapon.item + "/" + name + "_" + t);
                if (docks) {
                    paths.add("augment/" + weapon.item + "_dock/" + name + "_" + t);
                }
            }
        }
        com.google.gson.JsonElement listed = json("/assets/arcweapons/arc_rotations.json");
        if (listed == null) {
            return false;
        }
        for (String path : paths) {
            com.google.gson.JsonElement model = json("/assets/arcweapons/models/item/" + path + ".json");
            if (model == null) {
                LOGGER.info("missing model {}", path);
                return false;
            }
            var elements = model.getAsJsonObject().getAsJsonArray("elements");
            if (elements == null) {
                continue;
            }
            for (var element : elements) {
                var object = element.getAsJsonObject();
                if (object.has("rotation")) {
                    double angle = Math.abs(object.getAsJsonObject("rotation").get("angle").getAsDouble());
                    if (angle != 0 && angle != 22.5 && angle != 45) {
                        LOGGER.info("model {} keeps a rotation of {}", path, angle);
                        return false;
                    }
                }
                for (var face : object.getAsJsonObject("faces").entrySet()) {
                    var tint = face.getValue().getAsJsonObject().get("tintindex");
                    if (tint != null && (tint.getAsInt() < 1000 || tint.getAsInt() - 1000 >= listed.getAsJsonArray().size())) {
                        LOGGER.info("model {} names a rotation that is not listed", path);
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static com.google.gson.JsonElement json(String path) {
        try (var in = SelfTest.class.getResourceAsStream(path)) {
            return in == null ? null : com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            return null;
        }
    }

    /** The rotations the model format cannot hold are put back on the baked corners by this. */
    private static void rotations() {
        float[] z = new QuadRotation(2, 90, 8, 8, 8).apply(1.0F, 0.5F, 0.25F);
        check("rotation_about_z", Math.abs(z[0] - 0.5F) < 1e-5 && Math.abs(z[1] - 1.0F) < 1e-5 && Math.abs(z[2] - 0.25F) < 1e-5);
        float[] x = new QuadRotation(0, 90, 8, 8, 8).apply(0.25F, 1.0F, 0.5F);
        check("rotation_about_x", Math.abs(x[0] - 0.25F) < 1e-5 && Math.abs(x[1] - 0.5F) < 1e-5 && Math.abs(x[2] - 1.0F) < 1e-5);
        float[] y = new QuadRotation(1, 90, 8, 8, 8).apply(0.5F, 0.25F, 1.0F);
        check("rotation_about_y", Math.abs(y[0] - 1.0F) < 1e-5 && Math.abs(y[1] - 0.25F) < 1e-5 && Math.abs(y[2] - 0.5F) < 1e-5);
    }

    /** Every item the mod adds is built on the Assembly Table from exactly what its recipe asks for. */
    private static void crafting(MinecraftServer server, ServerPlayer player) {
        for (String name : WeaponNames.ITEMS) {
            player.getInventory().clearContent();
            var id = ModContent.id("assembly/" + name);
            var holder = server.getRecipeManager().byKey(id);
            if (holder.isEmpty() || !(holder.get() instanceof com.itmecasey.arcdriller.recipe.AssemblyRecipe recipe)) {
                check("crafts_" + name, false);
                continue;
            }
            boolean refusedEmpty = !AssemblyTableMenu.build(player, id);
            int slot = 0;
            for (var counted : recipe.ingredients()) {
                player.getInventory().setItem(slot++, new ItemStack(counted.ingredient().getItems()[0].getItem(), counted.count()));
            }
            boolean built = AssemblyTableMenu.build(player, id);
            int made = name.equals("energy_cell") ? 8 : 1;
            int all = 0;
            for (ItemStack stack : player.getInventory().items) {
                all += stack.getCount();
            }
            check("crafts_" + name, refusedEmpty && built && player.getInventory().countItem(ModContent.items().get(name)) == made && all == made);
        }
        player.getInventory().clearContent();
    }

    /** Each weapon's settings page changes that weapon: volume, color and back, and the sliders that apply to it. */
    private static void settings(ServerLevel level, ServerPlayer player) {
        for (Weapon weapon : Weapon.values()) {
            String key = weapon.key();
            player.getInventory().clearContent();
            ItemStack held = make(level, weapon, Map.of("targeting", 1, "chain_arc", 5, "range", 5, "pierce", 5,
                    "ricochet", 3, "overdrive", 5, "multishot", 3));
            player.setItemInHand(HAND, held);
            var menu = new WeaponSettingsMenu(2, player.getInventory());
            check(key + "_starts_in_its_own_color", item(weapon).chips(held).color() == weapon.defaultColor);
            menu.clickMenuButton(player, WeaponSettingsMenu.button("volume", 40));
            menu.clickMenuButton(player, WeaponSettingsMenu.button("color", 0x4A58E8));
            check(key + "_volume_setting", Math.abs(item(weapon).chips(held).volume() - 0.4F) < 0.01F);
            check(key + "_color_setting", item(weapon).chips(held).color() == 0x4A58E8);
            menu.clickMenuButton(player, WeaponSettingsMenu.button("color", WeaponSettingsMenu.OWN_COLOR));
            check(key + "_color_goes_back", item(weapon).chips(held).color() == weapon.defaultColor);
            menu.clickMenuButton(player, WeaponSettingsMenu.button("targeting", 0));
            check(key + "_targeting_cycles", item(weapon).chips(held).hostileLock());
            switch (weapon) {
                case RIFLE -> {
                    menu.clickMenuButton(player, WeaponSettingsMenu.button("jumps", 2));
                    menu.clickMenuButton(player, WeaponSettingsMenu.button("range", 30));
                    check("rifle_sliders", item(weapon).chips(held).chainHops() == 2 && item(weapon).chips(held).range() == 30);
                }
                case PISTOL -> {
                    menu.clickMenuButton(player, WeaponSettingsMenu.button("ricochet", 1));
                    menu.clickMenuButton(player, WeaponSettingsMenu.button("pierce", 2));
                    check("pistol_sliders", item(weapon).chips(held).ricochets() == 1 && item(weapon).chips(held).pierceTargets() == 2);
                }
                case SMG -> {
                    menu.clickMenuButton(player, WeaponSettingsMenu.button("overdrive", 2));
                    check("smg_sliders", item(weapon).chips(held).overdrive() == 2);
                }
                case BOW -> {
                    menu.clickMenuButton(player, WeaponSettingsMenu.button("arrows", 3));
                    check("bow_sliders", item(weapon).chips(held).arrows() == 3);
                }
                case SWORD -> {
                    menu.clickMenuButton(player, WeaponSettingsMenu.button("jumps", 1));
                    check("sword_sliders", item(weapon).chips(held).chainHops() == 1);
                }
            }
            check(key + "_settings_menu_stays_valid", menu.stillValid(player));
        }
        check("settings_menu_type", Menus.SETTINGS != null && Menus.SETTINGS.type() != null);
        player.getInventory().clearContent();
    }

    /** The FE weapons are filled by Arc Driller's Charging Station and battery packs; the cell weapons sit in the dock harmlessly. */
    private static void power(ServerLevel level, ServerPlayer player, BlockPos base) {
        BlockPos pos = base.offset(2, 0, 0);
        level.setBlock(pos, BuiltInRegistries.BLOCK.get(com.itmecasey.arcdriller.ModContent.id("charging_station")).defaultBlockState(), 3);
        var station = (com.itmecasey.arcdriller.block.ChargingStationBlockEntity) level.getBlockEntity(pos);
        for (Weapon weapon : Weapon.values()) {
            station.setEnergy(500_000);
            station.dock(new ItemStack(item(weapon)));
            for (int i = 0; i < 10; i++) {
                com.itmecasey.arcdriller.block.ChargingStationBlockEntity.serverTick(level, pos, level.getBlockState(pos), station);
            }
            ItemStack docked = station.drill();
            if (weapon.usesCells()) {
                check(weapon.key() + "_docks_without_gaining_rounds", docked.is(item(weapon)) && Guns.ammo(docked) == 0);
            } else {
                check("dock_charges_the_" + weapon.key(), ArcDrillItem.energy(docked) > 0);
            }
            station.undock();
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

        player.getInventory().clearContent();
        ItemStack gun = new ItemStack(ModContent.RIFLE);
        ItemStack pack = new ItemStack(com.itmecasey.arcdriller.ModContent.BATTERIES.get(0));
        ArcDrillItem.setEnergy(pack, 500_000);
        player.getInventory().setItem(5, pack);
        com.itmecasey.arcdriller.item.DrillMining.refill(player, gun);
        check("battery_tops_up_the_rifle", ArcDrillItem.energy(gun) > 0 && ArcDrillItem.energy(gun) + ArcDrillItem.energy(pack) == 500_000);
        player.getInventory().clearContent();
    }

    /** Cables and chargers of other mods see the FE weapons through the loader's own item energy lookup, sized by the chips. */
    private static void heldEnergy(ServerLevel level, ServerPlayer player) {
        for (Weapon weapon : Weapon.values()) {
            String key = weapon.key();
            for (Map<String, Integer> fitted : List.of(Map.<String, Integer>of(), Map.of("capacity", 2))) {
                String with = fitted.isEmpty() ? "" : "_with_capacity";
                ItemStack stack = new ItemStack(item(weapon));
                item(weapon).applyAugments(stack, fitted, level.registryAccess());
                player.getInventory().clearContent();
                player.setItemInHand(HAND, stack);
                BarelyCoreEnergyStorage energy = BarelyCoreTransfers.energy(player, HAND);
                if (weapon.usesCells()) {
                    check(key + "_has_no_energy_storage" + with, energy == null || energy.capacity() == 0);
                    continue;
                }
                int capacity = new Chips(weapon, fitted).capacity();
                check(key + "_exposes_its_capacity" + with, energy != null && energy.capacity() == capacity);
                if (energy == null) {
                    continue;
                }
                int taken = energy.insert(1_000, false);
                check(key + "_takes_energy_from_outside" + with, taken == 1_000 && ArcDrillItem.energy(player.getItemInHand(HAND)) == 1_000);
                energy = BarelyCoreTransfers.energy(player, HAND);
                check(key + "_gives_no_energy_out" + with, energy.extract(500, false) == 0 && ArcDrillItem.energy(player.getItemInHand(HAND)) == 1_000);
                ArcDrillItem.setEnergy(player.getItemInHand(HAND), capacity - 10);
                energy = BarelyCoreTransfers.energy(player, HAND);
                check(key + "_stops_at_its_capacity" + with, energy.insert(1_000, false) == 10 && ArcDrillItem.energy(player.getItemInHand(HAND)) == capacity);
            }
        }
        player.getInventory().clearContent();
    }

    /**
     * A change to a weapon's data must not replay the equip animation. Each loader asks the item through its own method; this
     * finds the one this loader has on Item and calls it on every weapon.
     */
    private static void hands(ServerPlayer player) {
        java.lang.reflect.Method hook = null;
        boolean fabric = false;
        try {
            hook = net.minecraft.world.item.Item.class.getMethod("shouldCauseReequipAnimation", ItemStack.class, ItemStack.class, boolean.class);
        } catch (NoSuchMethodException notHere) {
            try {
                hook = net.minecraft.world.item.Item.class.getMethod("allowNbtUpdateAnimation", net.minecraft.world.entity.player.Player.class,
                        InteractionHand.class, ItemStack.class, ItemStack.class);
                fabric = true;
            } catch (NoSuchMethodException neither) {
                // reported below
            }
        }
        check("loader_has_a_reequip_hook", hook != null);
        if (hook == null) {
            return;
        }
        for (Weapon weapon : Weapon.values()) {
            ItemStack before = new ItemStack(item(weapon));
            ItemStack after = before.copy();
            ArcDrillItem.setEnergy(after, 1234);
            boolean still;
            try {
                still = fabric ? !(Boolean) hook.invoke(item(weapon), player, HAND, before, after) : !(Boolean) hook.invoke(item(weapon), before, after, false);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            check(weapon.key() + "_data_change_keeps_the_hand_still", still);
        }
    }

    private static Chips rifleWith(Map<String, Integer> fitted) {
        return new Chips(Weapon.RIFLE, fitted);
    }

    private static void rifle(ServerLevel level, ServerPlayer player, BlockPos base) {
        double x = base.getX() + 0.5;
        double y = base.getY();
        double z = base.getZ() + 0.5;
        clear(level, base);
        face(player, 0.0F, 0.0F);

        // bare: the first mob on the line takes a hit, and nothing behind it
        Zombie near = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        Zombie far = spawn(level, EntityType.ZOMBIE, x, y, z + 8);
        Zombie aside = spawn(level, EntityType.ZOMBIE, x + 6, y, z + 4);
        int hits = RifleShot.shoot(player, HAND, Chips.bare(Weapon.RIFLE));
        // a zombie has armor, so the hit takes a little less than the 6 it is dealt
        check("bare_hits_the_first_mob", hits == 1 && lost(near) > 0 && lost(near) <= WeaponRules.RIFLE_DAMAGE);
        check("bare_spares_the_rest", unhurt(far) && unhurt(aside));

        // range: the test world only has the spawn chunk loaded for mobs, so aim along its diagonal, 21 blocks corner to corner
        clear(level, base);
        face(player, -45.0F, 0.0F);
        Zombie corner = spawn(level, EntityType.ZOMBIE, x + 15.0, y, z + 15.0);
        check("range_limits_the_shot", RifleShot.shoot(player, HAND, Chips.bare(Weapon.RIFLE)) == 0 && unhurt(corner));
        check("range_chip_reaches_further", RifleShot.shoot(player, HAND, rifleWith(Map.of("range", 1))) == 1 && !unhurt(corner));
        face(player, 0.0F, 0.0F);

        // pierce passes through, each mob taking less
        clear(level, base);
        near = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        far = spawn(level, EntityType.ZOMBIE, x, y, z + 8);
        check("pierce_hits_two_mobs", RifleShot.shoot(player, HAND, rifleWith(Map.of("pierce", 1))) == 2);
        check("pierce_loses_damage", lost(far) > 0 && lost(far) < lost(near));

        // chain: from the last mob on the line to a mob beside it, with less damage
        clear(level, base);
        near = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        Zombie beside = spawn(level, EntityType.ZOMBIE, x + 3, y, z + 4);
        Zombie beyondReach = spawn(level, EntityType.ZOMBIE, x + 30, y, z + 4);
        check("chain_jumps_to_the_next_mob", RifleShot.shoot(player, HAND, rifleWith(Map.of("chain_arc", 2))) == 2 && !unhurt(beside));
        check("chain_loses_damage", lost(beside) > 0 && lost(beside) < lost(near));
        check("chain_stops_out_of_reach", unhurt(beyondReach));

        // friend filter: a villager and a named mob in front are spared, the zombie behind takes the shot
        clear(level, base);
        Villager villager = spawn(level, EntityType.VILLAGER, x, y, z + 3);
        Zombie named = spawn(level, EntityType.ZOMBIE, x, y, z + 5);
        named.setCustomName(net.minecraft.network.chat.Component.literal("Bob"));
        Zombie target = spawn(level, EntityType.ZOMBIE, x, y, z + 7);
        RifleShot.shoot(player, HAND, rifleWith(Map.of("targeting", 1)));
        check("friend_filter_spares_friends", unhurt(villager) && unhurt(named) && !unhurt(target));
        RifleShot.shoot(player, HAND, Chips.bare(Weapon.RIFLE));
        check("without_the_filter_the_villager_is_hit", !unhurt(villager));

        // hostile lock: a cow in front is ignored
        clear(level, base);
        Cow cow = spawn(level, EntityType.COW, x, y, z + 3);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 6);
        RifleShot.shoot(player, HAND, new Chips(Weapon.RIFLE, Map.of("targeting", 1), Map.of("targeting", 2)));
        check("hostile_lock_ignores_animals", unhurt(cow) && !unhurt(target));

        clear(level, base);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        RifleShot.shoot(player, HAND, rifleWith(Map.of("static_stun", 1)));
        check("stun_slows_the_mob", target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));

        // collector: the kill's drops land in the inventory
        clear(level, base);
        player.getInventory().clearContent();
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        target.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        target.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        target.setHealth(1.0F);
        RifleShot.shoot(player, HAND, rifleWith(Map.of("collector", 1)));
        check("collector_takes_the_drops", !target.isAlive() && player.getInventory().countItem(Items.DIAMOND_SWORD) == 1);
        clear(level, base);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        target.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        target.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        target.setHealth(1.0F);
        player.getInventory().clearContent();
        RifleShot.shoot(player, HAND, Chips.bare(Weapon.RIFLE));
        check("without_collector_the_drops_stay", player.getInventory().countItem(Items.DIAMOND_SWORD) == 0
                && !level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(base).inflate(10), e -> true).isEmpty());

        // life draw: killing a mob gives the shooter back a share of its health
        clear(level, base);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        target.setHealth(1.0F);
        player.setHealth(4.0F);
        RifleShot.shoot(player, HAND, rifleWith(Map.of("life_draw", 3)));
        // 30% of a zombie's 20 health is 6
        check("life_draw_heals_the_shooter", Math.abs(player.getHealth() - 10.0F) < 0.01F);
        clear(level, base);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        target.setHealth(1.0F);
        player.setHealth(4.0F);
        RifleShot.shoot(player, HAND, Chips.bare(Weapon.RIFLE));
        check("without_life_draw_nothing_is_taken", player.getHealth() == 4.0F);
        player.setHealth(player.getMaxHealth());

        // energy: a shot is paid for, an empty rifle does not fire
        clear(level, base);
        player.getInventory().clearContent();
        ItemStack gun = make(level, Weapon.RIFLE, Map.of("efficiency", 2));
        player.setItemInHand(HAND, gun);
        ArcDrillItem.setEnergy(gun, 100_000);
        int cost = rifleWith(Map.of("efficiency", 2)).energyCost();
        check("a_shot_costs_energy", RifleShot.fire(player, HAND) && ArcDrillItem.energy(gun) == 100_000 - cost);
        ArcDrillItem.setEnergy(gun, cost - 1);
        check("empty_rifle_does_not_fire", !RifleShot.fire(player, HAND) && ArcDrillItem.energy(gun) == cost - 1);
        clear(level, base);
    }

    /** The magazine: what a shot takes, when a reload starts, what stops it, and what it costs. */
    private static void magazine(ServerLevel level, ServerPlayer player, BlockPos base) {
        for (Weapon weapon : new Weapon[] {Weapon.PISTOL, Weapon.SMG}) {
            String key = weapon.key();
            clear(level, base);
            player.getInventory().clearContent();
            ItemStack gun = make(level, weapon, Map.of());
            player.setItemInHand(HAND, gun);
            int full = item(weapon).chips(gun).magazine();
            check(key + "_magazine_size", full == (weapon == Weapon.PISTOL ? 12 : 40));
            check(key + "_a_shot_takes_a_round", Guns.fire(player, HAND) && Guns.ammo(gun) == full - 1);
            Guns.tick(player, gun, true);
            check(key + "_no_reload_before_it_is_empty", !Guns.reloading(gun));
            ModContent.AMMO.set(gun, 0);
            check(key + "_empty_does_not_fire", !Guns.fire(player, HAND));
            Guns.tick(player, gun, true);
            check(key + "_no_reload_without_a_cell", !Guns.reloading(gun));
            player.getInventory().setItem(9, new ItemStack(ModContent.ENERGY_CELL, 3));
            Guns.tick(player, gun, false);
            check(key + "_no_reload_while_put_away", !Guns.reloading(gun));
            Guns.tick(player, gun, true);
            int ticks = item(weapon).chips(gun).reloadTicks();
            check(key + "_reload_starts_by_itself", Guns.reloading(gun) && ModContent.RELOAD.get(gun) == ticks);
            check(key + "_cannot_fire_while_reloading", !Guns.fire(player, HAND));
            Guns.tick(player, gun, true);
            check(key + "_reload_shows_progress", ModContent.RELOAD.get(gun) == ticks - 1);
            Guns.tick(player, gun, false);
            check(key + "_putting_it_away_cancels_and_keeps_the_cell", !Guns.reloading(gun) && player.getInventory().countItem(ModContent.ENERGY_CELL) == 3);
            Guns.tick(player, gun, true);
            for (int i = 0; i < ticks - 1; i++) {
                Guns.tick(player, gun, true);
            }
            check(key + "_not_loaded_a_tick_early", Guns.reloading(gun) && Guns.ammo(gun) == 0);
            Guns.tick(player, gun, true);
            check(key + "_one_cell_fills_the_magazine", !Guns.reloading(gun) && Guns.ammo(gun) == full && player.getInventory().countItem(ModContent.ENERGY_CELL) == 2);
            check(key + "_fires_again_after_the_reload", Guns.fire(player, HAND));
            player.getAbilities().instabuild = true;
            ModContent.AMMO.set(gun, 0);
            check(key + "_creative_needs_no_cells", Guns.fire(player, HAND) && Guns.ammo(gun) == 0);
            player.getAbilities().instabuild = false;
            item(weapon).applyAugments(gun, Map.of("capacity", 2), level.registryAccess());
            ModContent.AMMO.set(gun, item(weapon).chips(gun).magazine());
            item(weapon).applyAugments(gun, Map.of(), level.registryAccess());
            check(key + "_taking_capacity_out_drops_the_extra_rounds", Guns.ammo(gun) == full);
            fly();
        }
        player.getInventory().clearContent();
    }

    /** Lets every bolt and arrow in the air land. */
    private static void fly() {
        for (int i = 0; i < 400 && (Bolts.inFlight() > 0 || PlasmaArrows.inFlight() > 0 || Blade.waves() > 0); i++) {
            Bolts.tick();
            PlasmaArrows.tick();
            Blade.tick();
        }
    }

    private static void pistol(ServerLevel level, ServerPlayer player, BlockPos base) {
        double x = base.getX() + 0.5;
        double y = base.getY();
        double z = base.getZ() + 0.5;
        clear(level, base);
        face(player, 0.0F, 0.0F);
        player.getInventory().clearContent();
        ItemStack gun = make(level, Weapon.PISTOL, Map.of());
        player.setItemInHand(HAND, gun);
        Zombie near = spawn(level, EntityType.ZOMBIE, x, y, z + 6);
        Zombie far = spawn(level, EntityType.ZOMBIE, x, y, z + 10);
        Guns.fire(player, HAND);
        check("pistol_bolt_is_a_projectile", Bolts.inFlight() == 1 && unhurt(near));
        Bolts.tick();
        check("pistol_bolt_takes_time_to_arrive", Bolts.inFlight() == 1 && unhurt(near));
        fly();
        check("pistol_bolt_hits_the_first_mob", lost(near) > 0 && lost(near) <= WeaponRules.PISTOL_DAMAGE);
        check("pistol_bolt_stops_in_it", unhurt(far));
        check("pistol_has_a_cooldown", player.getCooldowns().isOnCooldown(gun.getItem()));

        clear(level, base);
        gun = make(level, Weapon.PISTOL, Map.of("pierce", 1));
        player.setItemInHand(HAND, gun);
        near = spawn(level, EntityType.ZOMBIE, x, y, z + 5);
        far = spawn(level, EntityType.ZOMBIE, x, y, z + 9);
        Guns.fire(player, HAND);
        fly();
        check("pistol_pierce_hits_two", lost(near) > 0 && lost(far) > 0 && lost(far) < lost(near));

        clear(level, base);
        gun = make(level, Weapon.PISTOL, Map.of("targeting", 1, "static_stun", 1));
        player.setItemInHand(HAND, gun);
        Villager villager = spawn(level, EntityType.VILLAGER, x, y, z + 3);
        near = spawn(level, EntityType.ZOMBIE, x, y, z + 6);
        Guns.fire(player, HAND);
        fly();
        check("pistol_targeting_spares_a_villager", unhurt(villager) && !unhurt(near));
        check("pistol_static_stun", near.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));

        clear(level, base);
        gun = make(level, Weapon.PISTOL, Map.of("life_draw", 3, "collector", 1));
        player.setItemInHand(HAND, gun);
        near = spawn(level, EntityType.ZOMBIE, x, y, z + 5);
        near.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        near.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        near.setHealth(1.0F);
        player.setHealth(4.0F);
        Guns.fire(player, HAND);
        fly();
        check("pistol_life_draw", !near.isAlive() && Math.abs(player.getHealth() - 10.0F) < 0.01F);
        check("pistol_collector", player.getInventory().countItem(Items.DIAMOND_SWORD) == 1);
        player.setHealth(player.getMaxHealth());
        clear(level, base);
        player.getInventory().clearContent();
    }

    /** A wall ahead and a mob off to the side: only a Ricochet bolt reaches the mob. */
    private static void ricochet(ServerLevel level, ServerPlayer player, BlockPos base) {
        double x = base.getX() + 0.5;
        double y = base.getY();
        double z = base.getZ() + 0.5;
        clear(level, base);
        face(player, 0.0F, 0.0F);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                level.setBlock(base.offset(dx, dy, 6), Blocks.STONE.defaultBlockState(), 3);
            }
        }
        Zombie aside = spawn(level, EntityType.ZOMBIE, x + 4, y, z + 3);
        ItemStack gun = make(level, Weapon.PISTOL, Map.of());
        player.setItemInHand(HAND, gun);
        Guns.fire(player, HAND);
        fly();
        check("without_ricochet_the_bolt_ends_on_the_wall", unhurt(aside));
        gun = make(level, Weapon.PISTOL, Map.of("ricochet", 1));
        player.setItemInHand(HAND, gun);
        Guns.fire(player, HAND);
        fly();
        check("ricochet_bounces_to_the_mob", lost(aside) > 0);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                level.setBlock(base.offset(dx, dy, 6), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        clear(level, base);
        player.getInventory().clearContent();
    }

    private static void smg(ServerLevel level, ServerPlayer player, BlockPos base) {
        double x = base.getX() + 0.5;
        double y = base.getY();
        double z = base.getZ() + 0.5;
        clear(level, base);
        face(player, 0.0F, 0.0F);
        player.getInventory().clearContent();
        ItemStack gun = make(level, Weapon.SMG, Map.of());
        player.setItemInHand(HAND, gun);
        int shots = 0;
        for (int held = 0; held < 30; held++) {
            shots += ModContent.SMG.trigger(player, gun, held) ? 1 : 0;
        }
        check("smg_full_auto_every_third_tick", shots == 10 && Guns.ammo(gun) == 30);
        fly();

        gun = make(level, Weapon.SMG, Map.of("overdrive", 5));
        player.setItemInHand(HAND, gun);
        int early = 0;
        int late = 0;
        for (int held = 0; held < 30; held++) {
            early += ModContent.SMG.trigger(player, gun, held) ? 1 : 0;
        }
        ModContent.AMMO.set(gun, 40);
        for (int held = 120; held < 150; held++) {
            late += ModContent.SMG.trigger(player, gun, held) ? 1 : 0;
        }
        check("overdrive_climbs_while_held", early > 10 && late > early && late >= 22);
        fly();

        // bolts arrive faster than a mob's damage cooldown, and each still counts
        clear(level, base);
        gun = make(level, Weapon.SMG, Map.of());
        player.setItemInHand(HAND, gun);
        Zombie target = spawn(level, EntityType.ZOMBIE, x, y, z + 3);
        Guns.fire(player, HAND);
        fly();
        float one = lost(target);
        Guns.fire(player, HAND);
        fly();
        check("smg_every_bolt_counts", one > 0 && lost(target) > one * 1.5F);

        ModContent.AMMO.set(gun, 1);
        check("smg_last_round", ModContent.SMG.trigger(player, gun, 0) && Guns.ammo(gun) == 0);
        check("smg_stops_when_empty", !ModContent.SMG.trigger(player, gun, 3));
        fly();
        clear(level, base);
        player.getInventory().clearContent();
    }

    private static void bow(ServerLevel level, ServerPlayer player, BlockPos base) {
        double x = base.getX() + 0.5;
        double y = base.getY();
        double z = base.getZ() + 0.5;
        clear(level, base);
        face(player, 0.0F, 0.0F);
        player.getInventory().clearContent();
        ItemStack bow = make(level, Weapon.BOW, Map.of());
        player.setItemInHand(HAND, bow);
        int full = ArcDrillItem.energy(bow);
        check("bow_not_drawn_does_not_fire", !PlasmaArrows.release(player, HAND, 1) && ArcDrillItem.energy(bow) == full);
        check("bow_needs_no_arrow_items", PlasmaArrows.release(player, HAND, 20) && PlasmaArrows.inFlight() == 1);
        check("bow_release_costs_energy", ArcDrillItem.energy(bow) == full - WeaponRules.BOW_COST);
        fly();
        ArcDrillItem.setEnergy(bow, WeaponRules.BOW_COST - 1);
        check("bow_without_energy_does_not_fire", !PlasmaArrows.release(player, HAND, 20) && PlasmaArrows.inFlight() == 0);

        // the arrow flies in an arc: aimed level over open air, it is still falling toward the ground long after a beam would have landed
        bow = make(level, Weapon.BOW, Map.of());
        player.setItemInHand(HAND, bow);
        face(player, 0.0F, -80.0F);
        PlasmaArrows.release(player, HAND, 20);
        for (int i = 0; i < 40; i++) {
            PlasmaArrows.tick();
        }
        check("bow_arrow_stays_in_flight_on_a_high_arc", PlasmaArrows.inFlight() == 1);
        fly();
        check("bow_arrow_ends", PlasmaArrows.inFlight() == 0);
        face(player, 0.0F, 0.0F);

        // a direct hit, and lightning on the mob beside it
        clear(level, base);
        Zombie struck = spawn(level, EntityType.ZOMBIE, x, y, z + 3);
        Zombie beside = spawn(level, EntityType.ZOMBIE, x + 2, y, z + 3);
        Zombie outside = spawn(level, EntityType.ZOMBIE, x + 9, y, z + 3);
        PlasmaArrows.release(player, HAND, 20);
        fly();
        check("bow_direct_hit", lost(struck) > 0);
        check("bow_burst_hits_the_mob_beside_it", lost(beside) > 0 && lost(beside) < lost(struck));
        check("bow_burst_has_a_radius", unhurt(outside));

        // no block damage: burst on a floor of dirt and glass
        clear(level, base);
        Map<BlockPos, BlockState> before = new java.util.HashMap<>();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = 0; dz <= 9; dz++) {
                BlockPos at = base.offset(dx, -1, dz);
                level.setBlock(at, ((dx + dz) % 2 == 0 ? Blocks.DIRT : Blocks.GLASS).defaultBlockState(), 3);
                before.put(at, level.getBlockState(at));
            }
        }
        Zombie onFloor = spawn(level, EntityType.ZOMBIE, x + 2, y, z + 3);
        face(player, 0.0F, 30.0F);
        PlasmaArrows.release(player, HAND, 20);
        fly();
        check("bow_bursts_where_it_lands", !unhurt(onFloor));
        boolean intact = true;
        for (var block : before.entrySet()) {
            intact &= level.getBlockState(block.getKey()) == block.getValue();
        }
        check("bow_burst_breaks_no_blocks", intact);
        before.keySet().forEach(at -> level.setBlock(at, Blocks.AIR.defaultBlockState(), 3));
        face(player, 0.0F, 0.0F);

        // multishot: a fan, with more energy, whose lightning reaches a mob once
        clear(level, base);
        for (int levelOf = 1; levelOf <= 3; levelOf++) {
            bow = make(level, Weapon.BOW, Map.of("multishot", levelOf));
            player.setItemInHand(HAND, bow);
            int had = ArcDrillItem.energy(bow);
            PlasmaArrows.release(player, HAND, 20);
            check("multishot_" + levelOf + "_looses_" + (levelOf + 2), PlasmaArrows.inFlight() == levelOf + 2);
            check("multishot_" + levelOf + "_costs_more", had - ArcDrillItem.energy(bow) == new Chips(Weapon.BOW, Map.of("multishot", levelOf)).energyCost());
            fly();
        }
        ModContent.SETTINGS.set(bow, Map.of("arrows", 1));
        PlasmaArrows.release(player, HAND, 20);
        check("multishot_can_be_turned_down", PlasmaArrows.inFlight() == 1);
        fly();
        clear(level, base);
        player.getInventory().clearContent();
    }

    /** Sets how long it has been since the player last swung, which is what the attack meter reads. */
    private static void meter(ServerPlayer player, int ticks) {
        for (Class<?> type = player.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("attackStrengthTicker");
                field.setAccessible(true);
                field.setInt(player, ticks);
                return;
            } catch (NoSuchFieldException e) {
                // further up
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        throw new IllegalStateException("no attack meter field");
    }

    private static void sword(ServerLevel level, ServerPlayer player, BlockPos base) {
        double x = base.getX() + 0.5;
        double y = base.getY();
        double z = base.getZ() + 0.5;
        clear(level, base);
        face(player, 0.0F, 0.0F);
        player.getInventory().clearContent();
        ItemStack sword = make(level, Weapon.SWORD, Map.of());
        player.setItemInHand(HAND, sword);
        // the fake player does not tick, so the held item's attributes are put on by hand
        sword.getAttributeModifiers(EquipmentSlot.MAINHAND).forEach((attribute, modifier) -> {
            var instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(modifier.getId());
                instance.addTransientModifier(modifier);
            }
        });
        int full = ArcDrillItem.energy(sword);
        int hitCost = Chips.bare(Weapon.SWORD).energyCost();
        int waveCost = Chips.bare(Weapon.SWORD).waveCost();

        // a swing that is not charged: the hit is paid for and chains, and no wave leaves
        Zombie target = spawn(level, EntityType.ZOMBIE, x, y, z + 2);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        target.setHealth(200);
        Zombie second = spawn(level, EntityType.ZOMBIE, x + 3, y, z + 2);
        Zombie third = spawn(level, EntityType.ZOMBIE, x + 6, y, z + 2);
        Zombie fourth = spawn(level, EntityType.ZOMBIE, x + 9, y, z + 2);
        meter(player, 6);
        player.attack(target);
        check("sword_uncharged_hit_throws_no_wave", !unhurt(target) && Blade.waves() == 0);
        check("sword_hit_costs_energy", ArcDrillItem.energy(sword) == full - hitCost);
        check("sword_hit_chains_twice_bare", !unhurt(second) && !unhurt(third) && unhurt(fourth));
        check("sword_chain_loses_damage", lost(third) < lost(second));

        // a full swing on a mob: the powered damage, and the wave
        clear(level, base);
        ArcDrillItem.setEnergy(sword, full);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 2);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        target.setHealth(200);
        meter(player, 200);
        player.attack(target);
        float powered = lost(target);
        check("sword_full_hit_is_the_hardest", powered > WeaponRules.RIFLE_DAMAGE + 4);
        check("sword_full_hit_throws_a_wave", Blade.waves() == 1 && ArcDrillItem.energy(sword) == full - hitCost - waveCost);
        check("sword_hit_empties_the_attack_meter", player.getAttackStrengthScale(0.5F) < 0.2F);
        fly();

        check("sword_power_is_gone_after_the_hit", !ArcSwordItem.hasPower(player));

        // this version has no item hook for the damage bonus, so its size is checked: 8 at a full swing, 8 * charge^2 below it
        check("sword_power_at_full_charge", Math.abs(ArcSwordItem.powerModifier(1.0F) - WeaponRules.SWORD_POWER_DAMAGE) < 1e-6);
        check("sword_power_scales_with_the_meter", Math.abs(ArcSwordItem.powerModifier(0.5F) * (0.2 + 0.8 * 0.25) - WeaponRules.SWORD_POWER_DAMAGE * 0.25) < 1e-6);
        clear(level, base);
        float withPower = bare(level, player, sword, full, x, y, z);
        float without = bare(level, player, sword, 0, x, y, z);
        check("sword_plain_full_hit_is_six", Math.abs(without - 6.0F) < 0.05F);
        check("sword_powered_full_hit_is_fourteen", Math.abs(withPower - 14.0F) < 0.05F);
        ItemStack gone = sword;
        ArcDrillItem.setEnergy(sword, full);
        Zombie shielded = spawn(level, EntityType.ZOMBIE, x, y, z + 2);
        shielded.setInvulnerable(true);
        meter(player, 200);
        player.attack(shielded);
        Blade.tick();
        check("sword_power_is_gone_after_a_hit_that_did_not_land", unhurt(shielded) && !ArcSwordItem.hasPower(player) && gone == sword);
        fly();

        // with no energy it is a plain blade
        clear(level, base);
        ArcDrillItem.setEnergy(sword, 0);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 2);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        target.setHealth(200);
        second = spawn(level, EntityType.ZOMBIE, x + 3, y, z + 2);
        meter(player, 200);
        player.attack(target);
        check("sword_without_energy_hits_softer", lost(target) > 0 && lost(target) < powered - 4);
        check("sword_without_energy_neither_chains_nor_waves", unhurt(second) && Blade.waves() == 0);

        // a full swing at the air, through the game's own swing
        clear(level, base);
        ArcDrillItem.setEnergy(sword, full);
        meter(player, 200);
        player.swing(HAND);
        check("sword_full_swing_at_air_throws_a_wave", Blade.waves() == 1 && ArcDrillItem.energy(sword) == full - waveCost);
        fly();
        meter(player, 2);
        player.swing(HAND);
        check("sword_uncharged_swing_at_air_does_nothing", Blade.waves() == 0);

        // the wave: about eight blocks, a crescent, each mob once
        clear(level, base);
        Zombie ahead = spawn(level, EntityType.ZOMBIE, x, y, z + 6);
        Zombie wide = spawn(level, EntityType.ZOMBIE, x + 2, y, z + 7);
        Zombie behind = spawn(level, EntityType.ZOMBIE, x, y, z - 3);
        Zombie tooFar = spawn(level, EntityType.ZOMBIE, x, y, z + 12);
        Blade.wave(player, sword, Chips.bare(Weapon.SWORD));
        fly();
        check("wave_hits_ahead", lost(ahead) > 0 && lost(ahead) <= WeaponRules.WAVE_DAMAGE);
        check("wave_is_wide", lost(wide) > 0);
        check("wave_spares_behind", unhurt(behind));
        check("wave_ends_after_eight_blocks", unhurt(tooFar));

        // Chain Arc adds jumps to the sword's own
        clear(level, base);
        sword = make(level, Weapon.SWORD, Map.of("chain_arc", 1));
        player.setItemInHand(HAND, sword);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 2);
        second = spawn(level, EntityType.ZOMBIE, x + 3, y, z + 2);
        third = spawn(level, EntityType.ZOMBIE, x + 6, y, z + 2);
        fourth = spawn(level, EntityType.ZOMBIE, x + 9, y, z + 2);
        Zombie fifth = spawn(level, EntityType.ZOMBIE, x + 12, y, z + 2);
        Blade.hit(player, sword, target);
        check("sword_chain_arc_adds_a_jump", !unhurt(second) && !unhurt(third) && !unhurt(fourth) && unhurt(fifth));
        clear(level, base);
        player.getInventory().clearContent();
    }

    /** What a full swing takes off a mob with no armor and nothing beside it. */
    private static float bare(ServerLevel level, ServerPlayer player, ItemStack sword, int energy, double x, double y, double z) {
        ArcDrillItem.setEnergy(sword, energy);
        Zombie mob = spawn(level, EntityType.ZOMBIE, x, y, z + 2);
        mob.getAttribute(Attributes.ARMOR).setBaseValue(0);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        mob.setHealth(200);
        meter(player, 200);
        player.attack(mob);
        float taken = lost(mob);
        fly();
        mob.discard();
        return taken;
    }

    private static void parry(ServerLevel level, ServerPlayer player, BlockPos base) {
        double x = base.getX() + 0.5;
        double y = base.getY();
        double z = base.getZ() + 0.5;
        clear(level, base);
        face(player, 0.0F, 0.0F);
        Zombie archer = spawn(level, EntityType.ZOMBIE, x, y, z + 12);

        ItemStack sword = make(level, Weapon.SWORD, Map.of());
        player.setItemInHand(HAND, sword);
        Projectile arrow = incoming(level, archer, x, y + 1.5, z + 2.5);
        Blade.swing(player, sword, false);
        check("without_parry_a_projectile_keeps_coming", arrow.getDeltaMovement().z < 0 && arrow.getOwner() == archer);
        arrow.discard();

        sword = make(level, Weapon.SWORD, Map.of("parry", 3));
        player.setItemInHand(HAND, sword);
        arrow = incoming(level, archer, x, y + 1.5, z + 2.5);
        Blade.swing(player, sword, false);
        check("parry_sends_a_projectile_back", arrow.getDeltaMovement().z > 0);
        check("parry_takes_the_projectile_over", arrow.getOwner() == player);
        arrow.discard();

        // the guard stays up for the ticks of the chip, then drops
        for (int i = 0; i < 3; i++) {
            Blade.tick();
        }
        arrow = incoming(level, archer, x, y + 1.5, z + 2.5);
        Blade.tick();
        check("parry_holds_for_a_while_after_the_swing", arrow.getDeltaMovement().z > 0);
        arrow.discard();
        for (int i = 0; i < 20; i++) {
            Blade.tick();
        }
        arrow = incoming(level, archer, x, y + 1.5, z + 2.5);
        Blade.tick();
        check("parry_ends", arrow.getDeltaMovement().z < 0);
        arrow.discard();

        arrow = incoming(level, archer, x, y + 1.5, z - 2.5);
        arrow.setDeltaMovement(new Vec3(0, 0, 1));
        Blade.swing(player, sword, false);
        check("parry_does_not_cover_the_back", arrow.getOwner() == archer);
        arrow.discard();
        for (int i = 0; i < 20; i++) {
            Blade.tick();
        }
        clear(level, base);
        player.getInventory().clearContent();
    }

    private static Projectile incoming(ServerLevel level, LivingEntity owner, double x, double y, double z) {
        Projectile arrow = (Projectile) EntityType.ARROW.create(level);
        arrow.setPos(x, y, z);
        arrow.setOwner(owner);
        arrow.setDeltaMovement(new Vec3(0, 0, -1));
        level.addFreshEntity(arrow);
        return arrow;
    }

    /** What scripts are told about each weapon in hand. */
    private static void reads(ServerLevel level, ServerPlayer player) {
        for (Weapon weapon : Weapon.values()) {
            player.setItemInHand(HAND, make(level, weapon, Map.of()));
            Map<String, Object> held = ScriptReads.read(player);
            check("script_reads_the_" + weapon.key(), held != null && weapon.key().equals(held.get("weapon"))
                    && held.containsKey(weapon.usesCells() ? "ammo" : "energy"));
        }
        player.getInventory().clearContent();
        check("script_reads_nothing_bare_handed", ScriptReads.read(player) == null);
    }

    private static void clear(ServerLevel level, BlockPos base) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(base).inflate(60), e -> !(e instanceof ServerPlayer))) {
            e.discard();
        }
        for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(base).inflate(60), e -> true)) {
            item.discard();
        }
    }
}

package com.itmecasey.arcweapons.dev;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcdriller.menu.AssemblyTableMenu;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.RifleNames;
import com.itmecasey.arcweapons.RifleRules;
import com.itmecasey.arcweapons.RifleShot;
import com.itmecasey.arcweapons.RifleUpgrades;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import com.itmecasey.barelycore.api.event.BarelyCoreEvents;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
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
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Headless server check, run once at server start. Ends with {@code SELFTEST DONE failures=N} and stops the server. */
public final class SelfTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("ArcWeapons");
    private static int failures;
    private static ServerPlayer fake;

    private SelfTest() {
    }

    public static void install() {
        BarelyCoreEvents.serverStarted(server -> {
            try {
                run(server);
            } catch (RuntimeException ex) {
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
            var profile = new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("arcweapons-selftest".getBytes()), "ArcRifleTest");
            fake = new ServerPlayer(level.getServer(), level, profile, net.minecraft.server.level.ClientInformation.createDefault());
            fake.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),
                    new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), fake,
                    net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false));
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
        return new ItemStack(com.itmecasey.arcdriller.Augments.chip(augment), count);
    }

    private static ItemStack rifle(Map<String, Integer> augments, ServerLevel level) {
        ItemStack stack = new ItemStack(ModContent.RIFLE);
        ModContent.RIFLE.applyAugments(stack, augments, level.registryAccess());
        ArcDrillItem.setEnergy(stack, Integer.MAX_VALUE);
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

    private static void run(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos base = level.getSharedSpawnPos().atY(200);
        level.getChunk(base);
        ServerPlayer player = fakePlayer(level);
        player.setPos(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        player.setYHeadRot(0.0F);
        player.yHeadRotO = 0.0F;
        player.getInventory().clearContent();

        names(level);
        table(level, player, base);
        crafting(server, player);
        settings(level, player);
        shots(level, player, base);
        addon(level, player, base);
    }

    /** What the rifle gets from Arc Driller's addon support, and how it answers a right click. */
    private static void addon(ServerLevel level, ServerPlayer player, BlockPos base) {
        player.getInventory().clearContent();
        AssemblyTableMenu menu = new AssemblyTableMenu(2, player.getInventory(), ContainerLevelAccess.create(level, base));
        menu.getSlot(AssemblyTableMenu.DRILL_SLOT).set(new ItemStack(ModContent.RIFLE));
        Map<String, Integer> every = new java.util.HashMap<>();
        for (int i = 0; i < RifleNames.SLOTS.size(); i++) {
            menu.getSlot(AssemblyTableMenu.FIRST_CHIP + i).set(chip(RifleNames.SLOTS.get(i), 1));
            every.put(RifleNames.SLOTS.get(i), 1);
        }
        ItemStack full = menu.getSlot(AssemblyTableMenu.DRILL_SLOT).getItem();
        check("all_ten_chips_fit", every.size() == 10 && every.equals(ModContent.RIFLE.fittedAugments(full)));
        ItemStack preview = ModContent.RIFLE.previewStack(full);
        check("preview_is_a_marked_copy", preview != null && preview != full && preview.is(ModContent.RIFLE));
        menu.clickMenuButton(player, AssemblyTableMenu.EJECT);
        menu.removed(player);
        player.getInventory().clearContent();

        BlockPos dock = base.above(6);
        level.setBlock(dock, com.itmecasey.arcdriller.ModContent.STATION.defaultBlockState(), 3);
        if (level.getBlockEntity(dock) instanceof com.itmecasey.arcdriller.block.ChargingStationBlockEntity station) {
            ItemStack gun = new ItemStack(ModContent.RIFLE);
            station.setEnergy(50_000);
            station.dock(gun);
            com.itmecasey.arcdriller.block.ChargingStationBlockEntity.serverTick(level, dock, level.getBlockState(dock), station);
            check("dock_charges_the_rifle", ArcDrillItem.energy(station.drill()) > 0 && station.energy() < 50_000);
            check("dock_syncs_the_rifle", station.getUpdatePacket() != null && station.drill().is(ModContent.RIFLE));
            station.undock();
        } else {
            check("dock_charges_the_rifle", false);
        }
        level.removeBlock(dock, false);

        ItemStack gun = rifle(Map.of(), level);
        player.getInventory().clearContent();
        ItemStack pack = new ItemStack(com.itmecasey.arcdriller.ModContent.BATTERIES.get(0));
        ArcDrillItem.setEnergy(pack, 100_000);
        player.getInventory().setItem(5, pack);
        ArcDrillItem.setEnergy(gun, 0);
        com.itmecasey.arcdriller.item.DrillMining.refill(player, gun);
        check("battery_pack_fills_the_rifle", ArcDrillItem.energy(gun) > 0);
        player.getInventory().clearContent();

        InteractionHand off = InteractionHand.OFF_HAND;
        player.setItemInHand(off, rifle(Map.of(), level));
        check("firing_does_not_swing", ModContent.RIFLE.use(level, player, off).getResult() == net.minecraft.world.InteractionResult.CONSUME);
        player.getInventory().clearContent();
        clear(level, base);
    }

    private static void names(ServerLevel level) {
        boolean all = true;
        for (String name : RifleNames.ITEMS) {
            all &= BuiltInRegistries.ITEM.containsKey(ModContent.id(name)) && BuiltInRegistries.ITEM.get(ModContent.id(name)) == ModContent.items().get(name);
        }
        check("names_match_content", all);
        boolean sounds = true;
        for (String name : RifleNames.SOUNDS) {
            sounds &= BuiltInRegistries.SOUND_EVENT.containsKey(ModContent.id(name));
        }
        check("sounds_registered", sounds);
        // only in a run with ModJS installed (-PmodjsJar=<jar>)
        String probe = ModJsProbe.run();
        if (probe != null) {
            LOGGER.info("ModJS probe: {}", probe.isEmpty() ? "ok" : probe);
            check("modjs_global_and_events", probe.isEmpty());
        }
        if (java.nio.file.Files.exists(level.getServer().getServerDirectory().resolve("modjs/server_scripts/arcweapons_check.js"))) {
            check("modjs_recipe_added", level.getServer().getRecipeManager()
                    .byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("arctest", "rifle_dirt")).isPresent());
        }
        boolean recipes = true;
        for (String name : new String[] {"arc_rifle", "rifle_stock", "helix_coil", "chain_arc_upgrade", "pierce_upgrade", "static_stun_upgrade",
                "looting_upgrade", "targeting_upgrade", "collector_upgrade"}) {
            boolean here = level.getServer().getRecipeManager().byKey(ModContent.id("assembly/" + name)).isPresent();
            if (!here) {
                LOGGER.info("missing recipe {}", name);
            }
            recipes &= here;
        }
        check("assembly_recipes_load", recipes);
        check("chips_stack_to_their_levels", new ItemStack(ModContent.items().get("chain_arc_upgrade")).getMaxStackSize() == 5
                && new ItemStack(ModContent.items().get("targeting_upgrade")).getMaxStackSize() == 1
                && new ItemStack(ModContent.items().get("looting_upgrade")).getMaxStackSize() == 3);
    }

    private static void table(ServerLevel level, ServerPlayer player, BlockPos pos) {
        player.getInventory().clearContent();
        AssemblyTableMenu menu = new AssemblyTableMenu(1, player.getInventory(), ContainerLevelAccess.create(level, pos));
        check("rifle_goes_in_the_bay", menu.getSlot(AssemblyTableMenu.DRILL_SLOT).mayPlace(new ItemStack(ModContent.RIFLE)));
        menu.getSlot(AssemblyTableMenu.DRILL_SLOT).set(new ItemStack(ModContent.RIFLE));
        check("table_shows_the_rifles_chips", menu.augments().equals(RifleNames.SLOTS));
        int capacity = AssemblyTableMenu.FIRST_CHIP + RifleNames.SLOTS.indexOf("capacity");
        int chain = AssemblyTableMenu.FIRST_CHIP + RifleNames.SLOTS.indexOf("chain_arc");
        int looting = AssemblyTableMenu.FIRST_CHIP + RifleNames.SLOTS.indexOf("looting");
        check("shared_chip_fits_the_rifle", menu.getSlot(capacity).mayPlace(chip("capacity", 1)));
        check("own_chip_fits_its_slot", menu.getSlot(chain).mayPlace(chip("chain_arc", 1)));
        check("drill_only_chip_is_refused", !menu.getSlot(chain).mayPlace(chip("speed", 1)) && !menu.getSlot(capacity).mayPlace(chip("chain_arc", 1)));
        menu.getSlot(chain).set(chip("chain_arc", 3));
        menu.getSlot(capacity).set(chip("capacity", 2));
        menu.getSlot(looting).set(chip("looting", 2));
        ItemStack held = menu.getSlot(AssemblyTableMenu.DRILL_SLOT).getItem();
        check("fitting_writes_the_rifle", Map.of("chain_arc", 3, "capacity", 2, "looting", 2).equals(held.get(com.itmecasey.arcdriller.ModContent.AUGMENTS)));
        check("capacity_chip_raises_capacity", ArcDrillItem.capacity(held) == 5_000_000);
        var lootingHolder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        check("looting_chip_is_the_enchantment", EnchantmentHelper.getItemEnchantmentLevel(lootingHolder, held) == 2);
        menu.clickMenuButton(player, AssemblyTableMenu.EJECT);
        check("eject_returns_the_rifle", player.getInventory().countItem(ModContent.RIFLE) == 1);
        menu.removed(player);
    }

    /** Every item the mod adds is built on the Assembly Table from exactly what its recipe asks for. */
    private static void crafting(MinecraftServer server, ServerPlayer player) {
        for (String name : RifleNames.ITEMS) {
            player.getInventory().clearContent();
            var id = ModContent.id("assembly/" + name);
            var holder = server.getRecipeManager().byKey(id);
            if (holder.isEmpty() || !(holder.get().value() instanceof com.itmecasey.arcdriller.recipe.AssemblyRecipe recipe)) {
                check("crafts_" + name, false);
                continue;
            }
            boolean refusedEmpty = !AssemblyTableMenu.build(player, id);
            int slot = 0;
            for (var counted : recipe.ingredients()) {
                player.getInventory().setItem(slot++, counted.ingredient().getItems()[0].copyWithCount(counted.count()));
            }
            boolean built = AssemblyTableMenu.build(player, id);
            var item = ModContent.items().get(name);
            int all = 0;
            for (ItemStack stack : player.getInventory().items) {
                all += stack.getCount();
            }
            check("crafts_" + name, refusedEmpty && built && player.getInventory().countItem(item) == 1 && all == 1);
        }
        player.getInventory().clearContent();
    }

    /** The settings page turns the chips down and back, on the rifle in hand. */
    private static void settings(ServerLevel level, ServerPlayer player) {
        ItemStack gun = rifle(Map.of("chain_arc", 5, "targeting", 1), level);
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        var menu = new com.itmecasey.arcweapons.menu.RifleSettingsMenu(2, player.getInventory());
        check("settings_start_at_the_chips", ArcRifleItem.upgrades(gun).chainHops() == 6 && ArcRifleItem.upgrades(gun).friendFilter());
        menu.clickMenuButton(player, com.itmecasey.arcweapons.menu.RifleSettingsMenu.button("jumps", 2));
        menu.clickMenuButton(player, com.itmecasey.arcweapons.menu.RifleSettingsMenu.button("targeting", 0));
        menu.clickMenuButton(player, com.itmecasey.arcweapons.menu.RifleSettingsMenu.button("volume", 40));
        check("settings_turn_the_chips_down", ArcRifleItem.upgrades(gun).chainHops() == 2 && ArcRifleItem.upgrades(gun).hostileLock()
                && Math.abs(ArcRifleItem.upgrades(gun).volume() - 0.4F) < 0.01F);
        menu.clickMenuButton(player, com.itmecasey.arcweapons.menu.RifleSettingsMenu.button("targeting", 0));
        check("targeting_cycles_to_all", ArcRifleItem.upgrades(gun).targeting() == RifleUpgrades.ALL);
        player.getInventory().clearContent();
    }

    private static void shots(ServerLevel level, ServerPlayer player, BlockPos base) {
        double x = base.getX() + 0.5;
        double y = base.getY();
        double z = base.getZ() + 0.5;
        InteractionHand hand = InteractionHand.MAIN_HAND;

        // bare: the first mob on the line takes a hit, and nothing behind it
        Zombie near = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        Zombie far = spawn(level, EntityType.ZOMBIE, x, y, z + 8);
        Zombie aside = spawn(level, EntityType.ZOMBIE, x + 6, y, z + 4);
        RifleUpgrades bare = RifleUpgrades.NONE;
        RifleShot.Result result = RifleShot.shoot(player, hand, bare);
        // a zombie has armor, so the hit takes a little less than the 6 it is dealt
        float firstLoss = near.getMaxHealth() - near.getHealth();
        check("bare_hits_the_first_mob", result.hits().size() == 1 && firstLoss > 0 && firstLoss <= RifleRules.DAMAGE);
        check("bare_spares_the_rest", far.getHealth() == far.getMaxHealth() && aside.getHealth() == aside.getMaxHealth());

        // range: the test world only has the spawn chunk loaded for mobs, so aim along its diagonal, 21 blocks corner to corner
        clear(level, base);
        player.setYRot(-45.0F);
        player.setYHeadRot(-45.0F);
        player.yHeadRotO = -45.0F;
        Zombie corner = spawn(level, EntityType.ZOMBIE, x + 15.0, y, z + 15.0);
        check("range_limits_the_shot", RifleShot.shoot(player, hand, bare).hits().isEmpty() && corner.getHealth() == corner.getMaxHealth());
        check("range_chip_reaches_further", RifleShot.shoot(player, hand, new RifleUpgrades(Map.of("range", 1))).hits().size() == 1
                && corner.getHealth() < corner.getMaxHealth());
        player.setYRot(0.0F);
        player.setYHeadRot(0.0F);
        player.yHeadRotO = 0.0F;
        clear(level, base);

        // pierce passes through, each mob taking less
        near = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        far = spawn(level, EntityType.ZOMBIE, x, y, z + 8);
        RifleUpgrades pierce = new RifleUpgrades(Map.of("pierce", 1));
        result = RifleShot.shoot(player, hand, pierce);
        check("pierce_hits_two_mobs", result.hits().size() == 2);
        float nearLoss = near.getMaxHealth() - near.getHealth();
        float farLoss = far.getMaxHealth() - far.getHealth();
        check("pierce_loses_damage", farLoss > 0 && farLoss < nearLoss);

        // chain: from the last mob on the line to a mob beside it, with less damage
        clear(level, base);
        near = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        Zombie beside = spawn(level, EntityType.ZOMBIE, x + 3, y, z + 4);
        Zombie beyondReach = spawn(level, EntityType.ZOMBIE, x + 30, y, z + 4);
        RifleUpgrades chain = new RifleUpgrades(Map.of("chain_arc", 2));
        result = RifleShot.shoot(player, hand, chain);
        check("chain_jumps_to_the_next_mob", result.hits().size() == 2 && result.hits().get(1).target() == beside);
        float jumpLoss = beside.getMaxHealth() - beside.getHealth();
        check("chain_loses_damage", jumpLoss > 0 && jumpLoss < near.getMaxHealth() - near.getHealth());
        check("chain_stops_out_of_reach", beyondReach.getHealth() == beyondReach.getMaxHealth());

        // friend filter: a villager and a named mob in front are spared, the zombie behind takes the shot
        clear(level, base);
        Villager villager = spawn(level, EntityType.VILLAGER, x, y, z + 3);
        Zombie named = spawn(level, EntityType.ZOMBIE, x, y, z + 5);
        named.setCustomName(net.minecraft.network.chat.Component.literal("Bob"));
        Zombie target = spawn(level, EntityType.ZOMBIE, x, y, z + 7);
        result = RifleShot.shoot(player, hand, new RifleUpgrades(Map.of("targeting", 1)));
        check("friend_filter_spares_friends", villager.getHealth() == villager.getMaxHealth() && named.getHealth() == named.getMaxHealth()
                && target.getHealth() < target.getMaxHealth());
        result = RifleShot.shoot(player, hand, RifleUpgrades.NONE);
        check("without_the_filter_the_villager_is_hit", villager.getHealth() < villager.getMaxHealth());

        // hostile lock: a cow in front is ignored
        clear(level, base);
        Cow cow = spawn(level, EntityType.COW, x, y, z + 3);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 6);
        RifleShot.shoot(player, hand, new RifleUpgrades(Map.of("targeting", 1), Map.of("targeting", 2)));
        check("hostile_lock_ignores_animals", cow.getHealth() == cow.getMaxHealth() && target.getHealth() < target.getMaxHealth());

        // static stun
        clear(level, base);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        RifleShot.shoot(player, hand, new RifleUpgrades(Map.of("static_stun", 1)));
        check("stun_slows_the_mob", target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));

        // collector: the kill's drops land in the inventory
        clear(level, base);
        player.getInventory().clearContent();
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        target.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        ((net.minecraft.world.entity.Mob) target).setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        target.setHealth(1.0F);
        result = RifleShot.shoot(player, hand, new RifleUpgrades(Map.of("collector", 1)));
        check("collector_takes_the_drops", result.kills() == 1 && player.getInventory().countItem(Items.DIAMOND_SWORD) == 1);
        clear(level, base);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        target.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        ((net.minecraft.world.entity.Mob) target).setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        target.setHealth(1.0F);
        player.getInventory().clearContent();
        RifleShot.shoot(player, hand, RifleUpgrades.NONE);
        check("without_collector_the_drops_stay", player.getInventory().countItem(Items.DIAMOND_SWORD) == 0
                && !level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(base).inflate(10), e -> true).isEmpty());

        // life draw: killing a mob gives the shooter back a share of its health
        clear(level, base);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        target.setHealth(1.0F);
        player.setHealth(4.0F);
        RifleShot.shoot(player, hand, new RifleUpgrades(Map.of("life_draw", 3)));
        // 30% of a zombie's 20 health is 6
        check("life_draw_heals_the_shooter", Math.abs(player.getHealth() - 10.0F) < 0.01F);
        clear(level, base);
        target = spawn(level, EntityType.ZOMBIE, x, y, z + 4);
        target.setHealth(1.0F);
        player.setHealth(4.0F);
        RifleShot.shoot(player, hand, RifleUpgrades.NONE);
        check("without_life_draw_nothing_is_taken", player.getHealth() == 4.0F);
        player.setHealth(player.getMaxHealth());

        // energy: a shot is paid for, an empty rifle does not fire
        clear(level, base);
        player.getInventory().clearContent();
        ItemStack gun = rifle(Map.of("efficiency", 2), level);
        player.setItemInHand(hand, gun);
        ArcDrillItem.setEnergy(gun, 100_000);
        int cost = new RifleUpgrades(Map.of("efficiency", 2)).shotCost();
        boolean fired = RifleShot.fire(player, hand);
        check("a_shot_costs_energy", fired && ArcDrillItem.energy(gun) == 100_000 - cost);
        ArcDrillItem.setEnergy(gun, cost - 1);
        check("empty_rifle_does_not_fire", !RifleShot.fire(player, hand) && ArcDrillItem.energy(gun) == cost - 1);
        clear(level, base);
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

package com.itmecasey.arcweapons.dev;

import com.itmecasey.arcdriller.DrillRules;
import com.itmecasey.arcdriller.block.ChargingStationBlockEntity;
import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.barelycore.api.client.BarelyCoreClient;
import java.io.IOException;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A development-only showcase for trying the rifle by hand: the rifle with every chip and bare, the chips, the machines and mobs
 * to shoot. Made fresh each time when {@code ARCWEAPONS_PLAY} is set, then left to the player.
 */
public final class PlayWorld {
    private static final Logger LOGGER = LoggerFactory.getLogger("ArcWeapons");
    private static final String WORLD = "arcweapons_play";
    private static final Map<String, Integer> ALL = Map.ofEntries(Map.entry("capacity", 5), Map.entry("efficiency", 5),
            Map.entry("range", 5), Map.entry("targeting", 1), Map.entry("chain_arc", 5),
            Map.entry("pierce", 5), Map.entry("static_stun", 5), Map.entry("looting", 3), Map.entry("collector", 1),
            Map.entry("life_draw", 3));

    private static boolean loading;
    private static boolean built;
    private static int idle;

    private PlayWorld() {
    }

    public static void install() {
        BarelyCoreClient.tick(minecraft -> tick());
    }

    private static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!loading) {
            create(minecraft);
        } else if (!built && minecraft.level != null && minecraft.player != null && ++idle > 40) {
            built = true;
            MinecraftServer server = minecraft.getSingleplayerServer();
            server.execute(() -> build(server));
        }
    }

    private static void create(Minecraft minecraft) {
        if (minecraft.getOverlay() != null || minecraft.level != null || minecraft.screen == null || ++idle < 20) {
            return;
        }
        LevelStorageSource source = minecraft.getLevelSource();
        if (source.levelExists(WORLD)) {
            try (LevelStorageSource.LevelStorageAccess access = source.createAccess(WORLD)) {
                access.deleteLevel();
            } catch (IOException e) {
                LOGGER.warn("ARCWEAPONS-PLAY could not delete the old world", e);
            }
        }
        LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.EASY, true, new GameRules(),
                WorldDataConfiguration.DEFAULT);
        loading = true;
        idle = 0;
        minecraft.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0L, false, false),
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static ItemStack rifle(MinecraftServer server, Map<String, Integer> chips) {
        ItemStack rifle = new ItemStack(ModContent.RIFLE);
        if (!chips.isEmpty()) {
            ModContent.RIFLE.applyAugments(rifle, chips, server.registryAccess());
        }
        ArcDrillItem.setEnergy(rifle, Integer.MAX_VALUE);
        return rifle;
    }

    private static void build(MinecraftServer server) {
        ServerLevel level = server.overworld();
        int g = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0);
        run(server, "gamerule doMobSpawning false");
        run(server, "gamerule doDaylightCycle false");
        run(server, "gamerule announceAdvancements false");
        run(server, "gamerule sendCommandFeedback false");
        run(server, "time set noon");
        run(server, "kill @e[type=!player]");
        run(server, "setblock 3 " + g + " 3 arcdriller:assembly_table[facing=north]");
        run(server, "setblock 1 " + g + " 3 arcdriller:charging_station[facing=north]");
        if (level.getBlockEntity(new BlockPos(1, g, 3)) instanceof ChargingStationBlockEntity station) {
            ItemStack docked = rifle(server, Map.of("capacity", 3, "chain_arc", 3, "pierce", 2));
            ArcDrillItem.setEnergy(docked, 1_000_000);
            station.setEnergy(DrillRules.STATION_CAPACITY);
            station.dock(docked);
        }
        String mob = " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f],ArmorItems:[{},{},{},{id:\"minecraft:leather_helmet\",Count:1b}]}";
        for (String at : new String[] {"0.5 %d 7", "0.5 %d 10", "3 %d 10", "-3 %d 11", "6 %d 13"}) {
            run(server, "summon minecraft:zombie " + String.format(at, g) + mob);
        }
        run(server, "summon minecraft:zombie -8 " + g + " 10 {NoAI:1b,Silent:1b,PersistenceRequired:1b,CustomName:'\"Named\"',ArmorItems:[{},{},{},{id:\"minecraft:leather_helmet\",Count:1b}]}");
        run(server, "summon minecraft:villager -4 " + g + " 6 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
        run(server, "summon minecraft:iron_golem -6 " + g + " 8 {NoAI:1b,Silent:1b,PlayerCreated:1b,PersistenceRequired:1b}");
        run(server, "summon minecraft:cow 6 " + g + " 6 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.teleportTo(0.5, g, 0.5);
            Inventory inventory = player.getInventory();
            inventory.clearContent();
            inventory.setItem(0, rifle(server, ALL));
            inventory.setItem(1, rifle(server, Map.of()));
            inventory.selected = 0;
            int slot = 2;
            for (String name : new String[] {"arc_pistol", "arc_smg", "arc_bow", "arc_sword", "energy_cell", "chain_arc_upgrade", "pierce_upgrade", "static_stun_upgrade", "looting_upgrade", "targeting_upgrade",
                    "collector_upgrade", "life_draw_upgrade"}) {
                inventory.setItem(slot++, new ItemStack(ModContent.items().get(name)));
            }
        }
        LOGGER.info("ARCWEAPONS-PLAY ready");
    }
}

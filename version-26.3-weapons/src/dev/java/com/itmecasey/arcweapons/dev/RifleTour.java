package com.itmecasey.arcweapons.dev;

import com.itmecasey.arcdriller.DrillRules;
import com.itmecasey.arcdriller.block.ChargingStationBlockEntity;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponNames;
import com.itmecasey.arcweapons.RifleShot;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import com.itmecasey.barelycore.api.client.BarelyCoreClient;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.item.ItemStack;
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
 * A development-only camera tour of the rifle: a flat world at night, mobs in a line, shots taken from first person and from
 * the side, the model bare and fully fitted. Frames go to {@code run/screenshots}, then the game quits. Runs only when
 * {@code ARCWEAPONS_SHOTS} is set. It drives the game from inside and never touches the real mouse or keyboard.
 */
public final class RifleTour {
    private static final Logger LOGGER = LoggerFactory.getLogger("ArcWeapons");
    private static final String WORLD = "arcweapons_shots";
    private static final String ALL = "capacity:5,efficiency:5,range:5,targeting:1,chain_arc:5,pierce:5,static_stun:5,looting:3,collector:1";

    private record Step(int delay, Runnable action) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static boolean loading;
    private static boolean planned;
    private static int idle;
    private static int wait;
    private static int ground;

    private RifleTour() {
    }

    private static boolean play;

    public static void install(boolean playing) {
        play = playing;
        BarelyCoreClient.tick(minecraft -> tick());
    }

    private static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!play && minecraft.mouseHandler.isMouseGrabbed()) {
            minecraft.mouseHandler.releaseMouse();
        }
        if (!loading) {
            createWorld(minecraft);
        } else if (!planned) {
            if (minecraft.level != null && minecraft.player != null && minecraft.gui.screen() == null && ++idle > 60) {
                planned = true;
                ground = minecraft.level.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0);
                plan();
            }
        } else {
            if (wait > 0) {
                wait--;
                return;
            }
            Step step = STEPS.poll();
            if (step != null) {
                step.action().run();
                wait = STEPS.isEmpty() ? 0 : STEPS.peek().delay();
            }
        }
    }

    private static void createWorld(Minecraft minecraft) {
        if (minecraft.gui.overlay() != null || minecraft.level != null || minecraft.gui.screen() == null || ++idle < 20) {
            return;
        }
        minecraft.options.pauseOnLostFocus = false;
        if (!play) {
            minecraft.options.chatVisibility().set(ChatVisiblity.HIDDEN);
        }
        LevelStorageSource source = minecraft.getLevelSource();
        if (source.levelExists(WORLD)) {
            try (LevelStorageSource.LevelStorageAccess access = source.createAccess(WORLD)) {
                access.deleteLevel();
            } catch (IOException e) {
                LOGGER.warn("ARCWEAPONS-SHOTS could not delete the old world", e);
            }
        }
        LevelSettings settings = new LevelSettings(WORLD, GameType.SURVIVAL,
                new LevelSettings.DifficultySettings(Difficulty.EASY, false, false), true, WorldDataConfiguration.DEFAULT);
        loading = true;
        idle = 0;
        minecraft.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0L, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                new TitleScreen());
    }

    private static String mob(String type, double x, double z, String extra) {
        return "summon minecraft:" + type + " " + x + " " + (ground + 0.0) + " " + z
                + " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f]" + extra + "}";
    }

    /** A weapon for the hotbar: every chip it takes at its highest level, and full of energy or rounds. */
    private static String fitted(Weapon weapon) {
        StringBuilder chips = new StringBuilder();
        StringBuilder numbers = new StringBuilder();
        Map<String, Integer> levels = new HashMap<>();
        for (String augment : weapon.slots) {
            int level = WeaponNames.maxLevel(augment);
            levels.put(augment, level);
            chips.append(chips.isEmpty() ? "" : ",").append(augment).append(':').append(level);
            numbers.append(numbers.isEmpty() ? "" : ",").append(level).append('f');
        }
        String charge = weapon.usesCells() ? "arcweapons:ammo=" + new com.itmecasey.arcweapons.Chips(weapon, levels).magazine() : "arcdriller:energy=50000000";
        return "arcweapons:" + weapon.item + "[" + charge + ",arcdriller:augments={" + chips + "},minecraft:custom_model_data={floats:[" + numbers
                + "]},minecraft:enchantments={\"minecraft:looting\":3}]";
    }

    /**
     * A world to play in: creative, daylight, all five weapons with every chip they take in the hotbar with Energy Cells beside
     * them, the machines, and mobs to try them on. Nothing quits.
     */
    private static void playPlan() {
        int g = ground;
        then(1, () -> {
            server("time set day", "weather clear", "gamemode creative", "kill @e[type=!player]", "clear @p");
            stand(0.0F, 0.0F);
            Weapon[] weapons = Weapon.values();
            for (int i = 0; i < weapons.length; i++) {
                server("item replace entity @p hotbar." + i + " with " + fitted(weapons[i]));
            }
            server("item replace entity @p hotbar.5 with arcweapons:energy_cell 16",
                    "item replace entity @p hotbar.6 with arcdriller:assembly_table",
                    "item replace entity @p hotbar.7 with arcdriller:charging_station",
                    "item replace entity @p hotbar.8 with arcdriller:battery_pack_4",
                    "give @p arcdriller:generator", "give @p minecraft:coal 64",
                    "setblock 3 " + g + " 3 arcdriller:assembly_table[facing=north]",
                    "setblock 1 " + g + " 3 arcdriller:charging_station[facing=north]");
            String helmet = ",equipment:{head:{id:\"minecraft:leather_helmet\"}}";
            server(mob("zombie", 0.5, 7.0, helmet), mob("zombie", 0.5, 10.0, helmet), mob("zombie", 3.0, 10.0, helmet),
                    mob("zombie", -3.0, 11.0, helmet), mob("zombie", 6.0, 13.0, helmet),
                    "summon minecraft:villager -4 " + g + " 6 {NoAI:1b,PersistenceRequired:1b}",
                    "summon minecraft:iron_golem -6 " + g + " 8 {NoAI:1b,PlayerCreated:1b,PersistenceRequired:1b}",
                    "summon minecraft:cow 6 " + g + " 6 {NoAI:1b,PersistenceRequired:1b}",
                    "summon minecraft:zombie -8 " + g + " 10 {NoAI:1b,PersistenceRequired:1b,CustomName:'\"Named\"',equipment:{head:{id:\"minecraft:leather_helmet\"}}}");
            Minecraft.getInstance().player.getInventory().setSelectedSlot(0);
        });
        then(20, () -> dockRifle(g, "capacity:3,chain_arc:3,pierce:2"));
    }

    /** With a recipe viewer installed: the rifle's recipes must be in the Assembly Table category the viewer is given. */
    private static void viewerPlan(String viewer) {
        then(100, () -> Minecraft.getInstance().gui.setScreen(
                new net.minecraft.client.gui.screens.inventory.InventoryScreen(Minecraft.getInstance().player)));
        then(30, () -> {
            var pages = com.itmecasey.arcdriller.compat.AssemblyPages.pages();
            long rifle = pages.stream().filter(page -> page.id().getNamespace().equals(ModContent.MODID)).count();
            boolean opened = true;
            try {
                switch (viewer) {
                    case "bei" -> Class.forName("com.itmecasey.bei.client.RecipePopup").getMethod("openType", String.class).invoke(null, "arcdriller:assembly");
                    case "jei" -> Class.forName("com.itmecasey.arcdriller.compat.jei.ArcJeiPlugin").getMethod("show").invoke(null);
                    default -> Class.forName("com.itmecasey.arcdriller.compat.rei.ArcReiPlugin").getMethod("show").invoke(null);
                }
            } catch (ReflectiveOperationException e) {
                opened = false;
                LOGGER.error("could not open " + viewer, e);
            }
            LOGGER.info("ARCWEAPONS-VIEWER-RESULT {} opened={} rifle_recipes={} of {}", viewer, opened, rifle, WeaponNames.ITEMS.size());
        });
        shot(60, "viewer_" + viewer);
        then(40, () -> {
            LOGGER.info("ARCWEAPONS-SHOTS done");
            Minecraft.getInstance().stop();
        });
    }

    /** Every weapon held in first person, in daylight, and all five icons in the hotbar. */
    private static void weaponsPlan() {
        String[] weapons = {"arc_rifle", "arc_pistol", "arc_smg", "arc_bow", "arc_sword"};
        then(20, () -> {
            server("time set noon", "weather clear", "kill @e[type=!player]", "clear @p");
            stand(0.0F, 0.0F);
            Minecraft.getInstance().player.getInventory().setSelectedSlot(0);
        });
        for (String weapon : weapons) {
            then(5, () -> server("kill @e[type=!player]", "item replace entity @p weapon.mainhand with arcweapons:" + weapon));
            shot(weapon.equals("arc_rifle") ? 150 : 40, "held_" + weapon);
        }
        then(5, () -> {
            for (int i = 0; i < weapons.length; i++) {
                server("item replace entity @p hotbar." + i + " with arcweapons:" + weapons[i]);
            }
        });
        shot(40, "weapon_icons");
        // each weapon firing, to see that its effect leaves its tip
        for (Weapon weapon : Weapon.values()) {
            then(30, () -> server("kill @e[type=!player]", "item replace entity @p weapon.mainhand with " + fitted(weapon)));
            then(40, () -> onServer(server -> {
                var player = server.getPlayerList().getPlayers().get(0);
                ItemStack stack = player.getMainHandItem();
                var chips = ((com.itmecasey.arcweapons.item.ArcWeaponItem) stack.getItem()).chips(stack);
                switch (weapon) {
                    case RIFLE -> RifleShot.shoot(player, InteractionHand.MAIN_HAND, chips);
                    case PISTOL, SMG -> com.itmecasey.arcweapons.Guns.fire(player, InteractionHand.MAIN_HAND);
                    case BOW -> com.itmecasey.arcweapons.PlasmaArrows.release(player, InteractionHand.MAIN_HAND, 40);
                    case SWORD -> com.itmecasey.arcweapons.Blade.wave(player, stack, chips);
                }
            }));
            shot(3, "fire_" + weapon.key() + "_a");
            shot(2, "fire_" + weapon.key() + "_b");
        }
        then(30, () -> {
            server("item replace entity @p weapon.mainhand with " + fitted(Weapon.PISTOL));
        });
        then(10, () -> onServer(server -> com.itmecasey.arcweapons.Menus.SETTINGS.open(server.getPlayerList().getPlayers().get(0),
                net.minecraft.network.chat.Component.translatable("gui.arcweapons.settings.pistol"), true,
                (id, inventory, who) -> new com.itmecasey.arcweapons.menu.WeaponSettingsMenu(id, inventory))));
        shot(60, "settings_wheel");
        then(30, () -> {
            LOGGER.info("ARCWEAPONS-SHOTS done");
            Minecraft.getInstance().stop();
        });
    }

    /**
     * Puts each weapon into the Assembly Table every way a player tries, from the tab the table opens on: dragged onto the
     * middle of the window, clicked up and clicked down, and shift-clicked.
     */
    private static void tablePlan() {
        int g = ground;
        then(20, () -> {
            server("time set noon", "weather clear", "gamemode creative", "kill @e[type=!player]", "clear @p",
                    "setblock 0 " + g + " 2 arcdriller:assembly_table[facing=north]");
            stand(0.0F, 45.0F);
            Minecraft.getInstance().player.getInventory().setSelectedSlot(0);
        });
        for (Weapon weapon : Weapon.values()) {
            for (String way : new String[] {"drag", "click", "shift"}) {
                then(15, () -> server("clear @p", "item replace entity @p hotbar.0 with " + fitted(weapon)));
                then(20, () -> {
                    Minecraft minecraft = Minecraft.getInstance();
                    var pos = new net.minecraft.core.BlockPos(0, g, 2);
                    minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(
                            net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
                });
                then(20, () -> attempt(way));
                then(20, () -> report(weapon, way));
                then(5, () -> Minecraft.getInstance().player.closeContainer());
            }
        }
        then(30, () -> {
            LOGGER.info("ARCWEAPONS-SHOTS done");
            Minecraft.getInstance().stop();
        });
    }

    private static net.minecraft.client.input.MouseButtonEvent mouse(double x, double y) {
        return new net.minecraft.client.input.MouseButtonEvent(x, y,
                new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
    }

    private static void attempt(String way) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.gui.screen() instanceof com.itmecasey.arcdriller.client.AssemblyTableScreen table)) {
            LOGGER.info("ARCWEAPONS-TABLE no screen");
            return;
        }
        var menu = table.getMenu();
        int index = menu.slots.size() - 9;
        var slot = menu.slots.get(index);
        var from = mouse(table.panelLeft() + slot.x + 8, table.panelTop() + slot.y + 8);
        var to = mouse(table.panelLeft() + 88, table.panelTop() + 77);
        switch (way) {
            case "drag" -> {
                table.mouseClicked(from, false);
                table.mouseDragged(to, to.x() - from.x(), to.y() - from.y());
                table.mouseReleased(to);
            }
            case "click" -> {
                table.mouseClicked(from, false);
                table.mouseReleased(from);
                table.mouseClicked(to, false);
                table.mouseReleased(to);
            }
            default -> minecraft.gameMode.handleContainerInput(menu.containerId, index, 0,
                    net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, minecraft.player);
        }
    }

    /** What the server has in the bay, which is what counts. */
    private static void report(Weapon weapon, String way) {
        onServer(server -> {
            var menu = server.getPlayerList().getPlayers().get(0).containerMenu;
            LOGGER.info("ARCWEAPONS-TABLE {} {} {} server bay={} carried={}", weapon.key(), way, menu.getClass().getSimpleName(),
                    menu.slots.get(0).getItem(), menu.getCarried());
        });
    }

    private static final int[] FPS = new int[2];

    /** One phase of the benchmark: the average of the game's own FPS count over eight seconds, after six to settle. */
    private static void measure(String name) {
        then(120, () -> FPS[0] = FPS[1] = 0);
        for (int i = 0; i < 8; i++) {
            then(20, () -> {
                FPS[0] += Minecraft.getInstance().getFps();
                FPS[1]++;
            });
        }
        then(1, () -> {
            var window = Minecraft.getInstance().getWindow();
            LOGGER.info("ARCWEAPONS-SHOTS bench {} fps {} at {}x{}", name, FPS[0] / FPS[1], window.getWidth(), window.getHeight());
        });
    }

    /** Fifteen item displays in view, five columns of three; {@code item} gives what the one in each column holds. */
    private static void displays(java.util.function.IntFunction<String> item) {
        server("kill @e[type=!player]");
        for (int column = 0; column < 5; column++) {
            for (int row = 0; row < 3; row++) {
                String tag = "d" + column + row;
                server("summon minecraft:item_display " + (4.1 - column * 1.8) + " " + (ground + 0.85 + row * 1.25) + " 5.5 {Tags:[\"" + tag
                        + "\"],item_display:\"fixed\",billboard:\"vertical\",brightness:{sky:15,block:15},"
                        + "transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[1.5f,1.5f,1.5f]}}",
                        "item replace entity @e[type=minecraft:item_display,tag=" + tag + ",limit=1] contents with " + item.apply(column));
            }
        }
    }

    /**
     * "python scripts/client_tour.py show": the frame rate with fifteen fully chipped weapons on item displays in view, against
     * the same view empty and with vanilla swords, and a frame of the weapons displayed and dropped.
     */
    private static void showPlan() {
        Weapon[] weapons = Weapon.values();
        then(1, () -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.options.framerateLimit().set(260);
            minecraft.options.enableVsync().set(false);
            minecraft.options.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
            server("time set noon", "weather clear", "gamemode creative", "clear @p");
            stand(0.0F, 0.0F);
            minecraft.player.getInventory().setSelectedSlot(0);
            hud(false);
            displays(column -> fitted(weapons[column]));
        });
        then(200, () -> { });
        measure("15 weapons on displays");
        then(1, () -> server("kill @e[type=!player]"));
        measure("no displays");
        then(1, () -> displays(column -> "minecraft:iron_sword"));
        measure("15 vanilla swords on displays");
        then(1, () -> displays(column -> fitted(weapons[column])));
        measure("15 weapons on displays again");
        then(1, () -> {
            stand(0.0F, 14.0F);
            for (int i = 0; i < weapons.length; i++) {
                server("summon minecraft:item " + (2.3 - i * 0.9) + " " + ground + " 2.9 {Tags:[\"drop" + i
                        + "\"],PickupDelay:32767,Item:{id:\"minecraft:stone\"}}",
                        "item replace entity @e[type=minecraft:item,tag=drop" + i + ",limit=1] contents with " + fitted(weapons[i]));
            }
        });
        shot(80, "show");
        then(20, () -> {
            LOGGER.info("ARCWEAPONS-SHOTS done");
            Minecraft.getInstance().stop();
        });
    }

    private static void plan() {
        String viewer = System.getenv("ARCWEAPONS_VIEWER");
        if ("show".equals(viewer)) {
            showPlan();
            return;
        }
        if ("table".equals(viewer)) {
            tablePlan();
            return;
        }
        if ("weapons".equals(viewer)) {
            weaponsPlan();
            return;
        }
        if (viewer != null) {
            viewerPlan(viewer);
            return;
        }
        if (play) {
            playPlan();
            return;
        }
        int g = ground;
        then(1, () -> {
            server("time set midnight", "weather clear", "kill @e[type=!player]", "clear @p");
            stand(0.0F, 0.0F);
            give("");
            Minecraft.getInstance().player.getInventory().setSelectedSlot(0);
        });
        // the first kill grants an advancement and its toast would sit in every frame: get it out of the way and let it fade
        then(2, () -> {
            server(mob("zombie", 0.5, 4.0, ",Health:1f"));
            give("");
        });
        then(10, RifleTour::fire);
        then(200, () -> server("kill @e[type=minecraft:zombie]", "kill @e[type=minecraft:item]", "kill @e[type=minecraft:experience_orb]"));
        // the model, bare and fully fitted, held in first person and on a stand
        shot(40, "hand_bare");
        then(2, () -> give(ALL));
        shot(30, "hand_all");
        then(2, () -> {
            server("summon minecraft:item_display 0.5 " + (g + 1.6) + " 2.6 {Rotation:[90f,0f],item_display:\"none\",item:{id:\"arcweapons:arc_rifle\",components:{}}}");
            server("summon minecraft:armor_stand -2.2 " + (g + 1.6) + " 2.6 {NoGravity:1b,Invisible:1b,Marker:1b,Rotation:[-90f,0f]}");
        });
        then(20, () -> camera(true));
        shot(12, "model_bare");
        then(2, () -> {
            server("kill @e[type=minecraft:item_display]",
                    "summon minecraft:item_display 0.5 " + (g + 1.6) + " 2.6 {Rotation:[90f,0f],item_display:\"none\",item:{id:\"arcweapons:arc_rifle\","
                            + "components:{\"arcdriller:augments\":{" + ALL + "},\"minecraft:custom_model_data\":{floats:" + floats(ALL) + "}}}}");
        });
        shot(12, "model_all");
        then(2, () -> {
            camera(false);
            server("kill @e[type=minecraft:item_display]", "kill @e[type=minecraft:armor_stand]");
        });

        // mobs in a line, and two off it for the chain
        then(2, () -> server(mob("zombie", 0.5, 5.5, ""), mob("zombie", 0.5, 8.0, ""), mob("zombie", 0.5, 10.5, ""),
                mob("zombie", 3.0, 10.5, ""), mob("zombie", 5.0, 12.5, ""),
                "summon minecraft:armor_stand -4.0 " + (g + 1.7) + " 6.0 {NoGravity:1b,Invisible:1b,Marker:1b,Rotation:[-90f,5f]}"));
        // first person, bare rifle then pierce and chain
        for (String fitted : new String[] {"", "pierce:3", "chain_arc:5,pierce:2,static_stun:3", ALL}) {
            String name = fitted.isEmpty() ? "bare" : fitted.equals(ALL) ? "all" : fitted.replace(":", "").replace(",", "_");
            then(5, () -> {
                camera(false);
                hud(true);
                give(fitted);
                heal();
            });
            then(5, RifleTour::fire);
            shot(1, "fp_" + name + "_a");
            shot(2, "fp_" + name + "_b");
            then(25, () -> camera(true));
            then(5, RifleTour::fire);
            shot(1, "side_" + name + "_a");
            shot(2, "side_" + name + "_b");
            shot(5, "side_" + name + "_c");
        }
        // the rifle in the Charging Station, charging, seen from the side
        then(5, () -> {
            server("kill @e[type=!player]", "setblock 1 " + g + " 3 arcdriller:charging_station[facing=north]",
                    "summon minecraft:armor_stand -0.35 " + (g + 1.7) + " 1.7 {NoGravity:1b,Invisible:1b,Marker:1b,Rotation:[-25f,27f]}");
            dockRifle(g, ALL);
        });
        then(30, () -> camera(true));
        shot(10, "dock_rifle");
        shot(20, "dock_rifle_b");
        // the icons in the hotbar, then the Upgrade tab with a fully fitted rifle in the bay
        then(5, () -> {
            camera(false);
            hud(true);
            server("kill @e[type=!player]", "clear @p");
            give(ALL);
            String[] icons = {"chain_arc_upgrade", "pierce_upgrade", "static_stun_upgrade", "looting_upgrade", "targeting_upgrade", "collector_upgrade", "life_draw_upgrade"};
            for (int i = 0; i < icons.length; i++) {
                server("item replace entity @p hotbar." + (i + 1) + " with arcweapons:" + icons[i]);
            }
        });
        shot(40, "icons");
        then(5, () -> onServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            BlockPos pos = player.blockPosition().east(2);
            player.level().setBlock(pos, net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getValue(com.itmecasey.arcdriller.ModContent.id("assembly_table")).defaultBlockState(), 3);
            com.itmecasey.arcdriller.ArcDriller.openTable(player, net.minecraft.network.chat.Component.literal("Assembly Table"), pos);
        }));
        then(40, () -> {
            if (Minecraft.getInstance().gui.screen() instanceof com.itmecasey.arcdriller.client.AssemblyTableScreen table) {
                table.show(true);
            }
            onServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().get(0);
                if (player.containerMenu instanceof com.itmecasey.arcdriller.menu.AssemblyTableMenu menu) {
                    ItemStack rifle = new ItemStack(ModContent.RIFLE);
                    ModContent.RIFLE.applyAugments(rifle, parse(ALL + ",life_draw:3"), server.registryAccess());
                    menu.getSlot(0).set(rifle);
                    menu.broadcastChanges();
                }
            });
        });
        shot(50, "table_upgrade");
        then(5, () -> onServer(server -> server.getPlayerList().getPlayers().get(0).closeContainer()));
        then(20, () -> onServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            ItemStack rifle = new ItemStack(ModContent.RIFLE);
            ModContent.RIFLE.applyAugments(rifle, parse(ALL + ",life_draw:3"), server.registryAccess());
            player.setItemInHand(InteractionHand.MAIN_HAND, rifle);
            com.itmecasey.arcweapons.Menus.SETTINGS.open(player, net.minecraft.network.chat.Component.translatable("gui.arcweapons.settings.rifle"), true,
                    (id, inventory, who) -> new com.itmecasey.arcweapons.menu.WeaponSettingsMenu(id, inventory));
        }));
        shot(200, "settings");
        then(5, () -> onServer(server -> server.getPlayerList().getPlayers().get(0).closeContainer()));
        then(40, () -> {
            LOGGER.info("ARCWEAPONS-SHOTS done");
            Minecraft.getInstance().stop();
        });
    }

    /** Docks a rifle with every chip in the station at x = 1, z = 3, with the station full, so it charges. */
    private static void dockRifle(int g, String fitted) {
        onServer(server -> {
            if (server.overworld().getBlockEntity(new BlockPos(1, g, 3)) instanceof ChargingStationBlockEntity station) {
                ItemStack rifle = new ItemStack(ModContent.RIFLE);
                ModContent.RIFLE.applyAugments(rifle, parse(fitted), server.registryAccess());
                com.itmecasey.arcdriller.item.ArcDrillItem.setEnergy(rifle, 1_000_000);
                station.setEnergy(DrillRules.STATION_CAPACITY);
                station.dock(rifle);
            }
        });
    }

    private static Map<String, Integer> parse(String fitted) {
        Map<String, Integer> out = new HashMap<>();
        for (String entry : fitted.isEmpty() ? new String[0] : fitted.split(",")) {
            out.put(entry.split(":")[0], Integer.parseInt(entry.split(":")[1]));
        }
        return out;
    }

    private static void heal() {
        server("kill @e[type=minecraft:zombie]");
        server(mob("zombie", 0.5, 5.5, ""), mob("zombie", 0.5, 8.0, ""), mob("zombie", 0.5, 10.5, ""),
                mob("zombie", 3.0, 10.5, ""), mob("zombie", 5.0, 12.5, ""));
    }

    /** The tiers an item model reads, as a list of floats, from "chain_arc:3,pierce:2". */
    private static String floats(String fitted) {
        Map<String, Integer> tiers = new HashMap<>();
        for (String entry : fitted.isEmpty() ? new String[0] : fitted.split(",")) {
            tiers.put(entry.split(":")[0], Integer.parseInt(entry.split(":")[1]));
        }
        return Weapon.RIFLE.slots.stream().map(name -> tiers.getOrDefault(name, 0) + "f").collect(Collectors.joining(",", "[", "]"));
    }

    private static void give(String fitted) {
        String components = "arcdriller:energy=50000000" + (fitted.isEmpty() ? "" : ",arcdriller:augments={" + fitted + "},minecraft:custom_model_data={floats:" + floats(fitted) + "}");
        server("item replace entity @p weapon.mainhand with arcweapons:arc_rifle[" + components + "]");
    }

    /** Fires the held rifle on the server, with the chips it has. */
    private static void fire() {
        onServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof ArcRifleItem) {
                RifleShot.shoot(player, InteractionHand.MAIN_HAND, ModContent.RIFLE.chips(stack));
            }
        });
    }

    private static void stand(float yaw, float pitch) {
        server("tp @p 0.5 " + ground + " 0.5 " + yaw + " " + pitch);
    }

    private static void camera(boolean side) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setCameraEntity(minecraft.player);
        if (side) {
            for (var entity : minecraft.level.entitiesForRendering()) {
                if (entity instanceof ArmorStand) {
                    minecraft.setCameraEntity(entity);
                }
            }
        }
    }

    private static void hud(boolean visible) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.hud.isHidden() == visible) {
            minecraft.gui.hud.toggle();
        }
    }

    private static void then(int delay, Runnable action) {
        STEPS.add(new Step(delay, action));
    }

    private static void shot(int delay, String name) {
        then(delay, () -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.gui.hud.getChat().clearMessages(false);
            Screenshot.grab(minecraft.gameDirectory, "arcweapons_" + name + ".png", minecraft.gameRenderer.mainRenderTarget(), 1,
                    message -> LOGGER.info("ARCWEAPONS-SHOTS saved {}", name));
        });
    }

    private static void onServer(java.util.function.Consumer<MinecraftServer> action) {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        if (server != null) {
            server.execute(() -> action.accept(server));
        }
    }

    private static void server(String... commands) {
        onServer(server -> {
            for (String command : commands) {
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
            }
        });
    }
}

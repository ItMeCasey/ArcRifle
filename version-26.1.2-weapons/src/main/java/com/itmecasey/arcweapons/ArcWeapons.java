package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.Augments;
import com.itmecasey.arcweapons.menu.WeaponSettingsMenu;
import com.itmecasey.arcweapons.script.KubeJsBridge;
import com.itmecasey.arcweapons.script.ModJsBridge;
import com.itmecasey.arcweapons.script.WeaponApi;
import com.itmecasey.barelycore.api.compat.BarelyCoreMods;
import com.itmecasey.barelycore.api.event.BarelyCoreEvents;
import com.itmecasey.barelycore.api.menu.BarelyCoreMenu;
import com.itmecasey.barelycore.api.registration.BarelyCoreRegistrations;
import com.itmecasey.barelycore.api.registration.BarelyCoreRegistrations.Entry;
import com.itmecasey.barelycore.api.registration.BarelyCoreTabs;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;

/**
 * Everything the mod registers and wires up, through Barely Core. The loader's entry point calls {@link #init} from the mod
 * constructor, then adds only what has no Core counterpart.
 *
 * <p>Nothing here may touch {@link ModContent} while it runs: items can only be built once the game opens its registries,
 * so every value is asked for through a supplier that Core calls at that moment.
 */
public final class ArcWeapons {
    private ArcWeapons() {
    }

    public static void init(Path gameDir) {
        List<Entry<Item>> items = new ArrayList<>();
        for (String name : WeaponNames.ITEMS) {
            items.add(new Entry<>(ModContent.MODID, name, id -> ModContent.items().get(name)));
        }
        BarelyCoreRegistrations.registerAll(Registries.ITEM, items);

        List<Entry<DataComponentType<?>>> components = new ArrayList<>();
        components.add(new Entry<>(ModContent.MODID, "settings", id -> ModContent.SETTINGS));
        components.add(new Entry<>(ModContent.MODID, "ammo", id -> ModContent.AMMO));
        components.add(new Entry<>(ModContent.MODID, "reload", id -> ModContent.RELOAD));
        BarelyCoreRegistrations.registerAll(Registries.DATA_COMPONENT_TYPE, components);

        Menus.SETTINGS = BarelyCoreMenu.register(ModContent.MODID, "weapon_settings", ByteBufCodecs.BOOL,
                (id, inventory, open) -> new WeaponSettingsMenu(id, inventory));

        List<Entry<SoundEvent>> sounds = new ArrayList<>();
        for (String name : WeaponNames.SOUNDS) {
            sounds.add(new Entry<>(ModContent.MODID, name, id -> ModContent.sound(name)));
        }
        BarelyCoreRegistrations.registerAll(Registries.SOUND_EVENT, sounds);

        // the chips this mod adds are found by the Assembly Table through Arc Driller
        WeaponNames.OWN.keySet().forEach(augment -> Augments.register(augment, () -> ModContent.items().get(augment + "_upgrade")));

        BarelyCoreTabs.register(ModContent.MODID, "main", Component.translatable("itemGroup.arcweapons"),
                () -> ModContent.RIFLE, output -> ModContent.items().values().forEach(output::accept));

        BarelyCoreEvents.serverStarted(server -> WeaponApi.read(new ScriptReads(server)));
        BarelyCoreEvents.serverStopping(server -> {
            WeaponApi.read(null);
            Bolts.clear();
            PlasmaArrows.clear();
            Blade.clear();
        });
        BarelyCoreEvents.serverTick(server -> {
            Bolts.tick();
            PlasmaArrows.tick();
            Blade.tick();
        });

        // optional scripting: the ArcWeapons global for ModJS, and a helper script for KubeJS
        if (BarelyCoreMods.isLoaded("modjs")) {
            ModJsBridge.install();
        }
        if (BarelyCoreMods.isLoaded("kubejs")) {
            KubeJsBridge.install(gameDir);
        }
    }
}

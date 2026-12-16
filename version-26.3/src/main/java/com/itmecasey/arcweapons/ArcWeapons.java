package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.Augments;
import com.itmecasey.arcweapons.net.ShotPayload;
import com.itmecasey.arcweapons.script.KubeJsBridge;
import com.itmecasey.arcweapons.script.ModJsBridge;
import com.itmecasey.arcweapons.script.RifleApi;
import com.itmecasey.barelycore.api.compat.BarelyCoreMods;
import com.itmecasey.barelycore.api.event.BarelyCoreEvents;
import com.itmecasey.barelycore.api.network.BarelyCorePayloads;
import com.itmecasey.barelycore.api.registration.BarelyCoreRegistrations;
import com.itmecasey.barelycore.api.registration.BarelyCoreRegistrations.Entry;
import com.itmecasey.barelycore.api.registration.BarelyCoreTabs;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import com.itmecasey.arcweapons.menu.RifleSettingsMenu;
import com.itmecasey.barelycore.api.menu.BarelyCoreMenu;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;

/**
 * Everything the mod registers and wires up, written once against Barely Core so that it does not depend on the loader. A
 * loader's entry point calls {@link #init} from the mod constructor, then adds only what has no Core counterpart.
 *
 * <p>Nothing here may touch {@link ModContent} while it runs: items can only be built once the game opens its registries,
 * so every value is asked for through a supplier that Core calls at that moment.
 */
public final class ArcWeapons {
    private ArcWeapons() {
    }

    public static void init(Path gameDir) {
        List<Entry<Item>> items = new ArrayList<>();
        for (String name : RifleNames.ITEMS) {
            items.add(new Entry<>(ModContent.MODID, name, id -> ModContent.items().get(name)));
        }
        BarelyCoreRegistrations.registerAll(Registries.ITEM, items);

        List<Entry<DataComponentType<?>>> components = new ArrayList<>();
        components.add(new Entry<>(ModContent.MODID, "settings", id -> ModContent.SETTINGS));
        BarelyCoreRegistrations.registerAll(Registries.DATA_COMPONENT_TYPE, components);

        Menus.SETTINGS = BarelyCoreMenu.register(ModContent.MODID, "rifle_settings", ByteBufCodecs.BOOL,
                (id, inventory, open) -> new RifleSettingsMenu(id, inventory));

        List<Entry<SoundEvent>> sounds = new ArrayList<>();
        for (String name : RifleNames.SOUNDS) {
            sounds.add(new Entry<>(ModContent.MODID, name, id -> ModContent.sounds().get(name)));
        }
        BarelyCoreRegistrations.registerAll(Registries.SOUND_EVENT, sounds);

        // the chips this mod adds are found by the Assembly Table through Arc Driller
        RifleNames.OWN.keySet().forEach(augment -> Augments.register(augment, () -> ModContent.items().get(augment + "_upgrade")));

        BarelyCoreTabs.register(ModContent.MODID, "main", Component.translatable("itemGroup.arcweapons"),
                () -> ModContent.RIFLE, output -> ModContent.items().values().forEach(output::accept));

        BarelyCorePayloads.playToClient(ShotPayload.TYPE, ShotPayload.CODEC,
                (payload, player) -> com.itmecasey.arcweapons.client.HelixBeam.add(payload));

        BarelyCoreEvents.serverStarted(server -> RifleApi.read(new ScriptReads(server)));
        BarelyCoreEvents.serverStopping(server -> RifleApi.read(null));

        // optional scripting: the ArcWeapons global for ModJS, and a helper script for KubeJS
        if (BarelyCoreMods.isLoaded("modjs")) {
            ModJsBridge.install();
        }
        if (BarelyCoreMods.isLoaded("kubejs")) {
            KubeJsBridge.install(gameDir);
        }
    }
}

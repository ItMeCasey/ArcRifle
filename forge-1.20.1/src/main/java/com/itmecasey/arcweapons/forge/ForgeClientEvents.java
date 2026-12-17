package com.itmecasey.arcweapons.forge;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.client.SmgWalk;
import com.itmecasey.arcweapons.client.WeaponModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
// core-bypass: per-stack baked item models; Core has no model loading hook
import net.minecraftforge.client.event.ModelEvent;
// core-bypass: walking speed while the SMG's trigger is held; Core has no input hook
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client-only hooks: each weapon is drawn from a base model and one piece per fitted chip, and the SMG does not slow to a crawl. */
final class ForgeClientEvents {
    private ForgeClientEvents() {
    }

    static void install(IEventBus modBus) {
        modBus.addListener(ForgeClientEvents::pieces);
        modBus.addListener(ForgeClientEvents::weapons);
        // core-bypass: walking speed while the SMG's trigger is held; Core has no input hook
        MinecraftForge.EVENT_BUS.addListener(ForgeClientEvents::walk);
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    static void pieces(ModelEvent.RegisterAdditional event) {
        WeaponModel.pieces().forEach(event::register);
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    static void weapons(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        for (Weapon weapon : Weapon.values()) {
            models.computeIfPresent(new ModelResourceLocation(ModContent.id(weapon.item), "inventory"),
                    (key, model) -> WeaponModel.wrap(weapon, model, models::get));
        }
    }

    // core-bypass: walking speed while the SMG's trigger is held; Core has no input hook
    static void walk(MovementInputUpdateEvent event) {
        SmgWalk.apply(event.getEntity(), event.getInput());
    }
}

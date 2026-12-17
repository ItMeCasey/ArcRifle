package com.itmecasey.arcweapons.forge;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.client.WeaponModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
// core-bypass: per-stack baked item models; Core has no model loading hook
import net.minecraftforge.client.event.ModelEvent;
// core-bypass: movement speed while an item is used; Core has no counterpart
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client-only hooks: the weapons' models and the SMG's walking speed. Never loaded on a dedicated server. */
final class ForgeClientEvents {
    private ForgeClientEvents() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(ForgeClientEvents::pieces);
        modBus.addListener(ForgeClientEvents::models);
        // core-bypass: movement speed while an item is used; Core has no counterpart
        MinecraftForge.EVENT_BUS.addListener(ForgeClientEvents::movement);
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    private static void pieces(ModelEvent.RegisterAdditional event) {
        WeaponModel.riflePieces().forEach(id -> event.register(new ModelResourceLocation(id, "standalone")));
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    private static void models(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        for (Weapon weapon : Weapon.values()) {
            models.computeIfPresent(new ModelResourceLocation(ModContent.id(weapon.item), "inventory"),
                    (key, model) -> weapon == Weapon.RIFLE
                            ? WeaponModel.rifle(model, id -> models.get(new ModelResourceLocation(id, "standalone")))
                            : WeaponModel.wrap(weapon, model));
        }
    }

    /**
     * Full auto is held down like a bow, but must not slow the player to a crawl. This version has no use-effects component: the
     * game takes a using player's movement to a fifth right after this event, so for the SMG it is raised to end up at 0.8.
     */
    // core-bypass: movement speed while an item is used; Core has no counterpart
    private static void movement(MovementInputUpdateEvent event) {
        var player = event.getEntity();
        if (player.isUsingItem() && !player.isPassenger() && player.getUseItem().is(ModContent.SMG)) {
            event.getInput().leftImpulse *= 4.0F;
            event.getInput().forwardImpulse *= 4.0F;
        }
    }
}

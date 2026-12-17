package com.itmecasey.arcweapons.neoforge;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.client.ReloadMotion;
import com.itmecasey.arcweapons.client.WeaponModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
// core-bypass: per-stack baked item models; Core has no model loading hook
import net.neoforged.neoforge.client.event.ModelEvent;
// core-bypass: movement speed while an item is used; Core has no counterpart
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
// core-bypass: NeoForge's first person hand transform for an item; Core has no counterpart
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
// core-bypass: NeoForge's first person hand transform for an item; Core has no counterpart
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;

/** The client-only hooks: the weapons' models, the reload motion and the SMG's walking speed. Never loaded on a dedicated server. */
final class NeoForgeClient {
    private NeoForgeClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(NeoForgeClient::pieces);
        modBus.addListener(NeoForgeClient::models);
        modBus.addListener(NeoForgeClient::extensions);
        // core-bypass: movement speed while an item is used; Core has no counterpart
        NeoForge.EVENT_BUS.addListener(NeoForgeClient::movement);
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    private static void pieces(ModelEvent.RegisterAdditional event) {
        WeaponModel.riflePieces().forEach(id -> event.register(ModelResourceLocation.standalone(id)));
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    private static void models(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        for (Weapon weapon : Weapon.values()) {
            models.computeIfPresent(new ModelResourceLocation(ModContent.id(weapon.item), "inventory"),
                    (key, model) -> weapon == Weapon.RIFLE
                            ? WeaponModel.rifle(model, id -> models.get(ModelResourceLocation.standalone(id)))
                            : WeaponModel.wrap(weapon, model));
        }
    }

    // core-bypass: NeoForge's first person hand transform for an item; Core has no counterpart
    private static void extensions(RegisterClientExtensionsEvent event) {
        // core-bypass: NeoForge's first person hand transform for an item; Core has no counterpart
        event.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                   float partialTick, float equipProcess, float swingProcess) {
                ReloadMotion.apply(pose, arm, stack, partialTick);
                // vanilla still places the item; this only moves it from there
                return false;
            }
        }, ModContent.PISTOL, ModContent.SMG);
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

package com.itmecasey.arcweapons.neoforge;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.ReloadMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
// core-bypass: NeoForge's first person hand transform for an item; Core has no counterpart
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
// core-bypass: NeoForge's first person hand transform for an item; Core has no counterpart
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** The client-only hooks. */
final class NeoForgeClient {
    private NeoForgeClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(NeoForgeClient::extensions);
    }

    // core-bypass: NeoForge's first person hand transform for an item; Core has no counterpart
    private static void extensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack pose, PlayerRenderState player, HumanoidArm arm, ItemStack stack,
                                                   float partialTick, float equipProcess, float swingProcess) {
                ReloadMotion.apply(pose, arm, stack, partialTick);
                // vanilla still places the item; this only moves it from there
                return false;
            }
        }, ModContent.PISTOL, ModContent.SMG);
    }
}

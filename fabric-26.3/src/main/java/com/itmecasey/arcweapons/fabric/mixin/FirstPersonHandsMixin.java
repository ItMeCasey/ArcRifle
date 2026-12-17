package com.itmecasey.arcweapons.fabric.mixin;

import com.itmecasey.arcweapons.client.ReloadMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The first person reload motion. It goes on right after the arm's pose is pushed, before vanilla places the item, which is where
 * NeoForge and Forge call {@code applyForgeHandTransform}. {@link ReloadMotion} does nothing for anything but a reloading gun.
 */
// core-bypass: Fabric has no first person hand transform hook for an item, and Core has no counterpart
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsMixin {
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void arcweapons$reload(PlayerRenderState player, FirstPersonHandsAndItemsRenderState state, float partialTick, float xRot,
                                   InteractionHand hand, float attack, ItemStack stack, float inverseArmHeight, PoseStack pose,
                                   SubmitNodeCollector collector, int light, CallbackInfo info) {
        if (player.avatarRenderState == null) {
            return;
        }
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.avatarRenderState.mainArm : player.avatarRenderState.mainArm.getOpposite();
        ReloadMotion.apply(pose, arm, stack, partialTick);
    }
}

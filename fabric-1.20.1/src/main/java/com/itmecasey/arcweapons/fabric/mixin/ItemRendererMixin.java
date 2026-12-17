package com.itmecasey.arcweapons.fabric.mixin;

import com.itmecasey.arcweapons.client.WeaponModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** In the Charging Station's cradle the bow and the sword are drawn from the copies that lie along it. */
// core-bypass: Fabric has no per-context hook for a baked item model, and Core has no counterpart
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private BakedModel arcweapons$cradle(BakedModel model, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack pose,
                                         MultiBufferSource buffers, int light, int overlay, BakedModel original) {
        return WeaponModel.forContext(model, context);
    }
}

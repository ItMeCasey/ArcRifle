package com.itmecasey.arcweapons.fabric.mixin;

import com.itmecasey.arcweapons.item.ArcSwordItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The sword hears of a swing, where NeoForge calls {@code onEntitySwing}. */
// core-bypass: Fabric has no item hook for a swing, and Core has no counterpart
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
    private void arcweapons$swing(InteractionHand hand, boolean sendToSwingingEntity, CallbackInfo info) {
        LivingEntity entity = (LivingEntity) (Object) this;
        ItemStack stack = entity.getItemInHand(hand);
        if (stack.getItem() instanceof ArcSwordItem sword && sword.onEntitySwing(stack, entity, hand)) {
            info.cancel();
        }
    }
}

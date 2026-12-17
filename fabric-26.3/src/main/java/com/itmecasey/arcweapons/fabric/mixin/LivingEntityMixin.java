package com.itmecasey.arcweapons.fabric.mixin;

import com.itmecasey.arcweapons.item.ArcSwordItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The sword hears of a swing, where NeoForge calls {@code onEntitySwing}. */
// core-bypass: Fabric has no item hook for a swing, and Core has no counterpart
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z", at = @At("HEAD"), cancellable = true)
    private void arcweapons$swing(InteractionHand hand, SwingAnimation animation, boolean sendToSwingingEntity, CallbackInfoReturnable<Boolean> info) {
        LivingEntity entity = (LivingEntity) (Object) this;
        ItemStack stack = entity.getItemInHand(hand);
        if (stack.getItem() instanceof ArcSwordItem sword && sword.onEntitySwing(stack, entity, hand)) {
            info.setReturnValue(true);
        }
    }
}

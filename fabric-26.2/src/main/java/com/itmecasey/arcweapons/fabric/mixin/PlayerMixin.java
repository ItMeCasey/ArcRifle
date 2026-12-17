package com.itmecasey.arcweapons.fabric.mixin;

import com.itmecasey.arcweapons.item.ArcSwordItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The sword hears of an attack before anything of it has happened, where NeoForge and Forge call {@code onLeftClickEntity}. */
// core-bypass: Fabric has no item hook for attacking an entity, and Core has no counterpart
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void arcweapons$attack(Entity entity, CallbackInfo info) {
        Player player = (Player) (Object) this;
        ItemStack stack = player.getMainHandItem();
        if (!player.isSpectator() && stack.getItem() instanceof ArcSwordItem sword && sword.onLeftClickEntity(stack, player, entity)) {
            info.cancel();
        }
    }
}

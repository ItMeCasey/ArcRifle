package com.itmecasey.arcweapons.fabric.mixin;

import com.itmecasey.arcweapons.client.SmgWalk;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Walking speed while the SMG's trigger is held, between the input being read and vanilla's slowdown for using an item. */
// core-bypass: Fabric has no input hook, and Core has no counterpart
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Shadow
    public Input input;

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/Input;tick(ZF)V", shift = At.Shift.AFTER))
    private void arcweapons$walk(CallbackInfo info) {
        SmgWalk.apply((LocalPlayer) (Object) this, input);
    }
}

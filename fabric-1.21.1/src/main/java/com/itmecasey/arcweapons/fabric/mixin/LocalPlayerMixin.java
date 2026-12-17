package com.itmecasey.arcweapons.fabric.mixin;

import com.itmecasey.arcweapons.ModContent;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Full auto is held down like a bow, but must not slow the player to a crawl. This version has no use-effects component, so the
 * fifth the game takes a using player's movement to becomes 0.8 while the SMG is what is used.
 */
// core-bypass: Fabric has no hook for the movement speed while an item is used, and Core has no counterpart
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @ModifyConstant(method = "aiStep", constant = @Constant(floatValue = 0.2F))
    private float arcweapons$smgSpeed(float slowed) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        return player.getUseItem().is(ModContent.SMG) ? 0.8F : slowed;
    }
}

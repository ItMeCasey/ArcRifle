package com.itmecasey.arcweapons.client;

import com.itmecasey.arcweapons.ModContent;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.player.Player;

/**
 * Full auto is held down like a bow, but must not slow the player to a crawl. This version slows anyone using an item to 0.2
 * with no way for the item to say otherwise, so the input is raised beforehand to come out at 0.8. Each loader calls this
 * between reading the input and that slowdown.
 */
public final class SmgWalk {
    private SmgWalk() {
    }

    public static void apply(Player player, Input input) {
        if (player.isUsingItem() && !player.isPassenger() && player.getUseItem().is(ModContent.SMG)) {
            input.leftImpulse *= 4.0F;
            input.forwardImpulse *= 4.0F;
        }
    }
}

package com.itmecasey.arcweapons.client;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.item.ArcGunItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/** The first person reload: while a gun is reloading it dips, rolls toward the player and comes back up as the reload ends. */
public final class ReloadMotion {
    private ReloadMotion() {
    }

    /** How far into its reload a gun is, 0 to 1, or -1 if it is not reloading. */
    public static float progress(ItemStack stack, float partialTick) {
        Integer left = ModContent.RELOAD.get(stack);
        if (left == null || !(stack.getItem() instanceof ArcGunItem gun)) {
            return -1.0F;
        }
        int total = Math.max(1, gun.chips(stack).reloadTicks());
        return com.itmecasey.arcdriller.Java17.clamp((total - left + partialTick) / total, 0.0F, 1.0F);
    }

    /** Moves the pose for a gun held in this arm, around where vanilla is about to draw it. */
    public static void apply(PoseStack pose, HumanoidArm arm, ItemStack stack, float partialTick) {
        float progress = progress(stack, partialTick);
        if (progress < 0) {
            return;
        }
        // eases down over the first quarter, holds, and eases back up over the last
        float edge = Math.min(1.0F, Math.min(progress, 1.0F - progress) * 4.0F);
        float amount = edge * edge * (3.0F - 2.0F * edge);
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        float x = 0.56F * side;
        float y = -0.52F;
        float z = -0.72F;
        pose.translate(x, y - 0.18F * amount, z);
        pose.mulPose(Axis.ZP.rotationDegrees(38.0F * amount * side));
        pose.mulPose(Axis.XP.rotationDegrees(-22.0F * amount));
        pose.translate(-x, -y, -z);
    }
}

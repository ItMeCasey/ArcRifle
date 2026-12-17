package com.itmecasey.arcweapons.forge;

import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.client.ReloadMotion;
import com.itmecasey.arcweapons.item.ArcGunItem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
// core-bypass: Forge's first person hand transform for an item; Core has no counterpart
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** The pistol and the SMG on Forge, which asks the item class for its client extensions. */
public final class ForgeArcGunItem extends ArcGunItem {
    public ForgeArcGunItem(Properties properties, Weapon weapon) {
        super(properties, weapon);
    }

    /** Only called on the client. */
    @Override
    // core-bypass: Forge's first person hand transform for an item; Core has no counterpart
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // core-bypass: Forge's first person hand transform for an item; Core has no counterpart
        consumer.accept(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                   float partialTick, float equipProcess, float swingProcess) {
                ReloadMotion.apply(pose, arm, stack, partialTick);
                // vanilla still places the item; this only moves it from there
                return false;
            }
        });
    }
}

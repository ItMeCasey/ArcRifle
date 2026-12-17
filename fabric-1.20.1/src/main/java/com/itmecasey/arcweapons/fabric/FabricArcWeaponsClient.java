package com.itmecasey.arcweapons.fabric;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.client.ArcWeaponsClient;
import com.itmecasey.arcweapons.client.WeaponModel;
import net.fabricmc.api.ClientModInitializer;
// core-bypass: per-stack baked item models; Core has no model loading hook
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** Fabric client entry: the settings screen, and every weapon's model wrapped to show its chips. */
public final class FabricArcWeaponsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ArcWeaponsClient.init();
        // core-bypass: per-stack baked item models; Core has no model loading hook
        ModelLoadingPlugin.register(plugin -> {
            plugin.addModels(WeaponModel.pieces());
            plugin.modifyModelAfterBake().register((model, context) -> {
                if (context.id() instanceof ModelResourceLocation top && top.getNamespace().equals(ModContent.MODID)
                        && top.getVariant().equals("inventory")) {
                    Weapon weapon = WeaponModel.byItem(top.getPath());
                    if (weapon != null) {
                        return WeaponModel.wrap(weapon, model, id -> Minecraft.getInstance().getModelManager().getModel(id));
                    }
                }
                return model;
            });
        });
    }
}

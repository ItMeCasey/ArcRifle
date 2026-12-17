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

/** Fabric client entry: the settings screen, and the weapons' models wrapped to show their chips. */
public final class FabricArcWeaponsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ArcWeaponsClient.init();
        // core-bypass: per-stack baked item models; Core has no model loading hook
        ModelLoadingPlugin.register(plugin -> {
            plugin.addModels(WeaponModel.riflePieces());
            plugin.modifyModelAfterBake().register((model, context) -> {
                ModelResourceLocation top = context.topLevelId();
                if (top == null || !top.getVariant().equals("inventory")) {
                    return model;
                }
                for (Weapon weapon : Weapon.values()) {
                    if (top.id().equals(ModContent.id(weapon.item))) {
                        return weapon == Weapon.RIFLE
                                ? WeaponModel.rifle(model, id -> Minecraft.getInstance().getModelManager().getModel(id))
                                : WeaponModel.wrap(weapon, model);
                    }
                }
                return model;
            });
        });
    }
}

package com.itmecasey.arcweapons.fabric;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.ArcRifleClient;
import com.itmecasey.arcweapons.client.RifleModel;
import net.fabricmc.api.ClientModInitializer;
// core-bypass: per-stack baked item models; Core has no model loading hook
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** Fabric client entry: the beam is drawn in Arc Driller's pass, and the rifle's model is wrapped to show its chips. */
public final class FabricArcRifleClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ArcRifleClient.init();
        // core-bypass: per-stack baked item models; Core has no model loading hook
        ModelLoadingPlugin.register(plugin -> {
            plugin.addModels(RifleModel.pieces());
            plugin.modifyModelAfterBake().register((model, context) -> {
                return context.id() instanceof ModelResourceLocation top && top.getNamespace().equals(ModContent.MODID)
                        && top.getPath().equals("arc_rifle") && top.getVariant().equals("inventory")
                        ? RifleModel.wrap(model, id -> Minecraft.getInstance().getModelManager().getModel(id)) : model;
            });
        });
    }
}

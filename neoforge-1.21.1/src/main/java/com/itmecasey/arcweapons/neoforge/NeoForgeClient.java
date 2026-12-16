package com.itmecasey.arcweapons.neoforge;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.RifleModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
// core-bypass: per-stack baked item models; Core has no model loading hook
import net.neoforged.neoforge.client.event.ModelEvent;

/** Client-only hooks: the rifle is drawn from its base model and one piece for each fitted chip. Never loaded on a dedicated server. */
// core-bypass: per-stack baked item models; Core has no model loading hook
@EventBusSubscriber(modid = ModContent.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class NeoForgeClient {
    private NeoForgeClient() {
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    @SubscribeEvent
    public static void pieces(ModelEvent.RegisterAdditional event) {
        RifleModel.pieces().forEach(id -> event.register(ModelResourceLocation.standalone(id)));
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    @SubscribeEvent
    public static void rifle(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        models.computeIfPresent(new ModelResourceLocation(ModContent.id("arc_rifle"), "inventory"),
                (key, model) -> RifleModel.wrap(model, id -> models.get(ModelResourceLocation.standalone(id))));
    }
}

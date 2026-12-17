package com.itmecasey.arcweapons.forge;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.RifleModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
// core-bypass: per-stack baked item models; Core has no model loading hook
import net.minecraftforge.client.event.ModelEvent;

/** Client-only model hooks: the rifle is drawn from a base model and one piece per fitted chip. */
final class ForgeClientEvents {
    private ForgeClientEvents() {
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    static void pieces(ModelEvent.RegisterAdditional event) {
        RifleModel.pieces().forEach(id -> event.register(new ModelResourceLocation(id, "standalone")));
    }

    // core-bypass: per-stack baked item models; Core has no model loading hook
    static void rifle(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        models.computeIfPresent(new ModelResourceLocation(ModContent.id("arc_rifle"), "inventory"),
                (key, model) -> RifleModel.wrap(model, id -> models.get(new ModelResourceLocation(id, "standalone"))));
    }
}

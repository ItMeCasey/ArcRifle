package com.itmecasey.arcweapons.client;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.RifleNames;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The rifle's model with its chips on it, done as Arc Driller does the drill's on this version: there are no item definition
 * files, so the item's model is wrapped, and for each stack it returns the base model joined with the piece of every fitted
 * chip at its level. Each loader adds {@link #pieces()} to the models it bakes and wraps the rifle's model with {@link #wrap}.
 */
public final class RifleModel implements BakedModel {
    /** The base for the Assembly Table's large picture; the base as held is the item's own model. */
    private static final ResourceLocation PREVIEW = ModContent.id("item/preview/arc_rifle");

    /** Every model file the rifle is drawn from, apart from the item's own. */
    public static List<ResourceLocation> pieces() {
        List<ResourceLocation> ids = new ArrayList<>(List.of(PREVIEW));
        for (String name : RifleNames.SLOTS) {
            for (int tier = 1; tier <= levels(name); tier++) {
                ids.add(piece(name, tier, false));
                ids.add(piece(name, tier, true));
            }
        }
        return ids;
    }

    private static int levels(String chip) {
        // the chips shared with the drill have five levels
        return RifleNames.OWN.getOrDefault(chip, 5);
    }

    private static ResourceLocation piece(String chip, int tier, boolean preview) {
        return ModContent.id("item/" + (preview ? "preview/" : "") + "augment/" + chip + "_" + tier);
    }

    /** Wraps the rifle's baked model; {@code lookup} gives the baked model of each of {@link #pieces()}. */
    public static BakedModel wrap(BakedModel base, Function<ResourceLocation, BakedModel> lookup) {
        return new RifleModel(base, lookup);
    }

    private final BakedModel base;
    private final Function<ResourceLocation, BakedModel> lookup;
    private final Map<String, BakedModel> cache = new HashMap<>();
    private final ItemOverrides overrides = new ItemOverrides() {
        @Nullable
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            return forStack(stack);
        }
    };

    private RifleModel(BakedModel base, Function<ResourceLocation, BakedModel> lookup) {
        this.base = base;
        this.lookup = lookup;
    }

    private BakedModel forStack(ItemStack stack) {
        CustomModelData marker = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        boolean preview = marker != null && marker.value() == 1;
        Map<String, Integer> fitted = stack.getOrDefault(com.itmecasey.arcdriller.ModContent.AUGMENTS, Map.of());
        StringBuilder key = new StringBuilder(preview ? "p" : "h");
        for (String name : RifleNames.SLOTS) {
            key.append(tier(fitted, name));
        }
        return cache.computeIfAbsent(key.toString(), k -> {
            List<BakedModel> parts = new ArrayList<>();
            parts.add(preview ? lookup.apply(PREVIEW) : base);
            for (String name : RifleNames.SLOTS) {
                int tier = tier(fitted, name);
                if (tier > 0) {
                    parts.add(lookup.apply(piece(name, tier, preview)));
                }
            }
            return new Joined(parts);
        });
    }

    private static int tier(Map<String, Integer> fitted, String chip) {
        return Math.max(0, Math.min(levels(chip), fitted.getOrDefault(chip, 0)));
    }

    /** The pieces drawn together, with the first one's look and transforms. */
    private static final class Joined implements BakedModel {
        private final List<BakedModel> parts;

        Joined(List<BakedModel> parts) {
            this.parts = parts;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
            List<BakedQuad> quads = new ArrayList<>();
            for (BakedModel part : parts) {
                quads.addAll(part.getQuads(state, side, random));
            }
            return quads;
        }

        @Override
        public boolean useAmbientOcclusion() {
            return parts.get(0).useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return parts.get(0).isGui3d();
        }

        @Override
        public boolean usesBlockLight() {
            return parts.get(0).usesBlockLight();
        }

        @Override
        public boolean isCustomRenderer() {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return parts.get(0).getParticleIcon();
        }

        @Override
        public ItemTransforms getTransforms() {
            return parts.get(0).getTransforms();
        }

        @Override
        public ItemOverrides getOverrides() {
            return ItemOverrides.EMPTY;
        }
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return base.getQuads(state, side, random);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return base.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return base.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return base.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return base.getParticleIcon();
    }

    @Override
    public ItemTransforms getTransforms() {
        return base.getTransforms();
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }
}

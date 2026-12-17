package com.itmecasey.arcweapons.client;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponNames;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * A weapon's model with its chips on it. This version has no item definition files, so the item's model is wrapped, and for each
 * stack it returns the base model (a drawn bow has its own) joined with the piece of every fitted chip at its level.
 *
 * <p>Dropped or framed, where the full model is too heavy to draw many times, a weapon is drawn as its flat icon with one sheet
 * per fitted chip; see {@link #forContext}.
 *
 * <p>The rifle's parts are ordinary model files: each loader adds {@link #riflePieces()} to the models it bakes and hands them
 * back through {@link #rifle}. The other four weapons' parts turn elements by angles this version's model loader refuses, so
 * they are baked here by {@link WeaponParts}. Each loader wraps the other four with {@link #wrap}.
 */
public final class WeaponModel implements BakedModel {
    /**
     * The Charging Station draws a docked tool with no display context. The bow and the sword stand upright in their models, so
     * there they are turned to lie along the cradle.
     */
    private static final ItemTransform ALONG_THE_CRADLE = new ItemTransform(new Vector3f(-90.0F, 0.0F, 0.0F), new Vector3f(),
            new Vector3f(1.0F, 1.0F, 1.0F));

    /** Every model file the rifle is drawn from, apart from the item's own. */
    public static List<ResourceLocation> riflePieces() {
        List<ResourceLocation> ids = new ArrayList<>(List.of(ModContent.id(base(Weapon.RIFLE, true))));
        for (String name : Weapon.RIFLE.slots) {
            for (int tier = 1; tier <= WeaponNames.maxLevel(name); tier++) {
                ids.add(ModContent.id(piece(Weapon.RIFLE, name, tier, false)));
                ids.add(ModContent.id(piece(Weapon.RIFLE, name, tier, true)));
            }
        }
        return ids;
    }

    /** The model to draw in this display context; Forge and NeoForge ask the model itself, Fabric asks from a mixin. */
    public static BakedModel forContext(BakedModel model, ItemDisplayContext context) {
        boolean world = context == ItemDisplayContext.GROUND || context == ItemDisplayContext.FIXED;
        return world && model instanceof Joined joined && joined.flat != null ? joined.flat : model;
    }

    static String base(Weapon weapon, boolean preview) {
        return "item/" + (preview ? "preview/" : "") + weapon.item;
    }

    static String piece(Weapon weapon, String chip, int tier, boolean preview) {
        // the rifle's pieces are older than the other weapons' and have no folder of their own
        String folder = weapon == Weapon.RIFLE ? "" : weapon.item + "/";
        return "item/" + (preview ? "preview/" : "") + "augment/" + folder + chip + "_" + tier;
    }

    /** Wraps the rifle's baked model; {@code lookup} gives the baked model of each of {@link #riflePieces()}. */
    public static BakedModel rifle(BakedModel base, Function<ResourceLocation, BakedModel> lookup) {
        return new WeaponModel(Weapon.RIFLE, base, path -> lookup.apply(ModContent.id(path)));
    }

    /** Wraps the item model of the pistol, the SMG, the bow or the sword. */
    public static BakedModel wrap(Weapon weapon, BakedModel base) {
        WeaponParts parts = new WeaponParts();
        return new WeaponModel(weapon, base, parts::get);
    }

    private final Weapon weapon;
    private final BakedModel base;
    private final Function<String, BakedModel> source;
    private final Map<String, BakedModel> cache = new HashMap<>();
    private final WeaponParts icons = new WeaponParts();
    private final ItemOverrides overrides = new ItemOverrides() {
        @Nullable
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            return forStack(stack, entity);
        }
    };

    private WeaponModel(Weapon weapon, BakedModel base, Function<String, BakedModel> source) {
        this.weapon = weapon;
        this.base = base;
        this.source = source;
    }

    /** The base this stack is drawn from: the bow's follows how long it has been drawn. */
    private String baseFor(ItemStack stack, @Nullable LivingEntity entity, boolean preview) {
        if (weapon == Weapon.BOW && !preview && entity != null && entity.isUsingItem() && entity.getUseItem() == stack) {
            float drawn = (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F;
            return "item/arc_bow_pulling_" + (drawn >= 0.9F ? 2 : drawn >= 0.65F ? 1 : 0);
        }
        return base(weapon, preview);
    }

    private BakedModel forStack(ItemStack stack, @Nullable LivingEntity entity) {
        CustomModelData marker = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        boolean preview = marker != null && marker.value() == 1;
        Map<String, Integer> fitted = stack.getOrDefault(com.itmecasey.arcdriller.ModContent.AUGMENTS, Map.of());
        String first = baseFor(stack, entity, preview);
        StringBuilder key = new StringBuilder(first);
        for (String name : weapon.slots) {
            key.append('.').append(tier(fitted, name));
        }
        return cache.computeIfAbsent(key.toString(), k -> {
            List<BakedModel> parts = new ArrayList<>();
            parts.add(weapon == Weapon.RIFLE && !preview ? base : source.apply(first));
            for (String name : weapon.slots) {
                int tier = tier(fitted, name);
                if (tier > 0) {
                    parts.add(source.apply(piece(weapon, name, tier, preview)));
                }
            }
            ItemTransforms transforms = parts.get(0).getTransforms();
            if (weapon == Weapon.BOW || weapon == Weapon.SWORD) {
                transforms = new ItemTransforms(transforms) {
                    @Override
                    public ItemTransform getTransform(ItemDisplayContext context) {
                        return context == ItemDisplayContext.NONE ? ALONG_THE_CRADLE : super.getTransform(context);
                    }
                };
            }
            return new Joined(parts, transforms, preview ? null : flat(fitted));
        });
    }

    private Joined flat(Map<String, Integer> fitted) {
        List<BakedModel> sheets = new ArrayList<>();
        sheets.add(icons.get("item/icon/" + weapon.item));
        for (String name : weapon.slots) {
            int tier = tier(fitted, name);
            if (tier > 0) {
                sheets.add(icons.get("item/icon/" + weapon.item + "/" + name + "_" + tier));
            }
        }
        return new Joined(sheets, sheets.get(0).getTransforms(), null);
    }

    private static int tier(Map<String, Integer> fitted, String chip) {
        return Math.max(0, Math.min(WeaponNames.maxLevel(chip), fitted.getOrDefault(chip, 0)));
    }

    /** The pieces drawn together, with the first one's look. */
    private static final class Joined implements BakedModel {
        private final List<BakedModel> parts;
        private final ItemTransforms transforms;
        final Joined flat;

        Joined(List<BakedModel> parts, ItemTransforms transforms, @Nullable Joined flat) {
            this.parts = parts;
            this.transforms = transforms;
            this.flat = flat;
        }

        /**
         * Forge and NeoForge ask the model for its transform and draw what comes back. Declared without @Override: the method
         * does not exist on Fabric.
         */
        // core-bypass: the loaders' per-context baked model hook; Core has no model hook
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
            BakedModel drawn = forContext(this, context);
            drawn.getTransforms().getTransform(context).apply(leftHand, pose);
            return drawn;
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
            return transforms;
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

package com.itmecasey.arcweapons.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponNames;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.Nullable;

/**
 * A weapon's model with its chips on it. This version has no item definition files, so the item's model is wrapped: for each
 * stack it returns the base model (for the bow, the one for how far it is drawn) joined with the piece of every fitted chip at
 * its level, and for the Charging Station's cradle the bow and the sword switch to the copies that lie along it. Each loader
 * adds {@link #pieces()} to the models it bakes and wraps every weapon's model with {@link #wrap}. Dropped or framed, where the
 * full model is too heavy to draw many times, a weapon is drawn as its flat icon with one sheet per fitted chip.
 */
public final class WeaponModel implements BakedModel {
    /** Tint indexes from here up name a rotation in {@code arc_rotations.json}; written by the build. */
    private static final int ROTATED = 1000;
    private static List<QuadRotation> rotations;

    /** Every model file the weapons are drawn from, apart from the items' own. */
    public static List<ResourceLocation> pieces() {
        List<ResourceLocation> ids = new ArrayList<>();
        for (Weapon weapon : Weapon.values()) {
            ids.add(ModContent.id("item/preview/" + weapon.item));
            ids.add(ModContent.id("item/icon/" + weapon.item));
            if (weapon == Weapon.BOW) {
                for (int stage = 0; stage < 3; stage++) {
                    ids.add(pulling(stage));
                }
            }
            if (docks(weapon)) {
                ids.add(ModContent.id("item/" + weapon.item + "_dock"));
            }
            for (String chip : weapon.slots) {
                for (int tier = 1; tier <= WeaponNames.maxLevel(chip); tier++) {
                    ids.add(piece(weapon, chip, tier, ""));
                    ids.add(piece(weapon, chip, tier, "preview"));
                    ids.add(sheet(weapon, chip, tier));
                    if (docks(weapon)) {
                        ids.add(piece(weapon, chip, tier, "dock"));
                    }
                }
            }
        }
        return ids;
    }

    private static boolean docks(Weapon weapon) {
        return weapon == Weapon.BOW || weapon == Weapon.SWORD;
    }

    private static ResourceLocation pulling(int stage) {
        return ModContent.id("item/arc_bow_pulling_" + stage);
    }

    /** A chip's piece: {@code kind} is empty as held, "preview" for the table's large picture, "dock" for the cradle. */
    private static ResourceLocation piece(Weapon weapon, String chip, int tier, String kind) {
        // the rifle came first, and its pieces are not in a folder of their own
        String folder = weapon == Weapon.RIFLE ? "" : weapon.item + (kind.equals("dock") ? "_dock" : "") + "/";
        return ModContent.id("item/" + (kind.equals("preview") ? "preview/" : "") + "augment/" + folder + chip + "_" + tier);
    }

    /** A chip's sheet of the flat icon. */
    private static ResourceLocation sheet(Weapon weapon, String chip, int tier) {
        return ModContent.id("item/icon/" + weapon.item + "/" + chip + "_" + tier);
    }

    /** The weapon whose item model has this path, or null. */
    public static Weapon byItem(String path) {
        for (Weapon weapon : Weapon.values()) {
            if (weapon.item.equals(path)) {
                return weapon;
            }
        }
        return null;
    }

    /** Wraps a weapon's baked model; {@code lookup} gives the baked model of each of {@link #pieces()}. */
    public static BakedModel wrap(Weapon weapon, BakedModel base, Function<ResourceLocation, BakedModel> lookup) {
        return new WeaponModel(weapon, base, lookup);
    }

    /** The model to draw in this display context; Forge asks the model itself, Fabric asks from a mixin. */
    public static BakedModel forContext(BakedModel model, ItemDisplayContext context) {
        if (!(model instanceof Joined joined)) {
            return model;
        }
        return switch (context) {
            case NONE -> joined.dock != null ? joined.dock : model;
            case GROUND, FIXED -> joined.flat != null ? joined.flat : model;
            default -> model;
        };
    }

    private static synchronized List<QuadRotation> rotations() {
        if (rotations == null) {
            List<QuadRotation> read = new ArrayList<>();
            try (InputStream in = WeaponModel.class.getResourceAsStream("/assets/arcweapons/arc_rotations.json")) {
                if (in == null) {
                    throw new IllegalStateException("arc_rotations.json is missing from the jar");
                }
                JsonArray all = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
                for (var entry : all) {
                    JsonArray r = entry.getAsJsonArray();
                    read.add(new QuadRotation("xyz".indexOf(r.get(0).getAsString()), r.get(1).getAsDouble(),
                            r.get(2).getAsDouble(), r.get(3).getAsDouble(), r.get(4).getAsDouble()));
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            rotations = read;
        }
        return rotations;
    }

    private static BakedQuad turned(BakedQuad quad) {
        int index = quad.getTintIndex() - ROTATED;
        if (index < 0 || index >= rotations().size()) {
            return quad;
        }
        QuadRotation rotation = rotations().get(index);
        int[] vertices = quad.getVertices().clone();
        int stride = vertices.length / 4;
        float[][] corners = new float[4][];
        for (int i = 0; i < 4; i++) {
            int at = i * stride;
            float[] p = rotation.apply(Float.intBitsToFloat(vertices[at]), Float.intBitsToFloat(vertices[at + 1]), Float.intBitsToFloat(vertices[at + 2]));
            vertices[at] = Float.floatToRawIntBits(p[0]);
            vertices[at + 1] = Float.floatToRawIntBits(p[1]);
            vertices[at + 2] = Float.floatToRawIntBits(p[2]);
            if (stride > 7) {
                // a normal baked in for the old corners no longer holds; with none, the face's direction is used
                vertices[at + 7] = 0;
            }
            corners[i] = p;
        }
        float ax = corners[2][0] - corners[0][0], ay = corners[2][1] - corners[0][1], az = corners[2][2] - corners[0][2];
        float bx = corners[3][0] - corners[1][0], by = corners[3][1] - corners[1][1], bz = corners[3][2] - corners[1][2];
        float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
        Direction facing = nx == 0 && ny == 0 && nz == 0 ? quad.getDirection() : Direction.getNearest(nx, ny, nz);
        return new BakedQuad(vertices, -1, facing, quad.getSprite(), quad.isShade());
    }

    private final Weapon weapon;
    private final BakedModel base;
    private final Function<ResourceLocation, BakedModel> lookup;
    private final Map<String, BakedModel> cache = new HashMap<>();
    private final ItemOverrides overrides = new ItemOverrides() {
        @Nullable
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            return forStack(stack, entity);
        }
    };

    private WeaponModel(Weapon weapon, BakedModel base, Function<ResourceLocation, BakedModel> lookup) {
        this.weapon = weapon;
        this.base = base;
        this.lookup = lookup;
    }

    /** Which drawing of the bow: -1 at rest, otherwise the pulling model for how long it has been held. */
    private int stage(ItemStack stack, @Nullable LivingEntity entity) {
        if (weapon != Weapon.BOW || entity == null || !entity.isUsingItem() || entity.getUseItem() != stack) {
            return -1;
        }
        float drawn = (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
        return drawn >= 0.9F ? 2 : drawn >= 0.65F ? 1 : 0;
    }

    private BakedModel forStack(ItemStack stack, @Nullable LivingEntity entity) {
        boolean preview = stack.hasTag() && stack.getTag().getInt("CustomModelData") == 1;
        int stage = preview ? -1 : stage(stack, entity);
        Map<String, Integer> fitted = com.itmecasey.arcdriller.ModContent.AUGMENTS.getOrDefault(stack, Map.of());
        StringBuilder key = new StringBuilder(preview ? "p" : "h").append(stage);
        for (String chip : weapon.slots) {
            key.append(tier(fitted, chip));
        }
        return cache.computeIfAbsent(key.toString(), k -> {
            if (preview) {
                return joined(lookup.apply(ModContent.id("item/preview/" + weapon.item)), fitted, "preview", null, null);
            }
            Joined dock = docks(weapon) ? joined(lookup.apply(ModContent.id("item/" + weapon.item + "_dock")), fitted, "dock", null, null) : null;
            return joined(stage < 0 ? base : lookup.apply(pulling(stage)), fitted, "", dock, flat(fitted));
        });
    }

    private Joined flat(Map<String, Integer> fitted) {
        List<BakedModel> sheets = new ArrayList<>();
        sheets.add(lookup.apply(ModContent.id("item/icon/" + weapon.item)));
        for (String chip : weapon.slots) {
            int tier = tier(fitted, chip);
            if (tier > 0) {
                sheets.add(lookup.apply(sheet(weapon, chip, tier)));
            }
        }
        return new Joined(sheets, null, null);
    }

    private Joined joined(BakedModel first, Map<String, Integer> fitted, String kind, @Nullable Joined dock, @Nullable Joined flat) {
        List<BakedModel> parts = new ArrayList<>();
        parts.add(first);
        for (String chip : weapon.slots) {
            int tier = tier(fitted, chip);
            if (tier > 0) {
                parts.add(lookup.apply(piece(weapon, chip, tier, kind)));
            }
        }
        return new Joined(parts, dock, flat);
    }

    private static int tier(Map<String, Integer> fitted, String chip) {
        return Math.max(0, Math.min(WeaponNames.maxLevel(chip), fitted.getOrDefault(chip, 0)));
    }

    /** The pieces drawn together, with the first one's look and transforms. */
    private static final class Joined implements BakedModel {
        private final List<BakedModel> parts;
        final Joined dock;
        final Joined flat;
        private List<BakedQuad> quads;

        Joined(List<BakedModel> parts, @Nullable Joined dock, @Nullable Joined flat) {
            this.parts = parts;
            this.dock = dock;
            this.flat = flat;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
            if (side != null) {
                return List.of();
            }
            if (quads == null) {
                List<BakedQuad> all = new ArrayList<>();
                for (BakedModel part : parts) {
                    for (BakedQuad quad : part.getQuads(state, null, random)) {
                        all.add(turned(quad));
                    }
                }
                quads = all;
            }
            return quads;
        }

        /**
         * Forge asks the model for its transform and draws what comes back. Declared without @Override: the method exists on
         * baked models only on Forge.
         */
        // core-bypass: Forge's per-context baked model hook; Core has no model hook
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
            BakedModel drawn = forContext(this, context);
            drawn.getTransforms().getTransform(context).apply(leftHand, pose);
            return drawn;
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

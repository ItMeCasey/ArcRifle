package com.itmecasey.arcweapons.item;

import com.itmecasey.arcweapons.Blade;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

/** The plasma sword: melee that chains lightning while it has energy, and throws a crescent wave from a fully charged swing. */
public class ArcSwordItem extends ArcWeaponItem {
    /** A swing counts as fully charged from here up; the attack meter's float math does not always land exactly on 1. */
    private static final float CHARGED = 0.999F;

    public ArcSwordItem(Properties properties) {
        super(properties, Weapon.SWORD);
    }

    public static ItemAttributeModifiers attributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, WeaponRules.SWORD_BASE_DAMAGE,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, WeaponRules.SWORD_ATTACK_SPEED,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public float dockScale() {
        // docked, the item definition shows a copy of the model that lies along the cradle
        return 0.26F;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionResult settings = settings(level, player);
        return settings != null ? settings : InteractionResult.PASS;
    }

    /** The powered part of a hit, scaled by the attack meter like the rest of it. */
    @Override
    public float getAttackDamageBonus(Entity victim, float damage, DamageSource source) {
        if (!(source.getEntity() instanceof Player player)) {
            return 0.0F;
        }
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() != this || !Blade.powered(stack, chips(stack), player.getAbilities().instabuild)) {
            return 0.0F;
        }
        float charge = player.getAttackStrengthScale(0.5F);
        return WeaponRules.SWORD_POWER_DAMAGE * charge * charge;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        if (attacker instanceof ServerPlayer player) {
            Blade.hit(player, stack, mob);
        }
    }

    /** An attack on a mob: the attack meter is read here, before the hit empties it. */
    // core-bypass: NeoForge's item hook for attacking an entity; Core has no counterpart
    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (player instanceof ServerPlayer server) {
            Blade.swing(server, stack, server.getAttackStrengthScale(0.5F) >= CHARGED);
        }
        return false;
    }

    /** Any other swing: at the air or at a block. The swing that follows a hit comes here with the meter already empty. */
    // core-bypass: NeoForge's item hook for a swing; Core has no counterpart
    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (entity instanceof ServerPlayer server && hand == InteractionHand.MAIN_HAND) {
            Blade.swing(server, stack, server.getAttackStrengthScale(0.5F) >= CHARGED);
        }
        return false;
    }
}

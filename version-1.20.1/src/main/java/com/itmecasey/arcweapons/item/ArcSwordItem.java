package com.itmecasey.arcweapons.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.itmecasey.arcweapons.Blade;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponRules;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The plasma sword: melee that chains lightning while it has energy, and throws a crescent wave from a fully charged swing. */
public class ArcSwordItem extends ArcWeaponItem {
    /** A swing counts as fully charged from here up; the attack meter's float math does not always land exactly on 1. */
    private static final float CHARGED = 0.999F;
    /** The modifier that carries the powered part of a hit, on the attacker for the length of the attack. */
    private static final UUID POWER = UUID.fromString("7c0e6a52-3d0f-4f43-9a55-52c3a7a1e6b1");
    /** Players who have the modifier on them, so that an attack that never lands does not leave it there. */
    private static final Set<ServerPlayer> POWERED = new HashSet<>();

    public ArcSwordItem(Properties properties) {
        super(properties, Weapon.SWORD);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot != EquipmentSlot.MAINHAND) {
            return super.getDefaultAttributeModifiers(slot);
        }
        return ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", WeaponRules.SWORD_BASE_DAMAGE,
                        AttributeModifier.Operation.ADDITION))
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", WeaponRules.SWORD_ATTACK_SPEED,
                        AttributeModifier.Operation.ADDITION))
                .build();
    }

    @Override
    public float dockScale() {
        // docked, the weapon's model shows a copy that lies along the cradle
        return 0.26F;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> settings = settings(level, player, hand);
        return settings != null ? settings : InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    /**
     * What to add to the attack damage attribute so that the hit gains {@code SWORD_POWER_DAMAGE * charge^2}: the game scales the
     * attribute by {@code 0.2 + 0.8 * charge^2} before it uses it.
     */
    public static double powerModifier(float charge) {
        double squared = charge * charge;
        return WeaponRules.SWORD_POWER_DAMAGE * squared / (0.2 + 0.8 * squared);
    }

    private static void removePower(Player player) {
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.removeModifier(POWER);
        }
    }

    /** True while the powered part of a hit is on the player. */
    public static boolean hasPower(Player player) {
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        return damage != null && damage.getModifier(POWER) != null;
    }

    /** Takes the powered part off anyone whose attack did not land; run every server tick. */
    public static void endPower() {
        POWERED.forEach(ArcSwordItem::removePower);
        POWERED.clear();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        if (attacker instanceof ServerPlayer player) {
            removePower(player);
            POWERED.remove(player);
            Blade.hit(player, stack, mob);
        }
        return true;
    }

    /*
     * The two moments the sword needs, which Core has no events for. Forge calls these as item hooks and Fabric calls them from
     * mixins. They are declared without @Override, because they exist on Item only on Forge; the self test attacks and swings
     * through the game's own methods, so a hook that stops binding fails it.
     */

    /**
     * An attack on a mob (Forge; Fabric's Player mixin), before anything of it has happened. This version has no item hook for the
     * damage bonus and empties the attack meter before it deals the damage, so the powered part goes on here, scaled by the meter
     * as it stands now, and comes off when the hit has landed.
     */
    // core-bypass: Forge's item hook for attacking an entity; Core has no counterpart
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (player instanceof ServerPlayer server) {
            float charge = server.getAttackStrengthScale(0.5F);
            removePower(server);
            // the wave is paid for first; the hit is powered if there is still energy for it
            Blade.swing(server, stack, charge >= CHARGED);
            AttributeInstance damage = server.getAttribute(Attributes.ATTACK_DAMAGE);
            if (damage != null && entity.isAttackable() && Blade.powered(stack, chips(stack), server.getAbilities().instabuild)) {
                damage.addTransientModifier(new AttributeModifier(POWER, "Arc Sword power", powerModifier(charge),
                        AttributeModifier.Operation.ADDITION));
                POWERED.add(server);
            }
        }
        return false;
    }

    /**
     * Any other swing (Forge; Fabric's LivingEntity mixin): at the air or at a block. The swing that follows a hit comes here with
     * the meter already empty.
     */
    // core-bypass: Forge's item hook for a swing; Core has no counterpart
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (entity instanceof ServerPlayer server && stack == server.getMainHandItem()) {
            Blade.swing(server, stack, server.getAttackStrengthScale(0.5F) >= CHARGED);
        }
        return false;
    }
}

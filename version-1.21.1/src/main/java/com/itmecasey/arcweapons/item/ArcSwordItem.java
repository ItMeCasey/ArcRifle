package com.itmecasey.arcweapons.item;

import com.itmecasey.arcweapons.Blade;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponRules;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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
    /**
     * The attack meter as it stood when a player's attack began. Vanilla and Forge empty the meter before they ask for the damage
     * bonus (NeoForge empties it after), so the bonus is scaled by this.
     */
    private static final Map<Player, Float> CHARGES = Collections.synchronizedMap(new WeakHashMap<>());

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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> settings = settings(level, player, hand);
        return settings != null ? settings : InteractionResultHolder.pass(player.getItemInHand(hand));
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
        Float began = CHARGES.remove(player);
        float charge = began != null ? began : player.getAttackStrengthScale(0.5F);
        return WeaponRules.SWORD_POWER_DAMAGE * charge * charge;
    }

    /** This version only tells an item about the hit it landed if the item says here that it is a weapon. */
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        if (attacker instanceof ServerPlayer player) {
            Blade.hit(player, stack, mob);
        }
    }

    /*
     * The two moments the sword needs, which Core has no events for. NeoForge and Forge call these as item hooks and Fabric calls
     * them from mixins. They are declared without @Override, because which of them exist on Item depends on the loader; the self
     * test attacks and swings through the game's own methods, so a hook that stops binding fails it.
     */

    /** An attack on a mob (NeoForge, Forge; Fabric's Player mixin): the attack meter is read here, before the hit empties it. */
    // core-bypass: the loader's item hook for attacking an entity; Core has no counterpart
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        CHARGES.put(player, player.getAttackStrengthScale(0.5F));
        if (player instanceof ServerPlayer server) {
            Blade.swing(server, stack, server.getAttackStrengthScale(0.5F) >= CHARGED);
        }
        return false;
    }

    /** Forge's form of the hook below; it passes the stack in the swinging hand and not the hand. */
    // core-bypass: Forge's item hook for a swing; Core has no counterpart
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        return onEntitySwing(stack, entity, stack == entity.getMainHandItem() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
    }

    /**
     * Any other swing (NeoForge; Fabric's LivingEntity mixin): at the air or at a block. The swing that follows a hit comes here
     * with the meter already empty.
     */
    // core-bypass: NeoForge's item hook for a swing; Core has no counterpart
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (entity instanceof ServerPlayer server && hand == InteractionHand.MAIN_HAND) {
            Blade.swing(server, stack, server.getAttackStrengthScale(0.5F) >= CHARGED);
        }
        return false;
    }
}

package com.itmecasey.arcrifle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class RifleUpgradesTest {
    @Test
    void bareRifle() {
        RifleUpgrades bare = RifleUpgrades.NONE;
        assertEquals(1_000_000, bare.capacity());
        assertEquals(16, bare.range());
        assertEquals(5_000, bare.shotCost());
        assertEquals(0, bare.chainHops());
        assertEquals(0, bare.pierceTargets());
        assertFalse(bare.friendFilter());
        assertFalse(bare.collector());
    }

    @Test
    void levelsAreClamped() {
        RifleUpgrades big = new RifleUpgrades(Map.of("capacity", 99, "chain_arc", 99, "looting", 99));
        assertEquals(50_000_000, big.capacity());
        assertEquals(6, big.chainHops());
        assertEquals(3, big.looting());
    }

    @Test
    void chainLosesDamageEachJump() {
        RifleUpgrades chain = new RifleUpgrades(Map.of("chain_arc", 3));
        float first = chain.damage();
        float second = chain.chainDamage(first, 1);
        float third = chain.chainDamage(second, 2);
        assertEquals(6.0F * 0.7F, second, 0.001F);
        assertTrue(third < second && second < first);
    }

    @Test
    void betterChainKeepsMoreDamage() {
        float low = new RifleUpgrades(Map.of("chain_arc", 1)).chainDamage(6.0F, 1);
        float high = new RifleUpgrades(Map.of("chain_arc", 5)).chainDamage(6.0F, 1);
        assertTrue(high > low);
    }

    @Test
    void pierceFallsOff() {
        RifleUpgrades pierce = new RifleUpgrades(Map.of("pierce", 2));
        assertEquals(6.0F, pierce.pierceDamage(0), 0.001F);
        assertEquals(6.0F * 0.85F, pierce.pierceDamage(1), 0.001F);
        assertEquals(2, pierce.pierceTargets());
    }

    @Test
    void efficiencySavesEnergy() {
        assertEquals(2_500, new RifleUpgrades(Map.of("efficiency", 5)).shotCost());
    }

    @Test
    void effectsCostEnergy() {
        assertTrue(new RifleUpgrades(Map.of("chain_arc", 5, "pierce", 5)).shotCost() > RifleRules.SHOT_COST);
    }

    @Test
    void lifeDrawTakesAShareAndCostsEnergy() {
        assertEquals(0.0, RifleUpgrades.NONE.lifeDrawShare(), 1e-9);
        assertEquals(0.3, new RifleUpgrades(Map.of("life_draw", 3)).lifeDrawShare(), 1e-9);
        assertTrue(new RifleUpgrades(Map.of("life_draw", 3)).shotCost() > RifleRules.SHOT_COST);
    }

    @Test
    void chipSlotsFitTheTable() {
        assertEquals(11, RifleNames.SLOTS.size());
        assertTrue(RifleNames.SLOTS.size() <= 12);
        assertEquals(RifleNames.SLOTS.size(), RifleNames.SLOTS.stream().distinct().count());
        assertTrue(RifleNames.ITEMS.contains("chain_arc_upgrade"));
    }
}

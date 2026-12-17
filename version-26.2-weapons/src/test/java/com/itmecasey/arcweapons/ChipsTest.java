package com.itmecasey.arcweapons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ChipsTest {
    private static Chips of(Weapon weapon, Map<String, Integer> fitted) {
        return new Chips(weapon, fitted);
    }

    private static Chips rifle(Map<String, Integer> fitted) {
        return of(Weapon.RIFLE, fitted);
    }

    @Test
    void bareRifle() {
        Chips bare = Chips.bare(Weapon.RIFLE);
        assertEquals(1_000_000, bare.capacity());
        assertEquals(16, bare.range());
        assertEquals(5_000, bare.energyCost());
        assertEquals(0, bare.chainHops());
        assertEquals(0, bare.pierceTargets());
        assertFalse(bare.friendFilter());
        assertFalse(bare.collector());
    }

    @Test
    void levelsAreClamped() {
        Chips big = rifle(Map.of("capacity", 99, "chain_arc", 99, "looting", 99));
        assertEquals(50_000_000, big.capacity());
        assertEquals(6, big.chainHops());
        assertEquals(3, big.looting());
    }

    @Test
    void chainLosesDamageEachJump() {
        Chips chain = rifle(Map.of("chain_arc", 3));
        float first = chain.damage();
        float second = chain.chainDamage(first);
        float third = chain.chainDamage(second);
        assertEquals(6.0F * 0.7F, second, 0.001F);
        assertTrue(third < second && second < first);
        assertTrue(rifle(Map.of("chain_arc", 5)).chainDamage(6.0F) > rifle(Map.of("chain_arc", 1)).chainDamage(6.0F));
    }

    @Test
    void pierceFallsOff() {
        Chips pierce = rifle(Map.of("pierce", 2));
        assertEquals(6.0F, pierce.pierceDamage(0), 0.001F);
        assertEquals(6.0F * 0.85F, pierce.pierceDamage(1), 0.001F);
        assertEquals(2, pierce.pierceTargets());
    }

    @Test
    void efficiencySavesEnergy() {
        assertEquals(2_500, rifle(Map.of("efficiency", 5)).energyCost());
        assertEquals(6_000, of(Weapon.BOW, Map.of("efficiency", 5)).energyCost());
        assertEquals(1_500, of(Weapon.SWORD, Map.of("efficiency", 5)).energyCost());
        assertEquals(4_000, of(Weapon.SWORD, Map.of("efficiency", 5)).waveCost());
    }

    @Test
    void effectsCostEnergy() {
        assertTrue(rifle(Map.of("chain_arc", 5, "pierce", 5)).energyCost() > WeaponRules.RIFLE_SHOT_COST);
        assertTrue(of(Weapon.BOW, Map.of("multishot", 3)).energyCost() > WeaponRules.BOW_COST);
        assertTrue(of(Weapon.SWORD, Map.of("parry", 3)).energyCost() > WeaponRules.SWORD_HIT_COST);
    }

    @Test
    void lifeDrawTakesAShareOnEveryWeapon() {
        for (Weapon weapon : Weapon.values()) {
            assertEquals(0.0, Chips.bare(weapon).lifeDrawShare(), 1e-9);
            assertEquals(0.3, of(weapon, Map.of("life_draw", 3)).lifeDrawShare(), 1e-9);
        }
    }

    @Test
    void settingsTurnTheChipsDownButNeverUp() {
        Map<String, Integer> chips = Map.of("range", 5, "chain_arc", 5, "pierce", 5, "targeting", 1);
        Chips down = new Chips(Weapon.RIFLE, chips, Map.of("range", 20, "jumps", 2, "pierce", 0, "targeting", 0, "volume", 50));
        assertEquals(20, down.range());
        assertEquals(2, down.chainHops());
        assertEquals(0, down.pierceTargets());
        assertFalse(down.friendFilter());
        assertEquals(0.5F, down.volume(), 0.001F);
        Chips up = new Chips(Weapon.RIFLE, Map.of(), Map.of("range", 999, "jumps", 9, "pierce", 9, "targeting", 2));
        assertEquals(16, up.range());
        assertEquals(0, up.chainHops());
        assertEquals(0, up.pierceTargets());
        assertFalse(up.hostileLock());
    }

    @Test
    void targetingHasThreeModes() {
        Map<String, Integer> chip = Map.of("targeting", 1);
        assertTrue(rifle(chip).friendFilter());
        assertFalse(rifle(chip).hostileLock());
        assertTrue(new Chips(Weapon.RIFLE, chip, Map.of("targeting", 2)).hostileLock());
        assertFalse(new Chips(Weapon.RIFLE, chip, Map.of("targeting", 2)).friendFilter());
        assertFalse(new Chips(Weapon.RIFLE, chip, Map.of("targeting", 0)).friendFilter());
    }

    @Test
    void everyWeaponsSlotsFitTheTable() {
        for (Weapon weapon : Weapon.values()) {
            assertTrue(weapon.slots.size() <= 12);
            assertEquals(weapon.slots.size(), weapon.slots.stream().distinct().count());
            assertTrue(weapon.slots.contains("life_draw"));
            for (String slot : weapon.slots) {
                assertTrue(WeaponNames.SHARED.contains(slot) || WeaponNames.OWN.containsKey(slot), slot);
            }
        }
        assertFalse(Weapon.SWORD.slots.contains("range"));
    }

    @Test
    void signatureChipsBelongToTheirWeapon() {
        Map<String, Integer> all = Map.of("ricochet", 3, "overdrive", 5, "multishot", 3, "parry", 3);
        assertEquals(3, of(Weapon.PISTOL, all).ricochets());
        assertEquals(0, of(Weapon.SMG, all).ricochets());
        assertEquals(5, of(Weapon.SMG, all).overdrive());
        assertEquals(0, of(Weapon.PISTOL, all).overdrive());
        assertEquals(5, of(Weapon.BOW, all).arrows());
        assertEquals(1, of(Weapon.RIFLE, all).arrows());
        assertEquals(12, of(Weapon.SWORD, all).parryTicks());
        assertEquals(0, of(Weapon.BOW, all).parryTicks());
    }

    @Test
    void multishotIsThreeToFive() {
        assertEquals(1, Chips.bare(Weapon.BOW).arrows());
        assertEquals(3, of(Weapon.BOW, Map.of("multishot", 1)).arrows());
        assertEquals(4, of(Weapon.BOW, Map.of("multishot", 2)).arrows());
        assertEquals(5, of(Weapon.BOW, Map.of("multishot", 3)).arrows());
        assertEquals(1, new Chips(Weapon.BOW, Map.of("multishot", 3), Map.of("arrows", 0)).arrows());
    }

    @Test
    void magazines() {
        assertEquals(12, Chips.bare(Weapon.PISTOL).magazine());
        assertEquals(40, Chips.bare(Weapon.SMG).magazine());
        assertEquals(120, of(Weapon.SMG, Map.of("capacity", 5)).magazine());
        assertEquals(30, Chips.bare(Weapon.PISTOL).reloadTicks());
        assertEquals(15, of(Weapon.PISTOL, Map.of("efficiency", 5)).reloadTicks());
        assertEquals(22, of(Weapon.SMG, Map.of("efficiency", 5)).reloadTicks());
        assertEquals(0, Chips.bare(Weapon.RIFLE).magazine());
    }

    @Test
    void cellWeaponsTakeNoFe() {
        assertEquals(0, Chips.bare(Weapon.PISTOL).energyCost());
        assertEquals(0, Chips.bare(Weapon.SMG).energyCost());
        // Arc Driller divides by a tool's capacity
        assertTrue(Chips.bare(Weapon.PISTOL).capacity() > 0);
    }

    @Test
    void theSwordChainsWithoutAChip() {
        assertEquals(2, Chips.bare(Weapon.SWORD).chainHops());
        assertEquals(8, of(Weapon.SWORD, Map.of("chain_arc", 5)).chainHops());
        assertEquals(4.0, of(Weapon.SWORD, Map.of("chain_arc", 1)).chainRange(), 1e-9);
        assertEquals(5.0, of(Weapon.SWORD, Map.of("chain_arc", 5)).chainRange(), 1e-9);
        assertEquals(6.0F, Chips.bare(Weapon.SWORD).chainDamage(10.0F), 0.001F);
    }

    @Test
    void theSwordHitsHardest() {
        for (Weapon weapon : Weapon.values()) {
            assertTrue(weapon == Weapon.SWORD || Chips.bare(weapon).damage() < Chips.bare(Weapon.SWORD).damage());
        }
    }

    @Test
    void smgFiresEveryThirdTickWithoutOverdrive() {
        for (int t = 0; t < 120; t++) {
            assertEquals(t % 3 == 0, WeaponRules.smgFires(t, 0), "tick " + t);
        }
    }

    @Test
    void overdriveClimbsWhileHeld() {
        int early = 0;
        int late = 0;
        for (int t = 0; t < 30; t++) {
            early += WeaponRules.smgFires(t, 5) ? 1 : 0;
            late += WeaponRules.smgFires(t + 120, 5) ? 1 : 0;
        }
        assertTrue(early >= 10 && early < late, early + " then " + late);
        // at the top the rate is 2.25 times the base: 22 or 23 shots in 30 ticks
        assertTrue(late >= 22 && late <= 23, "late " + late);
    }

    @Test
    void drawFollowsTheVanillaCurve() {
        assertEquals(0.0, WeaponRules.draw(0), 1e-9);
        assertEquals(1.0, WeaponRules.draw(20), 1e-9);
        assertEquals(1.0, WeaponRules.draw(400), 1e-9);
        assertTrue(WeaponRules.draw(10) > 0.3 && WeaponRules.draw(10) < 0.6);
    }

    @Test
    void bowZeroes() {
        for (double[] target : new double[][] {{0, 0, 6}, {3, -1, 25}, {0, 5, 18}}) {
            double[] v = WeaponRules.zero(target[0], target[1], target[2], WeaponRules.BOW_SPEED);
            double x = 0, y = 0, z = 0, vx = v[0], vy = v[1], vz = v[2], closest = 1e9;
            for (int tick = 0; tick < WeaponRules.ARROW_LIFE; tick++) {
                for (int part = 0; part <= 200; part++) {
                    double f = part / 200.0;
                    closest = Math.min(closest, Math.hypot(Math.hypot(x + vx * f - target[0], y + vy * f - target[1]), z + vz * f - target[2]));
                }
                x += vx; y += vy; z += vz;
                vx *= WeaponRules.ARROW_DRAG; vy = vy * WeaponRules.ARROW_DRAG - WeaponRules.ARROW_GRAVITY; vz *= WeaponRules.ARROW_DRAG;
            }
            assertEquals(0.0, closest, 0.05);
        }
    }

    @Test
    void colors() {
        assertEquals(0xFFA21F, Chips.bare(Weapon.RIFLE).color());
        assertEquals(0x4FC9F2, new Chips(Weapon.RIFLE, Map.of(), Map.of("color", 0x4FC9F2)).color());
        assertEquals(0x9B5CFF, new Chips(Weapon.BOW, Map.of(), Map.of("color", 0x1000000)).color());
    }
}

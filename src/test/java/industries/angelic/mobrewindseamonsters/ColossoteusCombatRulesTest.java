package industries.angelic.mobrewindseamonsters;

import static org.junit.Assert.*;

import org.junit.Test;

import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusCombatRules;

public class ColossoteusCombatRulesTest {

    @Test
    public void verticalTargetsNeverStandTheFishOnItsTail() {
        assertEquals(-25, ColossoteusCombatRules.bodyPitch(100, 0, false), 0);
        assertEquals(25, ColossoteusCombatRules.bodyPitch(-100, 0, false), 0);
        assertEquals(-8, ColossoteusCombatRules.bodyPitch(100, 0, true), 0);
        assertEquals(8, ColossoteusCombatRules.bodyPitch(-100, 0, true), 0);
        assertEquals(0, ColossoteusCombatRules.bodyPitch(0, 10, true), 0);
    }

    @Test
    public void aRetreatGoesOutOfBowRangeAndFurtherEachTimeItIsShot() {
        // Shot from 20 blocks: out to 48; from 40: 24 beyond them.
        assertEquals(48, ColossoteusCombatRules.retreatRange(20, 0), 0);
        assertEquals(64, ColossoteusCombatRules.retreatRange(40, 0), 0);
        // Shot again on its way: 32 further, or 24 beyond them, never past 128.
        assertEquals(80, ColossoteusCombatRules.retreatRange(30, 48), 0);
        assertEquals(124, ColossoteusCombatRules.retreatRange(100, 80), 0);
        assertEquals(128, ColossoteusCombatRules.retreatRange(30, 112), 0);
    }

    @Test
    public void sonarRequiresForwardYawIncludingTheWrapSeam() {
        assertTrue(ColossoteusCombatRules.sonarAligned(20, 0, 0, -90, 0));
        assertTrue(ColossoteusCombatRules.sonarAligned(20, 0, 0, 270, 0));
        assertFalse(ColossoteusCombatRules.sonarAligned(20, 0, 0, 90, 0));
        assertFalse(ColossoteusCombatRules.sonarAligned(20, 0, 0, 0, 0));
        assertFalse(ColossoteusCombatRules.sonarAligned(20, 0, 0, -77, 0));
        assertTrue(ColossoteusCombatRules.sonarAligned(0, 0, -20, -179, 0));
    }

    @Test
    public void sonarAlsoRequiresPitchedAimAndCannotShootStraightUp() {
        assertFalse(ColossoteusCombatRules.sonarAligned(20, 10, 0, -90, 0));
        assertTrue(ColossoteusCombatRules.sonarAligned(20, 10, 0, -90, -25));
        assertFalse(ColossoteusCombatRules.sonarAligned(1, 30, 0, -90, -25));
        assertFalse(ColossoteusCombatRules.sonarAligned(20, -10, 0, -90, -25));
    }

    @Test
    public void sonarCanStartAimingAtSurfaceTargetsButNotImpossibleVerticalAngles() {
        assertTrue(ColossoteusCombatRules.sonarPitchReachable(10, 20));
        assertTrue(ColossoteusCombatRules.sonarPitchReachable(-10, 20));
        assertFalse(ColossoteusCombatRules.sonarPitchReachable(30, 1));
        assertFalse(ColossoteusCombatRules.sonarPitchReachable(-30, 1));
        assertFalse(ColossoteusCombatRules.sonarPitchReachable(20, 20));
        assertEquals(80, ColossoteusCombatRules.SONAR_COOLDOWN);
    }

    @Test
    public void soundsComeFromTheListenersSideOfTheWater() {
        // All under water: from its head, for both
        assertEquals(27.5, ColossoteusCombatRules.soundY(19, 28, 34, false), 1e-9);
        assertEquals(27.5, ColossoteusCombatRules.soundY(19, 28, 34, true), 1e-9);
        // Breaching, its root 3.5 under: from its head in the air, and from the top block of water
        assertEquals(39, ColossoteusCombatRules.soundY(30.5, 39.5, 34, false), 1e-9);
        assertEquals(33.5, ColossoteusCombatRules.soundY(30.5, 39.5, 34, true), 1e-9);
        // Only its back out: still above the surface for a listener in the air
        assertEquals(34.5, ColossoteusCombatRules.soundY(25.2, 34.2, 34, false), 1e-9);
        assertEquals(33.5, ColossoteusCombatRules.soundY(25.2, 34.2, 34, true), 1e-9);
        // No open water over it
        assertEquals(27.5, ColossoteusCombatRules.soundY(19, 28, Double.POSITIVE_INFINITY, false), 1e-9);
    }
}

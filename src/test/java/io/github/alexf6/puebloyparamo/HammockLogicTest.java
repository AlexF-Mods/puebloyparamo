package io.github.alexf6.puebloyparamo;

import io.github.alexf6.puebloyparamo.logic.HammockLogic;
import io.github.alexf6.puebloyparamo.logic.HammockLogic.RestCheckResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HammockLogicTest {

    @Test
    void hammockAllowsNightOrStormOnlyInOverworldWithoutMonsters() {
        assertEquals(RestCheckResult.ALLOW, HammockLogic.evaluateRest(true, 13000L, false, false));
        assertEquals(RestCheckResult.ALLOW, HammockLogic.evaluateRest(true, 5000L, true, false));
        assertEquals(RestCheckResult.NOT_NIGHT_OR_STORM, HammockLogic.evaluateRest(true, 5000L, false, false));
        assertEquals(RestCheckResult.MONSTERS_NEARBY, HammockLogic.evaluateRest(true, 15000L, false, true));
        assertEquals(RestCheckResult.WRONG_DIMENSION, HammockLogic.evaluateRest(false, 15000L, false, false));
    }

    @Test
    void nextDawnAdvancesToMorningOfNextDayTick() {
        assertEquals(24000L, HammockLogic.computeNextDawnTick(15000L));
        assertEquals(72000L, HammockLogic.computeNextDawnTick(62000L));
    }

    @Test
    void multiplayerSleepRequiresConfiguredPercentageOfEligiblePlayers() {
        assertEquals(1, HammockLogic.requiredSleepersCount(1, 100));
        assertEquals(3, HammockLogic.requiredSleepersCount(3, 100));
        assertEquals(2, HammockLogic.requiredSleepersCount(3, 50));
        assertFalse(HammockLogic.hasEnoughSleepers(1, 3, 100));
        assertTrue(HammockLogic.hasEnoughSleepers(3, 3, 100));
        assertTrue(HammockLogic.hasEnoughSleepers(2, 3, 50));
    }
}

package com.trazza.trazzawebservice.matchmaking;

import com.trazza.trazzawebservice.matchmaking.application.internal.MatchingRules;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchingRulesTest {

    private static final Instant PICKUP_FROM = Instant.parse("2026-12-10T08:00:00Z");
    private static final Instant PICKUP_UNTIL = Instant.parse("2026-12-10T18:00:00Z");

    @Test
    void acceptsADepartureInsideThePickupWindow() {
        assertTrue(MatchingRules.fitsSchedule(Instant.parse("2026-12-10T12:00:00Z"), PICKUP_FROM, PICKUP_UNTIL));
    }

    @Test
    void acceptsADepartureUpToOneDayBeforeTheWindow() {
        assertTrue(MatchingRules.fitsSchedule(PICKUP_FROM.minus(MatchingRules.EARLY_DEPARTURE), PICKUP_FROM,
                PICKUP_UNTIL));
    }

    @Test
    void rejectsADepartureTooEarlyOrAfterTheWindow() {
        assertFalse(MatchingRules.fitsSchedule(PICKUP_FROM.minus(MatchingRules.EARLY_DEPARTURE).minus(Duration.ofMinutes(1)),
                PICKUP_FROM, PICKUP_UNTIL));
        assertFalse(MatchingRules.fitsSchedule(PICKUP_UNTIL.plusSeconds(1), PICKUP_FROM, PICKUP_UNTIL));
    }
}

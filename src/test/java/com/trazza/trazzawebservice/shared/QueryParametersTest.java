package com.trazza.trazzawebservice.shared;

import com.trazza.trazzawebservice.shared.interfaces.rest.QueryParameters;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryParametersTest {

    @Test
    void readsDateTimesWithOffset() {
        assertEquals(Instant.parse("2026-12-02T14:00:00Z"),
                QueryParameters.toInstant("2026-12-02T09:00:00-05:00").value());
    }

    @Test
    void readsDateTimesWithoutOffsetAsUtc() {
        assertEquals(Instant.parse("2026-12-02T09:00:00Z"), QueryParameters.toInstant("2026-12-02T09:00:00").value());
    }

    @Test
    void rejectsInvalidDateTimes() {
        var result = QueryParameters.toInstant("tomorrow");
        assertTrue(result.isFailure());
        assertEquals("date-time-invalid", result.error().code());
    }
}

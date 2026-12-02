package com.trazza.trazzawebservice.shared.interfaces.rest;

import com.trazza.trazzawebservice.shared.domain.model.CommandError;
import com.trazza.trazzawebservice.shared.domain.model.Result;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

/** Parses query string values with the same rules as the JSON bodies. */
public final class QueryParameters {

    private QueryParameters() {
    }

    /** ISO 8601 date-time with offset ({@code 2026-12-02T09:00:00-05:00}) or without it, read as UTC. */
    public static Result<Instant> toInstant(String text) {
        if (text == null || text.isBlank()) return Result.failure(CommandError.validation("date-time-invalid"));
        try {
            return Result.success(OffsetDateTime.parse(text).toInstant());
        } catch (DateTimeParseException ignored) {
            try {
                return Result.success(LocalDateTime.parse(text).toInstant(ZoneOffset.UTC));
            } catch (DateTimeParseException exception) {
                return Result.failure(CommandError.validation("date-time-invalid"));
            }
        }
    }
}

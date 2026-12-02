package com.trazza.trazzawebservice.matchmaking.domain.model.queries;

import com.trazza.trazzawebservice.shared.domain.model.valueobjects.GeoLocation;

import java.time.Instant;

/** Published routes that start near the pick-up, end near the delivery and leave inside the pick-up window. */
public record SearchReturnRoutesQuery(GeoLocation pickup, GeoLocation delivery, Instant pickupFrom,
                                      Instant pickupUntil, double maxDistanceKm) {
}

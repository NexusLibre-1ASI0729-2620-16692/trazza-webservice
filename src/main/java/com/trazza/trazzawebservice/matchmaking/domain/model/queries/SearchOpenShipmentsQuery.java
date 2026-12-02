package com.trazza.trazzawebservice.matchmaking.domain.model.queries;

import com.trazza.trazzawebservice.shared.domain.model.valueobjects.GeoLocation;

import java.time.Instant;

/** Open shipments whose pick-up is near the origin, whose delivery is near the destination and whose window fits the departure. */
public record SearchOpenShipmentsQuery(GeoLocation origin, GeoLocation destination, Instant departureAt,
                                       double maxDistanceKm) {
}

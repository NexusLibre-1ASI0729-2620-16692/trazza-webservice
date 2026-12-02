package com.trazza.trazzawebservice.shared.interfaces.rest.resources;

import java.time.Instant;

public record HealthResource(String status, String database, Instant checkedAt) {
}

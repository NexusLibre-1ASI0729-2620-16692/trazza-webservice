package com.trazza.trazzawebservice.shared.interfaces.rest;

import com.trazza.trazzawebservice.shared.interfaces.rest.resources.HealthResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.Instant;

/** Public health check used by the load balancer and the deployment scripts. */
@RestController
@RequestMapping(value = "/api/v1/health", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Health", description = "Service and database status")
public class HealthController {

    private static final int DATABASE_TIMEOUT_SECONDS = 2;

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    @Operation(summary = "Check the service and its database")
    public ResponseEntity<HealthResource> getHealth() {
        var databaseReachable = isDatabaseReachable();
        var body = new HealthResource(databaseReachable ? "healthy" : "unhealthy",
                databaseReachable ? "connected" : "unreachable", Instant.now());
        return ResponseEntity.status(databaseReachable ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    private boolean isDatabaseReachable() {
        try (var connection = dataSource.getConnection()) {
            return connection.isValid(DATABASE_TIMEOUT_SECONDS);
        } catch (SQLException exception) {
            return false;
        }
    }
}

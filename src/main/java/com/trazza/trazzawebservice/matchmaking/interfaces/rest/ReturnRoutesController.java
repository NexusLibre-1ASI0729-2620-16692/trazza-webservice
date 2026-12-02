package com.trazza.trazzawebservice.matchmaking.interfaces.rest;

import com.trazza.trazzawebservice.iam.domain.model.valueobjects.Roles;
import com.trazza.trazzawebservice.iam.infrastructure.authorization.AuthenticatedUser;
import com.trazza.trazzawebservice.iam.infrastructure.authorization.Authorize;
import com.trazza.trazzawebservice.matchmaking.application.internal.MatchingRules;
import com.trazza.trazzawebservice.matchmaking.domain.model.aggregates.ReturnRoute;
import com.trazza.trazzawebservice.matchmaking.domain.model.commands.CancelReturnRouteCommand;
import com.trazza.trazzawebservice.matchmaking.domain.model.commands.CreateReturnRouteCommand;
import com.trazza.trazzawebservice.matchmaking.domain.model.queries.SearchReturnRoutesQuery;
import com.trazza.trazzawebservice.matchmaking.domain.services.MatchmakingQueryService;
import com.trazza.trazzawebservice.matchmaking.domain.services.ReturnRouteCommandService;
import com.trazza.trazzawebservice.matchmaking.interfaces.rest.resources.CreateReturnRouteResource;
import com.trazza.trazzawebservice.matchmaking.interfaces.rest.transform.MatchmakingResourceAssembler;
import com.trazza.trazzawebservice.shared.domain.model.CommandError;
import com.trazza.trazzawebservice.shared.domain.model.valueobjects.GeoLocation;
import com.trazza.trazzawebservice.shared.interfaces.rest.QueryParameters;
import com.trazza.trazzawebservice.shared.interfaces.rest.RestResults;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Return routes published by the signed-in carrier (max 2 shipments each) and the shipments that fit them.
 * Merchants can search the published routes.
 */
@RestController
@RequestMapping(value = "/api/v1/return-routes", produces = MediaType.APPLICATION_JSON_VALUE)
@Authorize
@Tag(name = "Return routes", description = "Empty return trips published by carriers")
public class ReturnRoutesController {

    private final ReturnRouteCommandService commandService;
    private final MatchmakingQueryService queryService;
    private final RestResults results;

    public ReturnRoutesController(ReturnRouteCommandService commandService, MatchmakingQueryService queryService,
                                  RestResults results) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.results = results;
    }

    @GetMapping
    @Authorize(Roles.CARRIER)
    @Operation(summary = "List my return routes")
    public ResponseEntity<Object> listMine(AuthenticatedUser user) {
        return ResponseEntity.ok(queryService.listMyRoutes(user.id()).stream()
                .map(MatchmakingResourceAssembler::toResource).toList());
    }

    @GetMapping("/mine")
    @Authorize(Roles.CARRIER)
    @Operation(summary = "List my return routes (same as GET /return-routes)")
    public ResponseEntity<Object> listMineAlias(AuthenticatedUser user) {
        return listMine(user);
    }

    @GetMapping("/search")
    @Authorize(Roles.MERCHANT)
    @Operation(summary = "Search published routes",
            description = "Routes that start near the pick-up, end near the delivery and leave inside the pick-up window.")
    public ResponseEntity<Object> search(@RequestParam Double pickupLatitude, @RequestParam Double pickupLongitude,
                                         @RequestParam Double deliveryLatitude, @RequestParam Double deliveryLongitude,
                                         @RequestParam String pickupFrom, @RequestParam String pickupUntil,
                                         @RequestParam(required = false) Double maxDistanceKm) {
        var pickup = GeoLocation.create(pickupLatitude, pickupLongitude);
        if (pickup.isFailure()) return results.error(pickup.error());
        var delivery = GeoLocation.create(deliveryLatitude, deliveryLongitude);
        if (delivery.isFailure()) return results.error(delivery.error());
        var from = QueryParameters.toInstant(pickupFrom);
        if (from.isFailure()) return results.error(from.error());
        var until = QueryParameters.toInstant(pickupUntil);
        if (until.isFailure()) return results.error(until.error());
        if (!until.value().isAfter(from.value())) return results.error(CommandError.validation("pickup-window-invalid"));
        var distance = maxDistanceKm == null ? MatchingRules.DEFAULT_SEARCH_DISTANCE_KM : maxDistanceKm;
        if (!(distance > 0 && distance <= MatchingRules.MAX_SEARCH_DISTANCE_KM))
            return results.error(CommandError.validation("max-distance-invalid"));

        return ResponseEntity.ok(queryService.searchReturnRoutes(new SearchReturnRoutesQuery(pickup.value(),
                        delivery.value(), from.value(), until.value(), distance)).stream()
                .map(MatchmakingResourceAssembler::toResource).toList());
    }

    @GetMapping("/{routeId}")
    @Authorize(Roles.CARRIER)
    @Operation(summary = "Get one of my return routes")
    public ResponseEntity<Object> get(AuthenticatedUser user, @PathVariable UUID routeId) {
        return results.ok(queryService.getRoute(user.id(), routeId), MatchmakingResourceAssembler::toResource);
    }

    @PostMapping
    @Authorize(Roles.CARRIER)
    @Operation(summary = "Publish a return route")
    public ResponseEntity<Object> create(AuthenticatedUser user, @RequestBody CreateReturnRouteResource resource) {
        return results.created(commandService.handle(new CreateReturnRouteCommand(user.id(), resource.vehicleId(),
                        resource.driverId(), MatchmakingResourceAssembler.toPlace(resource.origin()),
                        MatchmakingResourceAssembler.toPlace(resource.destination()), resource.departureAt(),
                        resource.maxShipments() == null ? ReturnRoute.MAX_SHIPMENTS_LIMIT : resource.maxShipments())),
                MatchmakingResourceAssembler::toResource);
    }

    @PostMapping("/{routeId}/cancel")
    @Authorize(Roles.CARRIER)
    @Operation(summary = "Cancel a return route without accepted shipments")
    public ResponseEntity<Object> cancel(AuthenticatedUser user, @PathVariable UUID routeId) {
        return results.ok(commandService.handle(new CancelReturnRouteCommand(user.id(), routeId)),
                MatchmakingResourceAssembler::toResource);
    }

    @GetMapping("/{routeId}/suggested-shipments")
    @Authorize(Roles.CARRIER)
    @Operation(summary = "Open shipments that fit the route")
    public ResponseEntity<Object> suggestShipments(AuthenticatedUser user, @PathVariable UUID routeId) {
        return results.ok(queryService.suggestShipments(user.id(), routeId),
                shipments -> shipments.stream().map(MatchmakingResourceAssembler::toResource).toList());
    }

    @GetMapping("/{routeId}/proposals")
    @Authorize(Roles.CARRIER)
    @Operation(summary = "Offers made on one of my routes")
    public ResponseEntity<Object> listProposals(AuthenticatedUser user, @PathVariable UUID routeId) {
        return results.ok(queryService.listRouteProposals(user.id(), routeId),
                proposals -> proposals.stream().map(MatchmakingResourceAssembler::toResource).toList());
    }
}

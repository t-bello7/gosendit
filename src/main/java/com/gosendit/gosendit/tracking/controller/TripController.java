package com.gosendit.gosendit.tracking.controller;

import com.gosendit.gosendit.tracking.dto.CompleteTripRequest;
import com.gosendit.gosendit.tracking.dto.CreateTripRequest;
import com.gosendit.gosendit.tracking.dto.LocationUpdateRequest;
import com.gosendit.gosendit.tracking.dto.TripResponse;
import com.gosendit.gosendit.tracking.exception.ValidationException;
import com.gosendit.gosendit.tracking.model.Coordinate;
import com.gosendit.gosendit.tracking.model.Trip;
import com.gosendit.gosendit.tracking.service.TripService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.RestController;
import com.gosendit.gosendit.tracking.dto.ApiError;

@RestController
@RequestMapping("/trips")
public class TripController {
    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @Operation(summary = "Create a new trip", description = "Initiates a new trip with start and end coordinates.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Trip created successfully", content = @Content(schema = @Schema(implementation = TripResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid coordinates provided", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<TripResponse> createTrip(@RequestBody(required = false) CreateTripRequest request) {
        if (request == null) {
            throw new ValidationException("Request body is required.");
        }
        Coordinate start = Coordinate.of(request.startLat(), request.startLng());
        Coordinate destination = Coordinate.of(request.endLat(), request.endLng());
        Trip trip = tripService.createTrip(start, destination);
        return ResponseEntity.status(HttpStatus.CREATED).body(tripService.toResponse(trip));
    }

    @Operation(summary = "Update trip location", description = "Updates the current location of the rider for a specific trip.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Location updated successfully", content = @Content(schema = @Schema(implementation = TripResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request or coordinates", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Trip not found", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Trip already completed", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{tripId}/locations")
    public TripResponse updateLocation(
            @PathVariable String tripId,
            @RequestBody(required = false) LocationUpdateRequest request) {
        if (request == null) {
            throw new ValidationException("Request body is required.");
        }
        Coordinate coordinate = Coordinate.of(request.latitude(), request.longitude());
        Trip trip = tripService.updateLocation(tripId, coordinate);
        return tripService.toResponse(trip);
    }

    @Operation(summary = "Get trip details", description = "Retrieves the current status and details of a trip.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trip details retrieved successfully", content = @Content(schema = @Schema(implementation = TripResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trip not found", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{tripId}")
    public TripResponse getTrip(@PathVariable String tripId) {
        Trip trip = tripService.getTrip(tripId);
        return tripService.toResponse(trip);
    }

    @Operation(summary = "Complete a trip", description = "Marks a trip as completed using a proof of delivery code.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trip completed successfully", content = @Content(schema = @Schema(implementation = TripResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid proof code", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Trip not found", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Trip already completed", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{tripId}/complete")
    public TripResponse completeTrip(
            @PathVariable String tripId,
            @RequestBody(required = false) CompleteTripRequest request) {
        if (request == null) {
            throw new ValidationException("Request body is required.");
        }
        Trip trip = tripService.completeTrip(tripId, request.proofCode());
        return tripService.toResponse(trip);
    }
}

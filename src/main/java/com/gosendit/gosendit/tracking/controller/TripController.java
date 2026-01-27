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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/trips")
public class TripController {
    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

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

    @PostMapping("/{tripId}/locations")
    public TripResponse updateLocation(
            @PathVariable String tripId,
            @RequestBody(required = false) LocationUpdateRequest request
    ) {
        if (request == null) {
            throw new ValidationException("Request body is required.");
        }
        Coordinate coordinate = Coordinate.of(request.latitude(), request.longitude());
        Trip trip = tripService.updateLocation(tripId, coordinate);
        return tripService.toResponse(trip);
    }

    @GetMapping("/{tripId}")
    public TripResponse getTrip(@PathVariable String tripId) {
        Trip trip = tripService.getTrip(tripId);
        return tripService.toResponse(trip);
    }

    @PostMapping("/{tripId}/complete")
    public TripResponse completeTrip(
            @PathVariable String tripId,
            @RequestBody(required = false) CompleteTripRequest request
    ) {
        if (request == null) {
            throw new ValidationException("Request body is required.");
        }
        Trip trip = tripService.completeTrip(tripId, request.proofCode());
        return tripService.toResponse(trip);
    }
}

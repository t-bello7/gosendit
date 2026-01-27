package com.gosendit.gosendit.tracking.service;

import com.gosendit.gosendit.tracking.dto.TripResponse;
import com.gosendit.gosendit.tracking.exception.TripNotFoundException;
import com.gosendit.gosendit.tracking.model.Coordinate;
import com.gosendit.gosendit.tracking.model.Trip;
import com.gosendit.gosendit.tracking.model.TripStatus;
import com.gosendit.gosendit.tracking.util.GeoUtils;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TripService {
    private static final double DEFAULT_SPEED_KMH = 30.0;
    private static final double METERS_PER_KM = 1000.0;
    private static final double SECONDS_PER_HOUR = 3600.0;

    private final Map<String, Trip> trips = new ConcurrentHashMap<>();
    private final Clock clock;

    public TripService(Clock clock) {
        this.clock = clock;
    }

    public Trip createTrip(Coordinate start, Coordinate destination) {
        Trip trip = Trip.create(start, destination, Instant.now(clock));
        trips.put(trip.getId(), trip);
        return trip;
    }

    public Trip getTrip(String tripId) {
        Trip trip = trips.get(tripId);
        if (trip == null) {
            throw new TripNotFoundException(tripId);
        }
        return trip;
    }

    public Trip updateLocation(String tripId, Coordinate coordinate) {
        Trip trip = getTrip(tripId);
        synchronized (trip) {
            trip.applyLocationUpdate(coordinate, Instant.now(clock));
            return trip;
        }
    }

    public Trip completeTrip(String tripId, String proofCode) {
        Trip trip = getTrip(tripId);
        synchronized (trip) {
            trip.complete(proofCode, Instant.now(clock));
            return trip;
        }
    }

    public TripResponse toResponse(Trip trip) {
        synchronized (trip) {
            double totalDistanceKm = trip.getTotalDistanceMeters() / METERS_PER_KM;
            Coordinate reference = trip.getLastLocation() != null ? trip.getLastLocation() : trip.getStart();
            double remainingMeters = trip.getStatus() == TripStatus.COMPLETED
                    ? 0.0
                    : GeoUtils.distanceMeters(reference, trip.getDestination());
            double etaMinutes = remainingMeters <= 0.0
                    ? 0.0
                    : (remainingMeters / averageSpeedMetersPerSecond(trip)) / 60.0;

            return new TripResponse(
                    trip.getId(),
                    trip.getStatus(),
                    trip.getStart(),
                    trip.getDestination(),
                    trip.getLastLocation(),
                    trip.getProofOfDeliveryCode(),
                    round(totalDistanceKm, 3),
                    round(etaMinutes, 1),
                    trip.getCreatedAt(),
                    trip.getLastUpdateAt(),
                    trip.getCompletedAt()
            );
        }
    }

    private double averageSpeedMetersPerSecond(Trip trip) {
        if (trip.getFirstUpdateAt() != null && trip.getLastUpdateAt() != null && trip.getTotalDistanceMeters() > 0.0) {
            long elapsedSeconds = Duration.between(trip.getFirstUpdateAt(), trip.getLastUpdateAt()).getSeconds();
            if (elapsedSeconds > 0) {
                return trip.getTotalDistanceMeters() / elapsedSeconds;
            }
        }
        return DEFAULT_SPEED_KMH * METERS_PER_KM / SECONDS_PER_HOUR;
    }

    private static double round(double value, int decimals) {
        double scale = Math.pow(10.0, decimals);
        return Math.round(value * scale) / scale;
    }
}

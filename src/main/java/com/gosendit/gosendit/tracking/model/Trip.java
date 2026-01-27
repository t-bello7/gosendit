package com.gosendit.gosendit.tracking.model;

import com.gosendit.gosendit.tracking.exception.TripAlreadyCompletedException;
import com.gosendit.gosendit.tracking.exception.ValidationException;
import com.gosendit.gosendit.tracking.util.GeoUtils;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
import java.util.UUID;

public class Trip {
    private final String id;
    private final Coordinate start;
    private final Coordinate destination;
    private final String proofOfDeliveryCode;
    private final Instant createdAt;
    private TripStatus status;
    private Instant firstUpdateAt;
    private Instant lastUpdateAt;
    private Instant completedAt;
    private Coordinate lastLocation;
    private double totalDistanceMeters;

    private Trip(String id, Coordinate start, Coordinate destination, String proofOfDeliveryCode, Instant createdAt) {
        this.id = id;
        this.start = start;
        this.destination = destination;
        this.proofOfDeliveryCode = proofOfDeliveryCode;
        this.createdAt = createdAt;
        this.status = TripStatus.CREATED;
    }

    public static Trip create(Coordinate start, Coordinate destination, Instant createdAt) {
        return new Trip(UUID.randomUUID().toString(), start, destination, generateProofCode(), createdAt);
    }

    public void applyLocationUpdate(Coordinate newLocation, Instant at) {
        if (status == TripStatus.COMPLETED) {
            throw new TripAlreadyCompletedException(id);
        }
        if (lastLocation != null) {
            totalDistanceMeters += GeoUtils.distanceMeters(lastLocation, newLocation);
        } else {
            firstUpdateAt = at;
        }
        lastLocation = newLocation;
        lastUpdateAt = at;
        if (status == TripStatus.CREATED) {
            status = TripStatus.IN_PROGRESS;
        }
    }

    public void complete(String proofCode, Instant at) {
        if (status == TripStatus.COMPLETED) {
            throw new TripAlreadyCompletedException(id);
        }
        if (proofCode == null || proofCode.isBlank()) {
            throw new ValidationException("Proof of delivery code is required.");
        }
        if (!proofOfDeliveryCode.equals(proofCode)) {
            throw new ValidationException("Invalid proof of delivery code.");
        }
        status = TripStatus.COMPLETED;
        completedAt = at;
        if (lastUpdateAt == null) {
            lastUpdateAt = at;
        }
    }

    public String getId() {
        return id;
    }

    public Coordinate getStart() {
        return start;
    }

    public Coordinate getDestination() {
        return destination;
    }

    public String getProofOfDeliveryCode() {
        return proofOfDeliveryCode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public TripStatus getStatus() {
        return status;
    }

    public Instant getFirstUpdateAt() {
        return firstUpdateAt;
    }

    public Instant getLastUpdateAt() {
        return lastUpdateAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Coordinate getLastLocation() {
        return lastLocation;
    }

    public double getTotalDistanceMeters() {
        return totalDistanceMeters;
    }

    private static String generateProofCode() {
        int code = ThreadLocalRandom.current().nextInt(100000, 1_000_000);
        return Integer.toString(code);
    }
}

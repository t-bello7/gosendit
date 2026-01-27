package com.gosendit.gosendit.tracking.dto;

import com.gosendit.gosendit.tracking.model.Coordinate;
import com.gosendit.gosendit.tracking.model.TripStatus;

import java.time.Instant;

public record TripResponse(
        String id,
        TripStatus status,
        Coordinate start,
        Coordinate destination,
        Coordinate lastLocation,
        String proofOfDeliveryCode,
        double totalDistanceKm,
        Double etaMinutes,
        Instant createdAt,
        Instant lastUpdatedAt,
        Instant completedAt
) {
}

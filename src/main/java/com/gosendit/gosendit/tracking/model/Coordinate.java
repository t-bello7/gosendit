package com.gosendit.gosendit.tracking.model;

import com.gosendit.gosendit.tracking.exception.ValidationException;

public record Coordinate(double latitude, double longitude) {

    public static Coordinate of(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            throw new ValidationException("Latitude and longitude are required.");
        }
        if (latitude < -90.0 || latitude > 90.0) {
            throw new ValidationException("Latitude must be between -90 and 90.");
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new ValidationException("Longitude must be between -180 and 180.");
        }
        return new Coordinate(latitude, longitude);
    }
}

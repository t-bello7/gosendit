package com.gosendit.gosendit.tracking.exception;

public class TripAlreadyCompletedException extends RuntimeException {
    public TripAlreadyCompletedException(String tripId) {
        super("Trip is already completed: " + tripId);
    }
}

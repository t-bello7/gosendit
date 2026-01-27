package com.gosendit.gosendit.tracking.dto;

import java.time.Instant;

public record ApiError(String message, Instant timestamp) {
}

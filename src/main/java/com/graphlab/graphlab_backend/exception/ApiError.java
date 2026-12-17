package com.graphlab.graphlab_backend.exception;

import java.time.Instant;
import java.util.List;

/** Corps JSON renvoyé pour toute erreur de l'API. */
public record ApiError(
        String timestamp,
        int status,
        String error,
        String message,
        List<String> details
) {
    public static ApiError of(int status, String error, String message, List<String> details) {
        return new ApiError(Instant.now().toString(), status, error, message, details);
    }
}
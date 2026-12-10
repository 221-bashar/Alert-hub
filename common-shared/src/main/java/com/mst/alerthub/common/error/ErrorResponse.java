package com.mst.alerthub.common.error;

import java.time.Instant;

/**
 * The one error format every service returns from its @RestControllerAdvice.
 * Example: {"timestamp":"...","status":404,"error":"Not Found","message":"Action 7 not found","path":"/actions/7"}
 */
public record ErrorResponse(Instant timestamp, int status, String error, String message, String path) {

    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(Instant.now(), status, error, message, path);
    }
}

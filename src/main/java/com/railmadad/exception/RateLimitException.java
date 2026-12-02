package com.railmadad.exception;

/**
 * Exception thrown when rate limits for OTP/email requests are exceeded.
 * Preserved for use by GlobalExceptionHandler and any remaining code.
 */
public class RateLimitException extends RuntimeException {
    public RateLimitException(String message) { super(message); }
}
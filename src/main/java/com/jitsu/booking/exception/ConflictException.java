package com.jitsu.booking.exception;

public class ConflictException extends ApiException {
    public ConflictException(String message) {
        super(message, 409); // 409 Conflict
    }
}

package com.jitsu.booking.controller.base;

public record ResponseEntity<T>(T body, int statusCode) {
}

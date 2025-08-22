package com.jitsu.booking.controller;

import com.jitsu.booking.controller.base.AbstractHttpHandler;
import com.jitsu.booking.controller.base.ResponseEntity;
import com.sun.net.httpserver.HttpExchange;

import java.util.Map;

public class HealthCheckHandler extends AbstractHttpHandler {

    @Override
    protected ResponseEntity<?> doGet(HttpExchange exchange) {
        Map<String, String> response = Map.of(
            "status", "ok",
            "message", "Service is running"
        );
        return new ResponseEntity<>(response, 200);
    }
}
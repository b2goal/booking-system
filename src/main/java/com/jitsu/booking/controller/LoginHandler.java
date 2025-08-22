package com.jitsu.booking.controller;

import com.jitsu.booking.controller.base.AbstractHttpHandler;
import com.jitsu.booking.controller.base.ResponseEntity;
import com.jitsu.booking.dto.LoginRequest;
import com.jitsu.booking.exception.BadRequestException;
import com.jitsu.booking.exception.UnauthorizedException;
import com.jitsu.booking.service.AuthService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class LoginHandler extends AbstractHttpHandler {
    private final AuthService authService;

    public LoginHandler(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected ResponseEntity<?> doPost(HttpExchange exchange) throws IOException {
        LoginRequest loginRequest = parseRequestBody(exchange, LoginRequest.class);

        if (loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
            throw new BadRequestException("Missing username or password");
        }

        Optional<String> tokenOpt = authService.login(loginRequest.getUsername(), loginRequest.getPassword());

        if (tokenOpt.isPresent()) {
            return new ResponseEntity<>(Map.of("token", tokenOpt.get()), 200);
        } else {
            throw new UnauthorizedException("Invalid credentials");
        }
    }
}

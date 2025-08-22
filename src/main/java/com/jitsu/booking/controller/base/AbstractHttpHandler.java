package com.jitsu.booking.controller.base;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.jitsu.booking.exception.ApiException;
import com.jitsu.booking.exception.BadRequestException;
import com.jitsu.booking.util.GsonUtil;
import com.jitsu.booking.util.HttpUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

public abstract class AbstractHttpHandler implements HttpHandler {

    private static final Logger log = LoggerFactory.getLogger(AbstractHttpHandler.class);
    protected final Gson gson = GsonUtil.getGson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            ResponseEntity<?> responseEntity = switch (exchange.getRequestMethod()) {
                case "GET" -> doGet(exchange);
                case "POST" -> doPost(exchange);
                case "PUT" -> doPut(exchange);
                case "DELETE" -> doDelete(exchange);
                default -> throw new ApiException("Method Not Allowed", 405) {};
            };

            if (responseEntity != null) {
                String responseBody = gson.toJson(responseEntity.body());
                HttpUtils.sendJsonResponse(exchange, responseBody, responseEntity.statusCode());
            } else {
                // Handle cases where handler returns null (e.g., 204 No Content)
                exchange.sendResponseHeaders(204, -1);
            }
        } catch (ApiException e) {
            Map<String, String> errorResponse = Collections.singletonMap("error", e.getMessage());
            HttpUtils.sendJsonResponse(exchange, gson.toJson(errorResponse), e.getStatusCode());
        } catch (Exception e) {
            log.error("An unexpected error occurred while handling the request", e);
            String errorMessage = "An unexpected error occurred. Please try again later.";
            HttpUtils.sendJsonResponse(exchange, gson.toJson(Collections.singletonMap("error", errorMessage)), 500);
        } finally {
            exchange.close();
        }
    }

    protected ResponseEntity<?> doGet(HttpExchange exchange) throws IOException {
        throw new ApiException("Method Not Allowed", 405) {};
    }

    protected ResponseEntity<?> doPost(HttpExchange exchange) throws IOException {
        throw new ApiException("Method Not Allowed", 405) {};
    }

    protected ResponseEntity<?> doPut(HttpExchange exchange) throws IOException {
        throw new ApiException("Method Not Allowed", 405) {};
    }

    protected ResponseEntity<?> doDelete(HttpExchange exchange) throws IOException {
        throw new ApiException("Method Not Allowed", 405) {};
    }

    protected <T> T parseRequestBody(HttpExchange exchange, Class<T> classOfT) throws IOException {

        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            T result = GsonUtil.getGson().fromJson(reader, classOfT);
            if (result == null) {
                throw new BadRequestException("Request body is null or malformed.");
            }
            return result;
        } catch (JsonSyntaxException e) {
            throw new BadRequestException("Malformed JSON in request body: " + e.getMessage());
        }
    }
}
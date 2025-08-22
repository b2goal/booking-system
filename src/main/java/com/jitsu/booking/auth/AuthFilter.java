package com.jitsu.booking.auth;

import com.jitsu.booking.util.Constants;
import com.jitsu.booking.util.HttpUtils;
import com.jitsu.booking.util.JwtUtil;
import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Optional;

public class AuthFilter extends Filter {

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        String authHeader = exchange.getRequestHeaders().getFirst(Constants.Http.HEADER_AUTHORIZATION);
        String token = null;
        if (authHeader != null && authHeader.startsWith(Constants.Http.BEARER_PREFIX)) {
            token = authHeader.substring(Constants.Http.BEARER_PREFIX.length());
        }
        Optional<JwtUtil.DecodedToken> decodedTokenOpt = JwtUtil.verifyAndDecode(token);

        if (decodedTokenOpt.isEmpty()) {
            HttpUtils.sendJsonResponse(exchange, "{\"error\":\"Unauthorized: Invalid or expired token\"}", 401);
            return;
        }

        JwtUtil.DecodedToken decodedToken = decodedTokenOpt.get();

        // Use constants instead of magic strings.
        exchange.setAttribute(Constants.RequestAttributes.USER_ID, decodedToken.userId());
        exchange.setAttribute(Constants.RequestAttributes.USER_ROLE, decodedToken.role());

        chain.doFilter(exchange);
    }

    @Override
    public String description() {
        return "Authenticates requests by validating the JWT in the Authorization header.";
    }
}

package com.jitsu.booking.auth;

import com.jitsu.booking.util.Constants;
import com.jitsu.booking.util.HttpUtils;
import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Set;

public class RoleFilter extends Filter {
    private final Set<String> allowedRoles;
    public RoleFilter(Set<String> allowedRoles) {
        this.allowedRoles = allowedRoles;
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        String userRole = (String) exchange.getAttribute(Constants.RequestAttributes.USER_ROLE);
        if (userRole == null || !allowedRoles.contains(userRole)) {
            String errorMessage = "{\"error\":\"Forbidden: You do not have permission for this resource\"}";
            HttpUtils.sendJsonResponse(exchange, errorMessage, 403);
            return;
        }
        chain.doFilter(exchange);
    }

    @Override
    public String description() {
        return "Authorizes requests by checking if the user's role is in the allowed set.";
    }
}

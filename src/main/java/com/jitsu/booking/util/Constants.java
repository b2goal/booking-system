package com.jitsu.booking.util;

public class Constants {

    private Constants() {
    }

    public static final class AppRoles {
        public static final String ADMIN = "ADMIN";
        public static final String DRIVER = "DRIVER";
        public static final String UNKNOWN = "UNKNOWN";
        private AppRoles() {
        }
    }

    public static class RequestAttributes {
        public static final String USER_ID = "user_id";
        public static final String USER_ROLE = "user_role";
        private RequestAttributes() {}
    }

    public static final class TicketStatus {
        public static final String AVAILABLE = "AVAILABLE";
        public static final String BOOKED = "BOOKED";
        public static final String CLAIMED = "CLAIMED";
        public static final String EXPIRED = "EXPIRED";

        private TicketStatus() {}
    }

    public static final class Http {
        public static final String HEADER_CONTENT_TYPE = "Content-Type";
        public static final String HEADER_AUTHORIZATION = "Authorization";
        public static final String BEARER_PREFIX = "Bearer ";

        private Http() {}
    }

}

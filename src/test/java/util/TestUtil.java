package util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.jitsu.booking.model.BookingSession;
import com.jitsu.booking.model.Ticket;
import com.jitsu.booking.util.GsonUtil;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public class TestUtil {

    private static final Gson gson = GsonUtil.getGson();

    /**
     * Converts a Java object into its JSON string representation.
     */
    public static String toJson(Object object) {
        return gson.toJson(object);
    }

    /**
     * Parses the JSON response body into an object of the specified class.
     */
    public static <T> T fromJson(HttpResponse<String> response, Class<T> classOfT) {
        return gson.fromJson(response.body(), classOfT);
    }

    public static BookingSession createSessionForToday(String name, String zone, String adminToken) throws IOException, InterruptedException {
        Map<String, Object> sessionData = Map.of(
                "name", name,
                "regionCode", zone,
                "targetDate", LocalDate.now().plusDays(1).toString(),
                "startBookingTime", LocalDateTime.now().minusHours(1),
                "endBookingTime", LocalDateTime.now().plusHours(1),
                "latestCancellationTime", LocalDateTime.now().plusMinutes(30)
        );
        HttpResponse<String> response = TestHttpClient.post("/api/admin/sessions", toJson(sessionData), adminToken);
        if (response.statusCode() != 201) {
            throw new RuntimeException("Failed to create session for test setup. Status: " + response.statusCode());
        }
        return fromJson(response, BookingSession.class);
    }

    public static Ticket createTicketForSession(int sessionId, String zone, String adminToken) throws IOException, InterruptedException {
        Map<String, Object> ticketData = Map.of("zone", zone);
        String url = "/api/admin/sessions/" + sessionId + "/tickets";
        HttpResponse<String> response = TestHttpClient.post(url, toJson(ticketData), adminToken);
        if (response.statusCode() != 201) {
            throw new RuntimeException("Failed to create ticket for test setup. Status: " + response.statusCode());
        }
        return fromJson(response, Ticket.class);
    }

    /**
     * A shared utility to log in a user and extract the JWT token.
     */
    public static String loginAndGetToken(String username, String password) throws IOException, InterruptedException {
        String requestBody = toJson(Map.of("username", username, "password", password));
        HttpResponse<String> response = TestHttpClient.post("/api/login", requestBody, null);

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to log in during test setup. Status: " + response.statusCode() + " Body: " + response.body());
        }

        Type type = new TypeToken<Map<String, String>>(){}.getType();
        Map<String, String> responseMap = gson.fromJson(response.body(), type);
        return responseMap.get("token");
    }
}

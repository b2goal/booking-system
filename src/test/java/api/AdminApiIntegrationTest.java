package api;

import com.google.gson.Gson;
import com.jitsu.booking.dao.TicketDao;
import com.jitsu.booking.dao.UserDao;
import com.jitsu.booking.dto.AdminUpdateTicketRequest;
import com.jitsu.booking.model.BookingSession;
import com.jitsu.booking.model.Ticket;
import com.jitsu.booking.model.User;
import com.jitsu.booking.util.Constants;
import com.jitsu.booking.util.GsonUtil;
import org.junit.jupiter.api.*;
import util.TestDatabaseUtil;
import util.TestHttpClient;
import util.TestServer;
import util.TestUtil;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdminApiIntegrationTest {

    private String adminToken;
    private String driverToken;
    private static int createdSessionId;
    private static int createdTicketId;
    private final Gson gson = GsonUtil.getGson();
    private final UserDao userDao = new UserDao();

    @BeforeAll
    void setupAll() throws IOException, InterruptedException {
        // Create test users
        userDao.createUser("adminUserTest", "password", Constants.AppRoles.ADMIN);
        userDao.createUser("driverUserTest", "password", Constants.AppRoles.DRIVER);

        // Start server
        TestServer.start();

        // Login to get tokens
        adminToken = TestUtil.loginAndGetToken("adminUserTest", "password");
        driverToken = TestUtil.loginAndGetToken("driverUserTest", "password");
    }

    @AfterAll
    void tearDownAll() {
        TestServer.stop();
        TestDatabaseUtil.deleteUsersByNames(List.of("adminUserTest", "driverUserTest"));
    }

    // --- Test Authentication & Authorization ---

    @Test
    @Order(1)
    void accessAdminEndpoint_asDriver_shouldReturn403() throws IOException, InterruptedException {
        HttpResponse<String> response = TestHttpClient.post("/api/admin/sessions", "{}", driverToken);
        assertEquals(403, response.statusCode());
    }

    @Test
    @Order(2)
    void accessAdminEndpoint_withoutToken_shouldReturn401() throws IOException, InterruptedException {
        HttpResponse<String> response = TestHttpClient.post("/api/admin/sessions", "{}", null);
        assertEquals(401, response.statusCode());
    }

    // --- Test Booking Session Endpoints ---

    @Test
    @Order(3)
    void createSession_asAdmin_shouldReturn201() throws IOException, InterruptedException {
        LocalDateTime now = LocalDateTime.now();

        Map<String, Object> sessionData = Map.of(
                "name", "Morning Run SFO",
                "regionCode", "SFO",
                "targetDate", now.toLocalDate().plusDays(1).toString(),
                "startBookingTime", now,
                "endBookingTime", now.plusHours(1),
                "latestCancellationTime", now.plusMinutes(30),
                "maxTicketsPerDriver", 5
        );
        String requestBody = TestUtil.toJson(sessionData);
        
        HttpResponse<String> response = TestHttpClient.post("/api/admin/sessions", requestBody, adminToken);
        
        assertEquals(201, response.statusCode());
        
        BookingSession createdSession = TestUtil.fromJson(response, BookingSession.class);
        assertNotNull(createdSession);
        assertEquals("Morning Run SFO", createdSession.getName());
        assertEquals("SFO", createdSession.getRegionCode());

        // Save the created session ID for later tests
        createdSessionId = createdSession.getId();
    }

    @Test
    @Order(4)
    void listSessions_asAdmin_shouldReturn200() throws IOException, InterruptedException {
        assertNotEquals(0, createdSessionId, "A session should have been created in the previous test");

        HttpResponse<String> response = TestHttpClient.get("/api/admin/sessions", adminToken);

        assertEquals(200, response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.startsWith("["), "Response should be a JSON array");
        assertTrue(responseBody.contains("\"id\":" + createdSessionId), "Response should contain the created session");
    }
    
    // --- Test Ticket Endpoints ---

    @Test
    @Order(5)
    void createTicket_asAdmin_shouldReturn201() throws IOException, InterruptedException {
        assertNotEquals(0, createdSessionId, "A session must be created first");
        Map<String, Object> ticketData = Map.of(
                "zone", "Z1"
        );
        String requestBody = TestUtil.toJson(ticketData);
        String url = "/api/admin/sessions/" + createdSessionId + "/tickets";

        HttpResponse<String> response = TestHttpClient.post(url, requestBody, adminToken);

        assertEquals(201, response.statusCode());
        Ticket createdTicket = TestUtil.fromJson(response, Ticket.class);
        assertEquals("Z1", createdTicket.getZone());
        assertEquals(createdSessionId, createdTicket.getSessionId());

        // Save for the next test
        createdTicketId = createdTicket.getId();
    }

    @Test
    @Order(6)
    void listTicketsInSession_asAdmin_shouldReturn200() throws IOException, InterruptedException {
        assertNotEquals(0, createdSessionId, "A session must be created first");
        assertNotEquals(0, createdTicketId, "A ticket must be created first");

        String url = "/api/admin/sessions/" + createdSessionId + "/tickets";
        HttpResponse<String> response = TestHttpClient.get(url, adminToken);

        assertEquals(200, response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains("\"id\":" + createdTicketId));
        assertTrue(responseBody.contains("\"zone\":\"Z1\""));
    }
    
    @Test
    @Order(7)
    void overrideTicketBooking_asAdmin_shouldReturn200() throws IOException, InterruptedException {
        User driver = userDao.findByName("driverUserTest").orElseThrow();
        int driverId = driver.getId();
        
        // Admin books the ticket for the driver
        String requestBody = gson.toJson(Map.of("userId", driverId));
        HttpResponse<String> response = TestHttpClient.put("/api/admin/tickets/" + createdTicketId + "/book", requestBody, adminToken);
        assertEquals(200, response.statusCode());
        Ticket updatedTicket = gson.fromJson(response.body(), Ticket.class);
        assertEquals(driverId, updatedTicket.getUserId());
        assertEquals(Constants.TicketStatus.BOOKED, updatedTicket.getStatus());

        // Admin un-books the ticket
        String unbookRequestBody = gson.toJson(new AdminUpdateTicketRequest());
        response = TestHttpClient.put("/api/admin/tickets/" + createdTicketId + "/book", unbookRequestBody, adminToken);
        assertEquals(200, response.statusCode());
        updatedTicket = gson.fromJson(response.body(), Ticket.class);
        assertNull(updatedTicket.getUserId());
        assertEquals(Constants.TicketStatus.AVAILABLE, updatedTicket.getStatus());
    }
    
    @Test
    @Order(8)
    void overrideTicketClaim_asAdmin_shouldReturn200() throws IOException, InterruptedException {
        User driver = userDao.findByName("driverUserTest").orElseThrow();
        int driverId = driver.getId();

        // First, book the ticket for the driver to make it claimable
        new TicketDao().adminUpdateBooking(createdTicketId, driverId);

        // Admin claims the ticket for the driver
        String requestBody = gson.toJson(Map.of("userId", driverId));
        HttpResponse<String> response = TestHttpClient.put("/api/admin/tickets/" + createdTicketId + "/claim", requestBody, adminToken);
        assertEquals(200, response.statusCode());
        Ticket updatedTicket = gson.fromJson(response.body(), Ticket.class);
        assertEquals(Constants.TicketStatus.CLAIMED, updatedTicket.getStatus());

        // Admin un-claims the ticket
        String unclaimRequestBody = gson.toJson(new AdminUpdateTicketRequest());
        response = TestHttpClient.put("/api/admin/tickets/" + createdTicketId + "/claim", unclaimRequestBody, adminToken);
        assertEquals(200, response.statusCode());
        updatedTicket = gson.fromJson(response.body(), Ticket.class);
        assertEquals(Constants.TicketStatus.BOOKED, updatedTicket.getStatus());
    }

    @Test
    @Order(9)
    void deleteTicket_asAdmin_shouldReturn204() throws IOException, InterruptedException {
        HttpResponse<String> response = TestHttpClient.delete("/api/admin/sessions/" + createdSessionId + "/tickets/" + createdTicketId, adminToken);
        assertEquals(204, response.statusCode());

        // Verify the ticket is actually deleted
        String url = "/api/admin/sessions/" + createdSessionId + "/tickets";
        HttpResponse<String> getResponse = TestHttpClient.get(url, adminToken);
        assertFalse(getResponse.body().contains("\"id\":" + createdTicketId));
    }

    @Test
    @Order(10)
    void deleteSession_asAdmin_shouldReturn204() throws IOException, InterruptedException {
        assertNotEquals(0, createdSessionId, "A session should have been created in a previous test");

        HttpResponse<String> deleteResponse = TestHttpClient.delete("/api/admin/sessions/" + createdSessionId, adminToken);
        assertEquals(204, deleteResponse.statusCode());

        // Verify that the session is actually deleted
        HttpResponse<String> getResponse = TestHttpClient.get("/api/admin/sessions", adminToken);
        assertEquals(200, getResponse.statusCode());
        assertFalse(getResponse.body().contains("\"id\": " + createdSessionId), "Deleted session should not be in the list");
    }

}

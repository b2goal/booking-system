package api;

import com.google.gson.Gson;
import com.jitsu.booking.dao.TicketDao;
import com.jitsu.booking.dao.UserDao;
import com.jitsu.booking.model.Assignment;
import com.jitsu.booking.model.BookingSession;
import com.jitsu.booking.model.Ticket;
import com.jitsu.booking.util.Constants;
import com.jitsu.booking.util.GsonUtil;
import org.junit.jupiter.api.*;
import util.TestDatabaseUtil;
import util.TestHttpClient;
import util.TestServer;
import util.TestUtil;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DriverApiIntegrationTest {

    private String adminToken; // Need admin to set up data
    private String driverToken;
    private String otherDriverToken;
    private String driver3Token;
    private String driver4Token;

    private static int availableTicketId;
    private static int bookedTicketId;

    private final UserDao userDao = new UserDao();
    private final TicketDao ticketDao = new TicketDao();
    private final Gson gson = GsonUtil.getGson();


    @BeforeAll
    void setupAll() throws IOException, InterruptedException {
        // Create test users
        userDao.createUser("driverTestAdmin", "p", Constants.AppRoles.ADMIN);
        userDao.createUser("driverTestDriver", "p", Constants.AppRoles.DRIVER);
        userDao.createUser("otherDriver", "p", Constants.AppRoles.DRIVER);
        userDao.createUser("driver3", "p", Constants.AppRoles.DRIVER);
        userDao.createUser("driver4", "p", Constants.AppRoles.DRIVER);

        TestServer.start();
        adminToken = TestUtil.loginAndGetToken("driverTestAdmin", "p");
        driverToken = TestUtil.loginAndGetToken("driverTestDriver", "p");
        otherDriverToken = TestUtil.loginAndGetToken("otherDriver", "p");
        driver3Token = TestUtil.loginAndGetToken("driver3", "p");
        driver4Token = TestUtil.loginAndGetToken("driver4", "p");

        // Dynamic date and time for session creation
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = today.atTime(9, 0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");


        // Admin creates a session and tickets
        HttpResponse<String> sessionResponse = TestHttpClient.post("/api/admin/sessions",
                TestUtil.toJson(Map.of(
                        "name", "Test Session for Drivers",
                        "regionCode", "TEST",
                        "targetDate", today.plusDays(1).toString(),
                        "startBookingTime", startTime.format(formatter),
                        "endBookingTime", startTime.plusHours(8).format(formatter),
                        "latestCancellationTime", startTime.plusHours(4).format(formatter)
                )), adminToken);
        assertEquals(201, sessionResponse.statusCode());
        BookingSession session = TestUtil.fromJson(sessionResponse, BookingSession.class);

        // Create an available ticket
        HttpResponse<String> availableTicketResponse = TestHttpClient.post("/api/admin/sessions/" + session.getId() + "/tickets",
                TestUtil.toJson(Map.of(
                        "zone", "A"
                )), adminToken);
        assertEquals(201, availableTicketResponse.statusCode());
        availableTicketId = TestUtil.fromJson(availableTicketResponse, Ticket.class).getId();

        // Create another ticket and book it for another driver
        HttpResponse<String> bookedTicketResponse = TestHttpClient.post("/api/admin/sessions/" + session.getId() + "/tickets",
                TestUtil.toJson(Map.of(
                        "zone", "B"
                )), adminToken);
        assertEquals(201, bookedTicketResponse.statusCode());
        bookedTicketId = TestUtil.fromJson(bookedTicketResponse, Ticket.class).getId();
        ticketDao.adminUpdateBooking(bookedTicketId, userDao.findByName("otherDriver").orElseThrow().getId());
    }

    @AfterAll
    void tearDownAll() {
        TestServer.stop();
        TestDatabaseUtil.deleteUsersByNames(List.of("driverTestAdmin", "driverTestDriver", "otherDriver", "driver3", "driver4"));
    }

    @Test
    void listAvailableTickets_shouldReturnOnlyAvailable() throws IOException, InterruptedException {
        HttpResponse<String> response = TestHttpClient.get("/api/driver/tickets/available", driverToken);

        assertEquals(200, response.statusCode());
        String responseBody = response.body();

        assertTrue(responseBody.contains("\"id\":" + availableTicketId), "Response should contain the available ticket");
        assertFalse(responseBody.contains("\"id\":" + bookedTicketId), "Response should NOT contain the booked ticket");
    }

    // --- Test GET Endpoints ---
    
    @Test
    @Order(2)
    void listAvailableSessions_asDriver_shouldReturn200() throws IOException, InterruptedException {
        HttpResponse<String> response = TestHttpClient.get("/api/driver/sessions/available", driverToken);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Test Session for Drivers"));
    }

    @Test
    @Order(3)
    void listMyTickets_asDriver_shouldReturn200() throws IOException, InterruptedException {
        // Initially, the driver has no tickets
        HttpResponse<String> response = TestHttpClient.get("/api/driver/tickets", driverToken);
        assertEquals(200, response.statusCode());
        assertEquals("[]", response.body());

        // The other driver should have one ticket
        HttpResponse<String> otherDriverResponse = TestHttpClient.get("/api/driver/tickets", otherDriverToken);
        assertEquals(200, otherDriverResponse.statusCode());
        assertTrue(otherDriverResponse.body().contains("\"id\":" + bookedTicketId));
    }
    
    // --- Test Book/Unbook Endpoints ---

    @Test
    @Order(4)
    void bookTicket_asDriver_shouldReturn200() throws IOException, InterruptedException {
        // Book the available ticket
        HttpResponse<String> response = TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/book", "", driverToken);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"status\":\"BOOKED\""));

        // Verify the driver now has this ticket
        HttpResponse<String> myTicketsResponse = TestHttpClient.get("/api/driver/tickets", driverToken);
        assertTrue(myTicketsResponse.body().contains("\"id\":" + availableTicketId));

        // Try to book a ticket that's already booked
        HttpResponse<String> badResponse = TestHttpClient.post("/api/driver/tickets/" + bookedTicketId + "/book", "", driverToken);
        assertEquals(409, badResponse.statusCode()); // Expect 409 Conflict now
    }

    @Test
    @Order(5)
    void unbookTicket_asDriver_shouldReturn204() throws IOException, InterruptedException {
        // Unbook the ticket we just booked
        HttpResponse<String> response = TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/unbook", "", driverToken);
        assertEquals(204, response.statusCode());

        // Verify the driver no longer has this ticket
        HttpResponse<String> myTicketsResponse = TestHttpClient.get("/api/driver/tickets", driverToken);
        assertEquals("[]", myTicketsResponse.body());

        // Try to unbook a ticket belonging to another driver
        HttpResponse<String> badResponse = TestHttpClient.post("/api/driver/tickets/" + bookedTicketId + "/unbook", "", driverToken);
        assertEquals(400, badResponse.statusCode()); // Bad Request
    }

    // --- Test Claim/Unclaim Endpoints ---

    @Test
    @Order(6)
    void claimTicket_asDriver_shouldReturn200() throws IOException, InterruptedException {
        // This test now verifies the happy path for claiming an ASSIGNMENT.
        // 1. Book a ticket
        HttpResponse<String> bookResponse = TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/book", "", driverToken);
        assertEquals(200, bookResponse.statusCode());

        // 2. Create a matching assignment
        LocalDate targetDate = LocalDate.now().plusDays(1);
        Assignment assignment = TestDatabaseUtil.createDummyAssignment("A", targetDate, "Route for claim test");

        // 3. Now, claim it with the assignmentId
        String requestBody = gson.toJson(Map.of("assignmentId", assignment.getId()));
        HttpResponse<String> claimResponse = TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/claim", requestBody, driverToken);
        assertEquals(200, claimResponse.statusCode());
        
        Ticket claimedTicket = gson.fromJson(claimResponse.body(), Ticket.class);
        assertEquals(Constants.TicketStatus.CLAIMED, claimedTicket.getStatus());
        assertEquals(assignment.getId(), claimedTicket.getAssignmentId());

        // Try to claim a ticket that is not booked by this driver - should fail
        HttpResponse<String> badResponse = TestHttpClient.post("/api/driver/tickets/" + bookedTicketId + "/claim", requestBody, driverToken);
        assertEquals(400, badResponse.statusCode());
    }

    @Test
    @Order(7)
    void unclaimTicket_asDriver_shouldReturn204() throws IOException, InterruptedException {
        // This test now verifies un-claiming an ASSIGNMENT.
        // 1. The ticket was claimed in the previous test. Now, un-claim it.
        HttpResponse<String> response = TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/unclaim", "", driverToken);
        assertEquals(204, response.statusCode());

        // 2. Verify the ticket is back to BOOKED status and assignmentId is null
        Ticket ticket = ticketDao.findById(availableTicketId).orElseThrow();
        assertEquals(Constants.TicketStatus.BOOKED, ticket.getStatus());
        assertNull(ticket.getAssignmentId());

        // 3. Clean up by un-booking the ticket
        TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/unbook", "", driverToken);
    }


    @Test
    @Order(9)
    void unclaimAssignment_asDriver_shouldReturn204() throws IOException, InterruptedException {
        // 1. Setup: Book and claim a ticket first to have something to unclaim.
        TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/book", "", driverToken);
        LocalDate targetDate = LocalDate.now().plusDays(1);
        Assignment assignment = TestDatabaseUtil.createDummyAssignment("A", targetDate, "Route to unclaim");
        String claimBody = gson.toJson(Map.of("assignmentId", assignment.getId()));
        TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/claim", claimBody, driverToken);

        // 2. Action: Driver calls unclaim.
        HttpResponse<String> response = TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/unclaim", "", driverToken);
        
        // 3. Assert: Response is 204 No Content.
        assertEquals(204, response.statusCode());

        // 4. Assert: Fetch the ticket and verify its state.
        Ticket ticket = ticketDao.findById(availableTicketId).orElseThrow();
        assertNull(ticket.getAssignmentId());
        assertEquals(Constants.TicketStatus.BOOKED, ticket.getStatus());
    }

    @Test
    @Order(10)
    void claimAssignment_withMismatchedZone_shouldReturn400() throws IOException, InterruptedException {
        // 1. Book ticket in zone 'A'
        TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/book", "", driverToken);

        // 2. Create assignment in zone 'B'
        LocalDate targetDate = LocalDate.now().plusDays(1);
        Assignment assignmentInZoneB = TestDatabaseUtil.createDummyAssignment("B", targetDate, "Route details for B");

        // 3. Attempt to claim assignment in Zone B with ticket for Zone A
        String requestBody = gson.toJson(Map.of("assignmentId", assignmentInZoneB.getId()));
        HttpResponse<String> response = TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/claim", requestBody, driverToken);

        // 4. Assert Bad Request
        assertEquals(400, response.statusCode());

        // Cleanup to not affect other tests
        TestHttpClient.post("/api/driver/tickets/" + availableTicketId + "/unbook", "", driverToken);
    }

    @Test
    @Order(11)
    void claimAssignment_whenAlreadyClaimed_shouldReturn409() throws IOException, InterruptedException {
        // 1. Setup: Create one assignment and two tickets in the same zone for two different drivers.
        LocalDate targetDate = LocalDate.now().plusDays(1);
        String zone = "C";
        Assignment assignment = TestDatabaseUtil.createDummyAssignment(zone, targetDate, "Route for race condition test");

        // Get user IDs
        int driverId = userDao.findByName("driverTestDriver").orElseThrow().getId();
        int otherDriverId = userDao.findByName("otherDriver").orElseThrow().getId();

        // Create a new session and tickets for this test to avoid side effects
        BookingSession session = TestUtil.createSessionForToday("Race Condition Session", zone, adminToken);
        Ticket ticket1 = TestUtil.createTicketForSession(session.getId(), zone, adminToken);
        Ticket ticket2 = TestUtil.createTicketForSession(session.getId(), zone, adminToken);

        // Book tickets for the two drivers
        ticketDao.adminUpdateBooking(ticket1.getId(), driverId);
        ticketDao.adminUpdateBooking(ticket2.getId(), otherDriverId);

        // 2. Action: Driver 1 claims the assignment successfully.
        String requestBody = gson.toJson(Map.of("assignmentId", assignment.getId()));
        HttpResponse<String> response1 = TestHttpClient.post("/api/driver/tickets/" + ticket1.getId() + "/claim", requestBody, driverToken);
        assertEquals(200, response1.statusCode());

        // 3. Action: Driver 2 attempts to claim the same assignment.
        HttpResponse<String> response2 = TestHttpClient.post("/api/driver/tickets/" + ticket2.getId() + "/claim", requestBody, otherDriverToken);

        // 4. Assert: Driver 2 gets a 409 Conflict.
        assertEquals(409, response2.statusCode());
    }

    @Test
    @Order(12)
    void bookTicket_whenAlreadyBooked_shouldReturn409() throws IOException, InterruptedException {
        // 1. The 'bookedTicketId' is already booked by 'otherDriver' in the @BeforeAll setup.
        // 2. Our main driver ('driverTestDriver') attempts to book it.
        HttpResponse<String> response = TestHttpClient.post("/api/driver/tickets/" + bookedTicketId + "/book", "", driverToken);

        // 3. Assert that the attempt fails with a 409 Conflict error.
        assertEquals(409, response.statusCode());
    }

    @Test
    @Order(13)
    void bookTicket_raceConditionWithMultipleDrivers_onlyOneSucceeds() throws Exception {
        // 1. Setup: Create a single available ticket for this test
        BookingSession session = TestUtil.createSessionForToday("Race Test Session", "RACE", adminToken);
        Ticket raceTicket = TestUtil.createTicketForSession(session.getId(), "RACE", adminToken);
        int raceTicketId = raceTicket.getId();

        List<String> competingTokens = List.of(driverToken, otherDriverToken, driver3Token, driver4Token);
        int numDrivers = competingTokens.size();
        ExecutorService executor = Executors.newFixedThreadPool(numDrivers);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        CountDownLatch endGate = new CountDownLatch(numDrivers);

        // 2. Action: All drivers attempt to book the same ticket concurrently
        for (String token : competingTokens) {
            executor.submit(() -> {
                try {
                    HttpResponse<String> response = TestHttpClient.post("/api/driver/tickets/" + raceTicketId + "/book", "", token);
                    if (response.statusCode() == 200) {
                        successCount.incrementAndGet();
                    } else if (response.statusCode() == 409) {
                        conflictCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    // In a real test suite, you'd likely log this
                } finally {
                    endGate.countDown();
                }
            });
        }

        // 3. Wait for all threads to complete
        boolean finishedInTime = endGate.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        assertTrue(finishedInTime, "Test timed out waiting for threads to complete.");

        // 4. Assertion: Exactly one driver should succeed, the rest should get a conflict
        assertEquals(1, successCount.get(), "Exactly one driver should have successfully booked the ticket.");
        assertEquals(numDrivers - 1, conflictCount.get(), "The other drivers should have received a conflict error.");
    }
}

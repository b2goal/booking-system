package com.jitsu.booking.scheduler;

import com.jitsu.booking.dao.BookingSessionDao;
import com.jitsu.booking.dao.TicketDao;
import com.jitsu.booking.dao.UserDao;
import com.jitsu.booking.model.BookingSession;
import com.jitsu.booking.model.Ticket;
import com.jitsu.booking.model.User;
import com.jitsu.booking.scheduler.jobs.CleanUpExpiredTicketsJob;
import com.jitsu.booking.service.TicketService;
import com.jitsu.booking.util.Constants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CleanUpExpiredTicketsJobTest {

    private final UserDao userDao = new UserDao();
    private final BookingSessionDao sessionDao = new BookingSessionDao();
    private final TicketDao ticketDao = new TicketDao();
    private final TicketService ticketService = new TicketService(ticketDao);
    private final CleanUpExpiredTicketsJob job = new CleanUpExpiredTicketsJob(ticketService);

    private User testUser;
    private BookingSession pastSession;
    private BookingSession futureSession;
    private Ticket pastSessionAvailableTicket;
    private Ticket pastSessionBookedTicket;
    private Ticket futureSessionAvailableTicket;

    @BeforeEach
    void setUp() {
        // Create a user
        testUser = userDao.createUser("testdriver", "password", Constants.AppRoles.DRIVER);

        // Create a booking session that has already ended
        pastSession = new BookingSession();
        pastSession.setName("Past Session");
        pastSession.setRegionCode("SGN");
        pastSession.setTargetDate(LocalDate.now().minusDays(1));
        pastSession.setStartBookingTime(LocalDateTime.now().minusDays(2));
        pastSession.setEndBookingTime(LocalDateTime.now().minusDays(1)); // Ended yesterday
        pastSession.setLatestCancellationTime(LocalDateTime.now().minusDays(1));
        pastSession = sessionDao.create(pastSession);

        // Create a booking session that is still active
        futureSession = new BookingSession();
        futureSession.setName("Future Session");
        futureSession.setRegionCode("SGN");
        futureSession.setTargetDate(LocalDate.now().plusDays(1));
        futureSession.setStartBookingTime(LocalDateTime.now().minusDays(1));
        futureSession.setEndBookingTime(LocalDateTime.now().plusDays(1)); // Ends tomorrow
        futureSession.setLatestCancellationTime(LocalDateTime.now().plusDays(1));
        futureSession = sessionDao.create(futureSession);

        // Create an AVAILABLE ticket for the past session
        pastSessionAvailableTicket = new Ticket();
        pastSessionAvailableTicket.setSessionId(pastSession.getId());
        pastSessionAvailableTicket.setZone("ZoneA");
        pastSessionAvailableTicket.setTargetDate(pastSession.getTargetDate());
        pastSessionAvailableTicket = ticketDao.create(pastSessionAvailableTicket);

        // Create a BOOKED ticket for the past session
        pastSessionBookedTicket = new Ticket();
        pastSessionBookedTicket.setSessionId(pastSession.getId());
        pastSessionBookedTicket.setZone("ZoneB");
        pastSessionBookedTicket.setTargetDate(pastSession.getTargetDate());
        pastSessionBookedTicket = ticketDao.create(pastSessionBookedTicket);
        ticketDao.driverBookTicket(pastSessionBookedTicket.getId(), testUser.getId()); // Book it

        // Create an AVAILABLE ticket for the future session
        futureSessionAvailableTicket = new Ticket();
        futureSessionAvailableTicket.setSessionId(futureSession.getId());
        futureSessionAvailableTicket.setZone("ZoneC");
        futureSessionAvailableTicket.setTargetDate(futureSession.getTargetDate());
        futureSessionAvailableTicket = ticketDao.create(futureSessionAvailableTicket);
    }

    @AfterEach
    void tearDown() {
        // Clean up database - order matters due to foreign keys
        ticketDao.deleteById(pastSessionAvailableTicket.getId());
        ticketDao.deleteById(pastSessionBookedTicket.getId());
        ticketDao.deleteById(futureSessionAvailableTicket.getId());
        sessionDao.deleteById(pastSession.getId());
        sessionDao.deleteById(futureSession.getId());
        userDao.deleteById(testUser.getId());
    }

    @Test
    void testExpireTicketsJob() {
        // Run the job
        job.run();

        // Assertions
        Ticket expiredTicket = ticketDao.findById(pastSessionAvailableTicket.getId()).orElseThrow();
        assertEquals(Constants.TicketStatus.EXPIRED, expiredTicket.getStatus(), "Available ticket in past session should be EXPIRED.");

        Ticket bookedTicket = ticketDao.findById(pastSessionBookedTicket.getId()).orElseThrow();
        assertEquals(Constants.TicketStatus.BOOKED, bookedTicket.getStatus(), "Booked ticket in past session should remain BOOKED.");

        Ticket futureTicket = ticketDao.findById(futureSessionAvailableTicket.getId()).orElseThrow();
        assertEquals(Constants.TicketStatus.AVAILABLE, futureTicket.getStatus(), "Available ticket in future session should remain AVAILABLE.");
    }
}

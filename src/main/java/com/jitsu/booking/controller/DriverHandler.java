package com.jitsu.booking.controller;

import com.jitsu.booking.controller.base.AbstractHttpHandler;
import com.jitsu.booking.controller.base.ResponseEntity;
import com.jitsu.booking.dao.BookingSessionDao;
import com.jitsu.booking.dao.TicketDao;
import com.jitsu.booking.dto.ClaimAssignmentRequest;
import com.jitsu.booking.exception.BadRequestException;
import com.jitsu.booking.exception.NotFoundException;
import com.jitsu.booking.model.BookingSession;
import com.jitsu.booking.model.Ticket;
import com.jitsu.booking.service.DriverService;
import com.jitsu.booking.util.Constants;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DriverHandler extends AbstractHttpHandler {
    private final DriverService driverService;
    private final TicketDao ticketDao;
    private final BookingSessionDao sessionDao;

    private static final Pattern TICKET_ACTION_PATTERN = Pattern.compile("/api/driver/tickets/(\\d+)/(book|unbook|claim|unclaim)");

    public DriverHandler(DriverService driverService, TicketDao ticketDao, BookingSessionDao sessionDao) {
        this.driverService = driverService;
        this.ticketDao = ticketDao;
        this.sessionDao = sessionDao;
    }

    @Override
    protected ResponseEntity<?> doGet(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        int driverId = (int) exchange.getAttribute(Constants.RequestAttributes.USER_ID);

        if ("/api/driver/tickets/available".equals(path)) {
            List<Ticket> tickets = ticketDao.findAllAvailable();
            return new ResponseEntity<>(tickets, 200);
        } else if ("/api/driver/tickets".equals(path)) {
            List<Ticket> tickets = ticketDao.findAllByDriverId(driverId);
            return new ResponseEntity<>(tickets, 200);
        } else if ("/api/driver/sessions/available".equals(path)) {
            // This is a simplified version. A real implementation might involve more complex logic.
            List<BookingSession> sessions = sessionDao.findAll(); // Assuming findAll gets active sessions.
            return new ResponseEntity<>(sessions, 200);
        }
        throw new NotFoundException("Endpoint not found");
    }

    @Override
    protected ResponseEntity<?> doPost(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        int driverId = (int) exchange.getAttribute(Constants.RequestAttributes.USER_ID);
        Matcher matcher = TICKET_ACTION_PATTERN.matcher(path);

        if (!matcher.matches()) {
            throw new NotFoundException("Endpoint not found or invalid");
        }

        int ticketId = Integer.parseInt(matcher.group(1));
        String action = matcher.group(2);

        switch (action) {
            case "book":
                Ticket bookedTicket = driverService.bookTicket(ticketId, driverId);
                return new ResponseEntity<>(bookedTicket, 200);
            case "unbook":
                driverService.unbookTicket(ticketId, driverId);
                return new ResponseEntity<>(null, 204);
            case "claim":
                ClaimAssignmentRequest request = parseRequestBody(exchange, ClaimAssignmentRequest.class);
                Ticket claimedTicket = driverService.claimAssignment(driverId, ticketId, request.getAssignmentId());
                return new ResponseEntity<>(claimedTicket, 200);
            case "unclaim":
                driverService.unclaimAssignment(driverId, ticketId);
                return new ResponseEntity<>(null, 204);
            default:
                throw new BadRequestException("Action not supported.");
        }
    }

    @Override
    protected ResponseEntity<?> doDelete(HttpExchange exchange) throws IOException {
        throw new NotFoundException("This endpoint does not support DELETE.");
    }
}

package com.jitsu.booking.controller;

import com.jitsu.booking.controller.base.AbstractHttpHandler;
import com.jitsu.booking.controller.base.ResponseEntity;
import com.jitsu.booking.dao.BookingSessionDao;
import com.jitsu.booking.dao.TicketDao;
import com.jitsu.booking.dto.AdminUpdateTicketRequest;
import com.jitsu.booking.dto.CreateBookingSessionRequest;
import com.jitsu.booking.dto.CreateTicketRequest;
import com.jitsu.booking.exception.NotFoundException;
import com.jitsu.booking.model.BookingSession;
import com.jitsu.booking.model.Ticket;
import com.jitsu.booking.service.AdminService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdminHandler extends AbstractHttpHandler {
    private final AdminService adminService;
    private final BookingSessionDao sessionDao;
    private final TicketDao ticketDao;

    // Define patterns for all dynamic routes
    private static final Pattern SESSIONS_WITH_ID_PATTERN = Pattern.compile("/api/admin/sessions/(\\d+)$");
    private static final Pattern TICKETS_IN_SESSION_PATTERN = Pattern.compile("/api/admin/sessions/(\\d+)/tickets$");
    private static final Pattern TICKET_ACTION_PATTERN = Pattern.compile("/api/admin/tickets/(\\d+)/(book|claim)$");
    private static final Pattern DELETE_TICKET_PATTERN = Pattern.compile("/api/admin/sessions/(\\d+)/tickets/(\\d+)$");


    public AdminHandler(AdminService adminService, BookingSessionDao sessionDao, TicketDao ticketDao) {
        this.adminService = adminService;
        this.sessionDao = sessionDao;
        this.ticketDao = ticketDao;
    }

    @Override
    protected ResponseEntity<?> doGet(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        Matcher ticketsInSessionMatcher = TICKETS_IN_SESSION_PATTERN.matcher(path);

        if ("/api/admin/sessions".equals(path)) {
            return handleListSessions(exchange);
        }

        if (ticketsInSessionMatcher.matches()) {
            int sessionId = Integer.parseInt(ticketsInSessionMatcher.group(1));
            return handleListTicketsInSession(exchange, sessionId);
        }
        
        throw new NotFoundException("Endpoint not found");
    }

    @Override
    protected ResponseEntity<?> doPost(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        Matcher ticketsInSessionMatcher = TICKETS_IN_SESSION_PATTERN.matcher(path);

        if ("/api/admin/sessions".equals(path)) {
            return handleCreateSession(exchange);
        }

        if (ticketsInSessionMatcher.matches()) {
            int sessionId = Integer.parseInt(ticketsInSessionMatcher.group(1));
            return handleCreateTicket(exchange, sessionId);
        }

        throw new NotFoundException("Endpoint not found");
    }

    @Override
    protected ResponseEntity<?> doPut(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        Matcher matcher = TICKET_ACTION_PATTERN.matcher(path);

        if (!matcher.matches()) {
            throw new NotFoundException("Endpoint not found");
        }

        int ticketId = Integer.parseInt(matcher.group(1));
        String action = matcher.group(2);

        AdminUpdateTicketRequest request = parseRequestBody(exchange, AdminUpdateTicketRequest.class);
        Integer userId = request.getUserId();
        Ticket updatedTicket;

        if ("claim".equals(action)) {
            updatedTicket = adminService.overrideTicketClaim(ticketId, userId);
        } else { // "book" action
            updatedTicket = adminService.overrideTicketBooking(ticketId, userId);
        }

        return new ResponseEntity<>(updatedTicket, 200);
    }

    @Override
    protected ResponseEntity<?> doDelete(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        Matcher sessionMatcher = SESSIONS_WITH_ID_PATTERN.matcher(path);
        Matcher ticketMatcher = DELETE_TICKET_PATTERN.matcher(path);

        if (sessionMatcher.matches()) {
            int sessionId = Integer.parseInt(sessionMatcher.group(1));
            return handleDeleteSession(exchange, sessionId);
        }

        if (ticketMatcher.matches()) {
            int ticketId = Integer.parseInt(ticketMatcher.group(2));
            ticketDao.deleteById(ticketId);
            return new ResponseEntity<>(null, 204);
        }

        throw new NotFoundException("Endpoint not found");
    }

    private ResponseEntity<?> handleDeleteSession(HttpExchange exchange, int sessionId) {
        sessionDao.deleteById(sessionId);
        return new ResponseEntity<>(null, 204);
    }

    private ResponseEntity<?> handleListTicketsInSession(HttpExchange exchange, int sessionId) {
        List<Ticket> tickets = ticketDao.findAllBySessionId(sessionId);
        return new ResponseEntity<>(tickets, 200);
    }

    private ResponseEntity<List<BookingSession>> handleListSessions(HttpExchange exchange) {
        List<BookingSession> sessions = sessionDao.findAll();
        return new ResponseEntity<>(sessions, 200);
    }

    private ResponseEntity<BookingSession> handleCreateSession(HttpExchange exchange) throws IOException {
        CreateBookingSessionRequest request = parseRequestBody(exchange, CreateBookingSessionRequest.class);
        BookingSession createdSession = adminService.createBookingSession(request);
        return new ResponseEntity<>(createdSession, 201);
    }

    private ResponseEntity<Ticket> handleCreateTicket(HttpExchange exchange, int sessionId) throws IOException {
        CreateTicketRequest request = parseRequestBody(exchange, CreateTicketRequest.class);
        Ticket createdTicket = adminService.createTicket(sessionId, request);
        return new ResponseEntity<>(createdTicket, 201);
    }
}
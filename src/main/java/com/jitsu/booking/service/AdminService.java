package com.jitsu.booking.service;

import com.jitsu.booking.dao.BookingSessionDao;
import com.jitsu.booking.dao.TicketDao;
import com.jitsu.booking.dto.CreateBookingSessionRequest;
import com.jitsu.booking.dto.CreateTicketRequest;
import com.jitsu.booking.exception.BadRequestException;
import com.jitsu.booking.exception.NotFoundException;
import com.jitsu.booking.model.BookingSession;
import com.jitsu.booking.model.Ticket;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class AdminService {
    private final BookingSessionDao sessionDao;
    private final TicketDao ticketDao;

    public AdminService(BookingSessionDao sessionDao, TicketDao ticketDao) {
        this.sessionDao = sessionDao;
        this.ticketDao = ticketDao;
    }

    public BookingSession createBookingSession(CreateBookingSessionRequest request) {
        BookingSession session = new BookingSession();
        session.setName(request.getName());
        session.setRegionCode(request.getRegionCode());
        session.setMaxTicketsPerDriver(request.getMaxTicketsPerDriver());

        try {
            session.setTargetDate(LocalDate.parse(request.getTargetDate()));
            session.setStartBookingTime(LocalDateTime.parse(request.getStartBookingTime()));
            session.setEndBookingTime(LocalDateTime.parse(request.getEndBookingTime()));
            session.setLatestCancellationTime(LocalDateTime.parse(request.getLatestCancellationTime()));
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Invalid date or timestamp format. Use YYYY-MM-DD for dates and ISO 8601 format (e.g., 2024-08-21T09:00:00) for timestamps.");
        }

        return sessionDao.create(session);
    }

    public Ticket createTicket(int sessionId, CreateTicketRequest request) {
        BookingSession session = sessionDao.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Booking session with id " + sessionId + " not found"));

        Ticket newTicket = new Ticket();
        newTicket.setSessionId(sessionId);
        newTicket.setTargetDate(session.getTargetDate()); // Inherit target date from session
        newTicket.setZone(request.getZone());

        return ticketDao.create(newTicket);
    }

    public Ticket overrideTicketBooking(int ticketId, Integer userId) {
        ticketDao.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket with id " + ticketId + " not found."));
        ticketDao.adminUpdateBooking(ticketId, userId);
        return ticketDao.findById(ticketId).orElse(null); // Re-fetch to get the updated state
    }

    public Ticket overrideTicketClaim(int ticketId, Integer userId) {
        ticketDao.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket with id " + ticketId + " not found."));
        ticketDao.adminUpdateClaim(ticketId, userId);
        return ticketDao.findById(ticketId).orElse(null);
    }
}

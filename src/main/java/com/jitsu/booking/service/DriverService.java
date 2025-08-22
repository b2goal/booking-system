package com.jitsu.booking.service;

import com.jitsu.booking.dao.AssignmentDao;
import com.jitsu.booking.dao.TicketDao;
import com.jitsu.booking.exception.BadRequestException;
import com.jitsu.booking.exception.ConflictException;
import com.jitsu.booking.exception.NotFoundException;
import com.jitsu.booking.model.Assignment;
import com.jitsu.booking.model.Ticket;

public class DriverService {
    private final TicketDao ticketDao;
    private final AssignmentDao assignmentDao;

    public DriverService(TicketDao ticketDao,  AssignmentDao assignmentDao) {
        this.ticketDao = ticketDao;
        this.assignmentDao = assignmentDao;
    }

    public Ticket bookTicket(int ticketId, int driverId) {
        ticketDao.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        int rowsAffected = ticketDao.driverBookTicket(ticketId, driverId);
        if (rowsAffected == 0) {
            throw new ConflictException("Ticket could not be booked. It might be unavailable or taken by another driver.");
        }
        return ticketDao.findById(ticketId).orElseThrow();
    }

    public void unbookTicket(int ticketId, int driverId) {
        Ticket ticket = ticketDao.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        if (ticket.getUserId() == null || !ticket.getUserId().equals(driverId)) {
            throw new BadRequestException("You can only unbook your own tickets.");
        }
        int rowsAffected = ticketDao.driverUnbookTicket(ticketId, driverId);
        if (rowsAffected == 0) {
            throw new BadRequestException("Ticket could not be unbooked.");
        }
    }

    public Ticket claimAssignment(int driverId, int ticketId, int assignmentId) {
        Ticket ticket = ticketDao.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        Assignment assignment = assignmentDao.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Assignment not found"));

        if (ticket.getUserId() == null || ticket.getUserId() != driverId) {
            throw new BadRequestException("Ticket is not booked by you.");
        }
        if (!ticket.getTargetDate().equals(assignment.getTargetDate()) || !ticket.getZone().equals(assignment.getZone())) {
            throw new BadRequestException("Ticket and Assignment zone or date do not match.");
        }

        int rowsAffected = ticketDao.driverClaimAssignment(ticketId, driverId, assignmentId);
        if (rowsAffected == 0) {
            throw new ConflictException("Assignment already claimed or ticket is not in a claimable state.");
        }
        return ticketDao.findById(ticketId).orElseThrow();
    }

    public void unclaimAssignment(int driverId, int ticketId) {
        Ticket ticket = ticketDao.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));

        if (ticket.getUserId() == null || ticket.getUserId() != driverId) {
            throw new BadRequestException("Ticket is not owned by you.");
        }

        int rowsAffected = ticketDao.driverUnclaimAssignment(ticketId, driverId);
        if (rowsAffected == 0) {
            throw new BadRequestException("Ticket cannot be unclaimed.");
        }
    }
}

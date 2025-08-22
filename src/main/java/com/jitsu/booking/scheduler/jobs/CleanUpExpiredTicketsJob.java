package com.jitsu.booking.scheduler.jobs;

import com.jitsu.booking.service.TicketService;

public class CleanUpExpiredTicketsJob implements Runnable {

    private final TicketService ticketService;

    public CleanUpExpiredTicketsJob(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Override
    public void run() {
        ticketService.expireTickets();
    }
}

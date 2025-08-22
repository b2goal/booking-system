package com.jitsu.booking.service;

import com.jitsu.booking.dao.TicketDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);
    private final TicketDao ticketDao;

    public TicketService(TicketDao ticketDao) {
        this.ticketDao = ticketDao;
    }

    public void expireTickets() {
        log.info("Running job to expire available tickets for past booking sessions...");
        int updatedRows = ticketDao.expireAvailableTickets();
        log.info("Job finished. Expired {} tickets.", updatedRows);
    }
}

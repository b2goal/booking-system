package com.jitsu.booking;

import com.jitsu.booking.auth.RoleFilter;
import com.jitsu.booking.controller.AdminHandler;
import com.jitsu.booking.controller.DriverHandler;
import com.jitsu.booking.controller.HealthCheckHandler;
import com.jitsu.booking.controller.LoginHandler;
import com.jitsu.booking.dao.AssignmentDao;
import com.jitsu.booking.dao.BookingSessionDao;
import com.jitsu.booking.dao.TicketDao;
import com.jitsu.booking.dao.UserDao;
import com.jitsu.booking.scheduler.CronScheduler;
import com.jitsu.booking.scheduler.jobs.CleanUpExpiredTicketsJob;
import com.jitsu.booking.service.AdminService;
import com.jitsu.booking.service.AuthService;
import com.jitsu.booking.service.DriverService;
import com.jitsu.booking.service.TicketService;
import com.jitsu.booking.util.Constants;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Set;
import java.util.concurrent.Executors;
import com.jitsu.booking.auth.AuthFilter;
import java.util.concurrent.TimeUnit;

public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = createServer(port);
        server.start();
        log.info("Booking API server started on port {}", port);
    }

    public static HttpServer createServer(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Dependencies
        UserDao userDao = new UserDao();
        BookingSessionDao sessionDao = new BookingSessionDao();
        TicketDao ticketDao = new TicketDao();
        AssignmentDao assignmentDao = new AssignmentDao();

        // Services
        AuthService authService = new AuthService(userDao);
        AdminService adminService = new AdminService(sessionDao, ticketDao);
        DriverService driverService = new DriverService(ticketDao, assignmentDao);

        // Handlers - public endpoints are configured directly
        server.createContext("/api/login", new LoginHandler(authService));
        server.createContext("/api/health", new HealthCheckHandler());

        // Secure contexts with filters
        HttpContext adminContext = server.createContext("/api/admin/", new AdminHandler(adminService, sessionDao, ticketDao));
        adminContext.getFilters().add(new AuthFilter());
        adminContext.getFilters().add(new RoleFilter(Set.of(Constants.AppRoles.ADMIN)));

        HttpContext driverContext = server.createContext("/api/driver/", new DriverHandler(driverService, ticketDao, sessionDao));
        driverContext.getFilters().add(new AuthFilter());
        driverContext.getFilters().add(new RoleFilter(Set.of(Constants.AppRoles.DRIVER)));


        server.setExecutor(Executors.newCachedThreadPool());
        
        // Schedule jobs
        scheduleJobs();

        return server;
    }

    private static void scheduleJobs() {
        TicketDao ticketDao = new TicketDao();
        TicketService ticketService = new TicketService(ticketDao);

        CronScheduler scheduler = CronScheduler.getInstance();
        scheduler.scheduleWithDelay(new CleanUpExpiredTicketsJob(ticketService), 1, 1, TimeUnit.MINUTES);
        
        Runtime.getRuntime().addShutdownHook(new Thread(scheduler::shutdown));
    }
}
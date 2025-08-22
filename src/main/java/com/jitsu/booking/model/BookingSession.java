package com.jitsu.booking.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingSession {
    private int id;
    private String name;
    private String regionCode;
    private LocalDate targetDate;
    private LocalDateTime startBookingTime;
    private LocalDateTime endBookingTime;
    private LocalDateTime latestCancellationTime;
    private int maxTicketsPerDriver;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String regionCode) { this.regionCode = regionCode; }
    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
    public LocalDateTime getStartBookingTime() { return startBookingTime; }
    public void setStartBookingTime(LocalDateTime startBookingTime) { this.startBookingTime = startBookingTime; }
    public LocalDateTime getEndBookingTime() { return endBookingTime; }
    public void setEndBookingTime(LocalDateTime endBookingTime) { this.endBookingTime = endBookingTime; }
    public LocalDateTime getLatestCancellationTime() { return latestCancellationTime; }
    public void setLatestCancellationTime(LocalDateTime latestCancellationTime) { this.latestCancellationTime = latestCancellationTime; }
    public int getMaxTicketsPerDriver() { return maxTicketsPerDriver; }
    public void setMaxTicketsPerDriver(int maxTicketsPerDriver) { this.maxTicketsPerDriver = maxTicketsPerDriver; }
}
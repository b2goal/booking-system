package com.jitsu.booking.dto;

public class CreateBookingSessionRequest {
    private String name;
    private String regionCode;
    private String targetDate;
    private String startBookingTime;
    private String endBookingTime;
    private String latestCancellationTime;
    private int maxTicketsPerDriver = 1;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public String getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(String targetDate) {
        this.targetDate = targetDate;
    }

    public String getStartBookingTime() {
        return startBookingTime;
    }

    public void setStartBookingTime(String startBookingTime) {
        this.startBookingTime = startBookingTime;
    }

    public String getEndBookingTime() {
        return endBookingTime;
    }

    public void setEndBookingTime(String endBookingTime) {
        this.endBookingTime = endBookingTime;
    }

    public String getLatestCancellationTime() {
        return latestCancellationTime;
    }

    public void setLatestCancellationTime(String latestCancellationTime) {
        this.latestCancellationTime = latestCancellationTime;
    }

    public int getMaxTicketsPerDriver() {
        return maxTicketsPerDriver;
    }

    public void setMaxTicketsPerDriver(int maxTicketsPerDriver) {
        this.maxTicketsPerDriver = maxTicketsPerDriver;
    }
}

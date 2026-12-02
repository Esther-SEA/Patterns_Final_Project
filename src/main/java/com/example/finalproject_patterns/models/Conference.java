package com.example.finalproject_patterns.models;

public class Conference {
    private int conferenceId;
    private String title;
    private int capacity;
    private String startDatetime;
    private String endDatetime;
    private String venue;
    private int seatsLeft;

    public Conference(int conferenceId, String title, int capacity, String startDatetime, String endDatetime, String venue, int seatsLeft) {
        this.conferenceId = conferenceId;
        this.title = title;
        this.capacity = capacity;
        this.startDatetime = startDatetime;
        this.endDatetime = endDatetime;
        this.venue = venue;
        this.seatsLeft = seatsLeft;
    }

    public Conference(String title, int capacity, String startDatetime, String endDatetime, String venue) {
        this(0, title, capacity, startDatetime, endDatetime, venue, capacity);
    }

    public int getConferenceId() {
        return conferenceId;
    }

    public String getTitle() {
        return title;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getStartDatetime() {
        return startDatetime;
    }

    public String getEndDatetime() {
        return endDatetime;
    }

    public String getVenue() {
        return venue;
    }

    public int getSeatsLeft() {
        return seatsLeft;
    }

    public void setSeatsLeft(int seatsLeft) {
        this.seatsLeft = seatsLeft;
    }
}


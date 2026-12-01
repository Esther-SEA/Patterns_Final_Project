package com.example.finalproject_patterns.models;

public class Registration {
    private int registrationId;
    private int accountId;
    private int conferenceId;
    private String status;
    private String registrationDate;
    private Integer waitlistPosition;

    public Registration(int registrationId, int accountId, int conferenceId, String status, String registrationDate, Integer waitlistPosition) {
        this.registrationId = registrationId;
        this.accountId = accountId;
        this.conferenceId = conferenceId;
        this.status = status;
        this.registrationDate = registrationDate;
        this.waitlistPosition = waitlistPosition;
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public int getAccountId() {
        return accountId;
    }

    public int getConferenceId() {
        return conferenceId;
    }

    public String getStatus() {
        return status;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public Integer getWaitlistPosition() {
        return waitlistPosition;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setWaitlistPosition(Integer waitlistPosition) {
        this.waitlistPosition = waitlistPosition;
    }
}


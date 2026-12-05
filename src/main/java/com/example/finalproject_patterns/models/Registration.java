package com.example.finalproject_patterns.models;

public class Registration {
    private int registrationId;
    private int accountId;
    private int conferenceId;
    private String status;
    private String registrationDate;
    private Integer waitlistPosition;

    private String participantName;
    private String conferenceName;

    public Registration(int registrationId, int accountId, int conferenceId, String status, String registrationDate, Integer waitlistPosition) {
        this(registrationId, accountId, conferenceId, status, registrationDate, waitlistPosition, null, null);
    }

    public Registration(int registrationId, int accountId, int conferenceId, String status, String registrationDate, Integer waitlistPosition, String participantName, String conferenceName) {
        this.registrationId = registrationId;
        this.accountId = accountId;
        this.conferenceId = conferenceId;
        this.status = status;
        this.registrationDate = registrationDate;
        this.waitlistPosition = waitlistPosition;
        this.participantName = participantName;
        this.conferenceName = conferenceName;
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

    public String getParticipantName() {
        return participantName;
    }

    public String getConferenceName() {
        return conferenceName;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setWaitlistPosition(Integer waitlistPosition) {
        this.waitlistPosition = waitlistPosition;
    }
}


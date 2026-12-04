package com.example.finalproject_patterns.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConferenceTest {

    private Conference conference;

    @BeforeEach
    void setUp() {
        conference = new Conference(
                5,
                "Java Patterns Summit",
                100,
                "2026-06-01 09:00",
                "2026-06-01 17:00",
                "Montreal Convention Centre",
                40
        );
    }

    @Test
    void getConferenceId() {
        assertEquals(5, conference.getConferenceId());
    }

    @Test
    void getTitle() {
        assertEquals("Java Patterns Summit", conference.getTitle());
    }

    @Test
    void getCapacity() {
        assertEquals(100, conference.getCapacity());
    }

    @Test
    void getStartDatetime() {
        assertEquals("2026-06-01 09:00", conference.getStartDatetime());
    }

    @Test
    void getEndDatetime() {
        assertEquals("2026-06-01 17:00", conference.getEndDatetime());
    }

    @Test
    void getVenue() {
        assertEquals("Montreal Convention Centre", conference.getVenue());
    }

    @Test
    void getSeatsLeft() {
        assertEquals(40, conference.getSeatsLeft());
    }

    @Test
    void setSeatsLeft() {
        conference.setSeatsLeft(25);
        assertEquals(25, conference.getSeatsLeft());

        conference.setSeatsLeft(0);
        assertEquals(0, conference.getSeatsLeft());
    }

    @Test
    void setSeatsLeftDoesNotChangeCapacity() {
        conference.setSeatsLeft(10);
        assertEquals(100, conference.getCapacity());
    }

    @Test
    void defaultConference() {
        Conference c = new Conference(
                "Workshop",
                50,
                "2026-07-10 10:00",
                "2026-07-10 12:00",
                "Room A"
        );

        assertEquals(0, c.getConferenceId());
        assertEquals("Workshop", c.getTitle());
        assertEquals(50, c.getCapacity());
        assertEquals("2026-07-10 10:00", c.getStartDatetime());
        assertEquals("2026-07-10 12:00", c.getEndDatetime());
        assertEquals("Room A", c.getVenue());
        assertEquals(50, c.getSeatsLeft());
    }
}
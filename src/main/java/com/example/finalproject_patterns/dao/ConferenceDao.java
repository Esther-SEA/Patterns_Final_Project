package com.example.finalproject_patterns.dao;
import com.example.finalproject_patterns.Database;

import java.sql.*;
import java.util.*;
import java.util.logging.Logger;

import com.example.finalproject_patterns.models.Conference;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class ConferenceDao {
    private static final Logger logger = Logger.getLogger(ConferenceDao.class.getName());

    public void createConference(String title, int capacity, String startDatetime, String endDatetime, String venue) throws SQLException {
        String sql = "INSERT INTO CONFERENCE " +
                "(title, capacity, start_datetime, end_datetime, venue) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setInt(2, capacity);
            stmt.setString(3, startDatetime);
            stmt.setString(4, endDatetime);
            stmt.setString(5, venue);

            stmt.executeUpdate();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error creating conference", e);
            throw e;
        }
    }

    public Conference getConference(int id) throws SQLException {

        String sql = "SELECT c.conference_id, c.title, c.capacity, " +
                "c.start_datetime, c.end_datetime, c.venue, " +
                "(c.capacity - COUNT(r.registration_id)) AS seats_left " +
                "FROM CONFERENCE c " +
                "LEFT JOIN REGISTRATION r " +
                "ON c.conference_id = r.conference_id " +
                "AND r.status = 'CONFIRMED' " +
                "WHERE c.conference_id = ? " +
                "GROUP BY c.conference_id";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return createConferenceFromResult(rs);
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting conference", e);
            throw e;
        }

        return null;
    }

    public List<Conference> getAllConferences() throws SQLException {

        List<Conference> conferences = new ArrayList<>();

        String sql = "SELECT c.conference_id, c.title, c.capacity, " +
                "c.start_datetime, c.end_datetime, c.venue, " +
                "(c.capacity - COUNT(r.registration_id)) AS seats_left " +
                "FROM CONFERENCE c " +
                "LEFT JOIN REGISTRATION r " +
                "ON c.conference_id = r.conference_id " +
                "AND r.status = 'CONFIRMED' " +
                "GROUP BY c.conference_id";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                conferences.add(createConferenceFromResult(rs));
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting conferences", e);
            throw e;
        }

        return conferences;
    }

    public void updateConference(int id, String title, int capacity,
                                 String startDatetime, String endDatetime,
                                 String venue) throws SQLException {

        String sql = "UPDATE CONFERENCE SET title = ?, capacity = ?, " +
                "start_datetime = ?, end_datetime = ?, venue = ? " +
                "WHERE conference_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setInt(2, capacity);
            stmt.setString(3, startDatetime);
            stmt.setString(4, endDatetime);
            stmt.setString(5, venue);
            stmt.setInt(6, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating conference", e);
            throw e;
        }
    }

    public void deleteConference(int id) throws SQLException {

        String sql = "DELETE FROM CONFERENCE WHERE conference_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error deleting conference", e);
            throw e;
        }
    }

    private Conference createConferenceFromResult(ResultSet rs)
            throws SQLException {

        return new Conference(
                rs.getInt("conference_id"),
                rs.getString("title"),
                rs.getInt("capacity"),
                rs.getString("start_datetime"),
                rs.getString("end_datetime"),
                rs.getString("venue"),
                rs.getInt("seats_left")
        );
    }
}

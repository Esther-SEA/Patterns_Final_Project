package com.example.finalproject_patterns.dao;
import java.sql.*;
import java.util.*;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.exception.ExceptionTranslator;
import com.example.finalproject_patterns.models.Conference;

public class ConferenceDao {

    private static final String SELECT =
            "SELECT c.conference_id, c.title, c.capacity, c.start_datetime, c.end_datetime, c.venue, " +
                    "MAX(0, c.capacity - COUNT(r.registration_id)) AS seats_left " +
                    "FROM CONFERENCE c " +
                    "LEFT JOIN REGISTRATION r " +
                    "ON r.conference_id = c.conference_id AND r.status = 'CONFIRMED' ";

    public Conference create(Connection conn, Conference conference) {
        String sql = "INSERT INTO CONFERENCE (title, capacity, start_datetime, end_datetime, venue) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, conference.getTitle());
            stmt.setInt(2, conference.getCapacity());
            stmt.setString(3, conference.getStartDatetime());
            stmt.setString(4, conference.getEndDatetime());
            stmt.setString(5, conference.getVenue());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(conn, keys.getInt(1))
                            .orElseThrow(() -> new DataAccessException("Inserted conference not found"));
                }
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("creating conference", e);
        }
        throw new DataAccessException("Conference was inserted but no id was returned");
    }

    public Optional<Conference> findById(Connection conn, int conferenceId) {
        String sql = SELECT + "WHERE c.conference_id = ? GROUP BY c.conference_id";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conferenceId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("finding conference by id", e);
        }
    }

    public List<Conference> findAll(Connection conn) {
        String sql = SELECT + "GROUP BY c.conference_id ORDER BY c.start_datetime";
        List<Conference> conferences = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                conferences.add(map(rs));
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("listing conferences", e);
        }
        return conferences;
    }

    public void update(Connection conn, Conference conference) {
        String sql = "UPDATE CONFERENCE SET title = ?, capacity = ?, " +
                "start_datetime = ?, end_datetime = ?, venue = ? WHERE conference_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, conference.getTitle());
            stmt.setInt(2, conference.getCapacity());
            stmt.setString(3, conference.getStartDatetime());
            stmt.setString(4, conference.getEndDatetime());
            stmt.setString(5, conference.getVenue());
            stmt.setInt(6, conference.getConferenceId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("updating conference", e);
        }
    }

    public void delete(Connection conn, int conferenceId) {
        String sql = "DELETE FROM CONFERENCE WHERE conference_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conferenceId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("deleting conference", e);
        }
    }

    private Conference map(ResultSet rs) throws SQLException {
        return new Conference(
                rs.getInt("conference_id"),
                rs.getString("title"),
                rs.getInt("capacity"),
                rs.getString("start_datetime"),
                rs.getString("end_datetime"),
                rs.getString("venue"),
                rs.getInt("seats_left"));
    }
}

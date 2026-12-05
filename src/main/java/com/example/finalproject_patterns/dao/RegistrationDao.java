package com.example.finalproject_patterns.dao;

import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.exception.ExceptionTranslator;
import com.example.finalproject_patterns.models.Registration;
import com.example.finalproject_patterns.models.RegistrationStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RegistrationDao {

    private static final String SELECT =
            "SELECT registration_id, account_id, conference_id, status, " +
                    "registration_date, waitlist_position FROM REGISTRATION ";

    public Registration insert(Connection conn, int accountId, int conferenceId,
                               RegistrationStatus status, Integer waitlistPosition) {
        String sql = "INSERT INTO REGISTRATION (account_id, conference_id, status, waitlist_position) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, accountId);
            stmt.setInt(2, conferenceId);
            stmt.setString(3, status.name());
            if (waitlistPosition == null) {
                stmt.setNull(4, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(4, waitlistPosition);
            }
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(conn, keys.getInt(1))
                            .orElseThrow(() -> new DataAccessException("Inserted registration not found"));
                }
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("inserting registration", e);
        }
        throw new DataAccessException("Registration was inserted but no id was returned");
    }

    public void promote(Connection conn, int registrationId) {
        String sql = "UPDATE REGISTRATION SET status = 'CONFIRMED', waitlist_position = NULL " +
                "WHERE registration_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, registrationId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("promoting registration", e);
        }
    }

    public void updateWaitlistPosition(Connection conn, int registrationId, int newPosition) {
        String sql = "UPDATE REGISTRATION SET waitlist_position = ? WHERE registration_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newPosition);
            stmt.setInt(2, registrationId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("updating waitlist position", e);
        }
    }

    public void renumberWaitlist(Connection conn, int conferenceId) {
        List<Registration> waitlist = findWaitlist(conn, conferenceId);
        for (int i = 0; i < waitlist.size(); i++) {
            Registration r = waitlist.get(i);
            int expected = i + 1;
            if (r.getWaitlistPosition() == null || r.getWaitlistPosition() != expected) {
                updateWaitlistPosition(conn, r.getRegistrationId(), expected);
            }
        }
    }

    public void delete(Connection conn, int registrationId) {
        String sql = "DELETE FROM REGISTRATION WHERE registration_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, registrationId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("deleting registration", e);
        }
    }

    public Optional<Registration> findById(Connection conn, int registrationId) {
        return findOne(conn, SELECT + "WHERE registration_id = ?", registrationId, null,
                "finding registration by id");
    }

    public Optional<Registration> find(Connection conn, int accountId, int conferenceId) {
        return findOne(conn, SELECT + "WHERE account_id = ? AND conference_id = ?", accountId, conferenceId,
                "finding registration");
    }

    public List<Registration> findAllWithDetails(Connection conn) {

        String sql =
                "SELECT r.registration_id, r.account_id, r.conference_id, " +
                        "r.status, r.registration_date, r.waitlist_position, " +
                        "p.full_name AS participant_name, " +
                        "c.title AS conference_name " +
                        "FROM REGISTRATION r " +
                        "JOIN PROFILE p ON p.account_id = r.account_id " +
                        "JOIN CONFERENCE c ON c.conference_id = r.conference_id " +
                        "ORDER BY c.title," +
                        "    CASE WHEN r.status = 'WAITLISTED' THEN 1 ELSE 0 END,\n" +
                        "    p.full_name";

        List<Registration> registrations = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                int position = rs.getInt("waitlist_position");

                Integer waitlistPosition =
                        rs.wasNull() ? null : position;

                Registration registration = new Registration(
                        rs.getInt("registration_id"),
                        rs.getInt("account_id"),
                        rs.getInt("conference_id"),
                        rs.getString("status"),
                        rs.getString("registration_date"),
                        waitlistPosition,
                        rs.getString("participant_name"),
                        rs.getString("conference_name")
                );

                registrations.add(registration);
            }

        } catch (SQLException e) {
            throw ExceptionTranslator.translate(
                    "listing registrations with details", e
            );
        }

        return registrations;
    }

    public List<Registration> findByAccount(Connection conn, int accountId) {
        return findMany(conn, SELECT + "WHERE account_id = ? ORDER BY status, conference_id",
                accountId, null, "listing registrations by account");
    }

    public List<Registration> findConfirmed(Connection conn, int conferenceId) {
        return findMany(conn,
                SELECT + "WHERE conference_id = ? AND status = 'CONFIRMED' ORDER BY registration_date, registration_id",
                conferenceId, null, "listing confirmed registrations");
    }

    public List<Registration> findWaitlist(Connection conn, int conferenceId) {
        return findMany(conn,
                SELECT + "WHERE conference_id = ? AND status = 'WAITLISTED' ORDER BY waitlist_position",
                conferenceId, null, "listing waitlist");
    }

    public int countConfirmed(Connection conn, int conferenceId) {
        String sql = "SELECT COUNT(*) FROM REGISTRATION WHERE conference_id = ? AND status = 'CONFIRMED'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conferenceId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("counting confirmed registrations", e);
        }
    }

    public Optional<Integer> getSeatsLeft(Connection conn, int conferenceId) {
        String sql = "SELECT c.capacity - " +
                "(SELECT COUNT(*) FROM REGISTRATION r " +
                " WHERE r.conference_id = c.conference_id AND r.status = 'CONFIRMED') AS seats_left " +
                "FROM CONFERENCE c WHERE c.conference_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conferenceId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(Math.max(0, rs.getInt("seats_left"))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("computing seats left", e);
        }
    }

    public int nextWaitlistPosition(Connection conn, int conferenceId) {
        String sql = "SELECT COALESCE(MAX(waitlist_position), 0) + 1 FROM REGISTRATION " +
                "WHERE conference_id = ? AND status = 'WAITLISTED'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conferenceId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("computing next waitlist position", e);
        }
    }

    public boolean hasScheduleConflict(Connection conn, int accountId, int conferenceId) {
        String sql = "SELECT 1 FROM REGISTRATION r " +
                "JOIN CONFERENCE other ON other.conference_id = r.conference_id " +
                "JOIN CONFERENCE target ON target.conference_id = ? " +
                "WHERE r.account_id = ? AND r.status = 'CONFIRMED' " +
                "AND other.conference_id <> target.conference_id " +
                "AND other.start_datetime < target.end_datetime " +
                "AND target.start_datetime < other.end_datetime " +
                "LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conferenceId);
            stmt.setInt(2, accountId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("checking schedule conflict", e);
        }
    }

    private Optional<Registration> findOne(Connection conn, String sql, Integer p1, Integer p2, String action) {
        List<Registration> rows = findMany(conn, sql, p1, p2, action);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    private List<Registration> findMany(Connection conn, String sql, Integer p1, Integer p2, String action) {
        List<Registration> rows = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (p1 != null) {
                stmt.setInt(1, p1);
            }
            if (p2 != null) {
                stmt.setInt(2, p2);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate(action, e);
        }
        return rows;
    }

    private Registration map(ResultSet rs) throws SQLException {
        int position = rs.getInt("waitlist_position");
        Integer waitlistPosition = rs.wasNull() ? null : position;
        return new Registration(
                rs.getInt("registration_id"),
                rs.getInt("account_id"),
                rs.getInt("conference_id"),
                rs.getString("status"),
                rs.getString("registration_date"),
                waitlistPosition);
    }
}
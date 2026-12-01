package com.example.finalproject_patterns.dao;

import com.example.finalproject_patterns.exception.ExceptionTranslator;
import com.example.finalproject_patterns.models.Credential;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class CredentialDao {

    private static final String SELECT =
            "SELECT account_id, email, password_hash FROM USER_CREDENTIALS ";

    public void create(Connection conn, int accountId, String email, String passwordHash) {
        String sql = "INSERT INTO USER_CREDENTIALS (account_id, email, password_hash) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            stmt.setString(2, email);
            stmt.setString(3, passwordHash);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("creating credentials", e);
        }
    }

    public Optional<Credential> findByEmail(Connection conn, String email) {
        return findOne(conn, SELECT + "WHERE email = ? COLLATE NOCASE", email, "finding credentials by email");
    }

    public Optional<Credential> findByAccountId(Connection conn, int accountId) {
        String sql = SELECT + "WHERE account_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("finding credentials by account", e);
        }
    }

    public boolean emailExists(Connection conn, String email) {
        return findByEmail(conn, email).isPresent();
    }

    public void updatePassword(Connection conn, int accountId, String newPasswordHash) {
        String sql = "UPDATE USER_CREDENTIALS SET password_hash = ? WHERE account_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newPasswordHash);
            stmt.setInt(2, accountId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("updating password", e);
        }
    }

    public void updateEmail(Connection conn, int accountId, String newEmail) {
        String sql = "UPDATE USER_CREDENTIALS SET email = ? WHERE account_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newEmail);
            stmt.setInt(2, accountId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("updating email", e);
        }
    }

    public void delete(Connection conn, int accountId) {
        String sql = "DELETE FROM USER_CREDENTIALS WHERE account_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("deleting credentials", e);
        }
    }

    private Optional<Credential> findOne(Connection conn, String sql, String param, String action) {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, param);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate(action, e);
        }
    }

    private Credential map(ResultSet rs) throws SQLException {
        return new Credential(
                rs.getInt("account_id"),
                rs.getString("email"),
                rs.getString("password_hash"));
    }
}
package com.example.finalproject_patterns.dao;

import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.exception.ExceptionTranslator;
import com.example.finalproject_patterns.models.Role;
import com.example.finalproject_patterns.models.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {

    private static final String SELECT_USER =
            "SELECT a.account_id, a.role, p.full_name, p.age, c.email " +
                    "FROM ACCOUNT a " +
                    "JOIN PROFILE p ON p.account_id = a.account_id " +
                    "LEFT JOIN USER_CREDENTIALS c ON c.account_id = a.account_id ";

    public int createAccount(Connection conn, Role role) {
        String sql = "INSERT INTO ACCOUNT (role) VALUES (?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, role.name());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("creating account", e);
        }
        throw new DataAccessException("Account was created but no id was returned");
    }

    public void createProfile(Connection conn, int accountId, String fullName, int age) {
        String sql = "INSERT INTO PROFILE (account_id, full_name, age) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            stmt.setString(2, fullName);
            stmt.setInt(3, age);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("creating profile", e);
        }
    }

    public Optional<User> findById(Connection conn, int accountId) {
        String sql = SELECT_USER + "WHERE a.account_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("finding user by id", e);
        }
    }

    public Optional<User> findByEmail(Connection conn, String email) {
        String sql = SELECT_USER + "WHERE c.email = ? COLLATE NOCASE";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("finding user by email", e);
        }
    }

    public List<User> findAll(Connection conn) {
        String sql = SELECT_USER + "ORDER BY p.full_name";
        List<User> users = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                users.add(map(rs));
            }
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("listing users", e);
        }
        return users;
    }

    public void updateProfile(Connection conn, int accountId, String fullName, int age) {
        String sql = "UPDATE PROFILE SET full_name = ?, age = ? WHERE account_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, fullName);
            stmt.setInt(2, age);
            stmt.setInt(3, accountId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("updating profile", e);
        }
    }

    public void delete(Connection conn, int accountId) {
        String sql = "DELETE FROM ACCOUNT WHERE account_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw ExceptionTranslator.translate("deleting account", e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("account_id"),
                rs.getString("full_name"),
                rs.getInt("age"),
                Role.valueOf(rs.getString("role")),
                rs.getString("email"));
    }
}
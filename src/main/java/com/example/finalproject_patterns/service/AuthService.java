package com.example.finalproject_patterns.service;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.dao.CredentialDao;
import com.example.finalproject_patterns.dao.UserDao;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.models.Credential;
import com.example.finalproject_patterns.models.Role;
import com.example.finalproject_patterns.models.User;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    /** Problems the user can fix (email taken, wrong password). The message is shown to the user. */
    public static class AuthException extends RuntimeException {
        public AuthException(String message) {
            super(message);
        }
    }

    private static final UserDao userDao = new UserDao();
    private static final CredentialDao credentialDao = new CredentialDao();

    /**
     * Creates ACCOUNT + PROFILE + USER_CREDENTIALS in one transaction,
     * then logs the new user in. If any step fails, nothing is saved.
     */
    public User signUp(String fullName, int age, String email, String password) {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (credentialDao.emailExists(conn, email)) {
                    throw new AuthException("An account with this email already exists.");
                }
                int accountId = userDao.createAccount(conn, Role.PARTICIPANT);
                userDao.createProfile(conn, accountId, fullName, age);
                credentialDao.create(conn, accountId, email.toLowerCase(), PasswordHasher.hash(password));
                conn.commit();

                User user = userDao.findById(conn, accountId)
                        .orElseThrow(() -> new DataAccessException("New account could not be read back"));
                CurrentSession.login(user);
                return user;
            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not create account: " + e.getMessage());
        }
    }

    /**
     * Checks email + password. On success, logs the user in and returns them.
     * On failure, throws AuthException("Wrong email or password.").
     */
    public static User login(String email, String password) {
        try (Connection conn = Database.getConnection()) {
            Optional<Credential> credential = credentialDao.findByEmail(conn, email);

            // You can't "unhash" a password: hash what was typed (with the saved salt) and compare.
            // Same message for unknown email and wrong password, so nobody can guess emails.
            if (credential.isEmpty()
                    || !PasswordHasher.verify(password, credential.get().getPasswordHash())) {
                throw new AuthException("Wrong email or password.");
            }

            User user = userDao.findById(conn, credential.get().getAccountId())
                    .orElseThrow(() -> new AuthException("This account no longer exists."));
            CurrentSession.login(user);
            return user;
        } catch (SQLException e) {
            throw new DataAccessException("Could not log in: " + e.getMessage());
        }
    }
}
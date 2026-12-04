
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

    public static class AuthException extends RuntimeException {
        private final String messageKey;

        public AuthException(String messageKey) {
            super(messageKey);
            this.messageKey = messageKey;
        }

        public String getMessageKey() {
            return messageKey;
        }
    }

    private static final UserDao userDao = new UserDao();
    private static final CredentialDao credentialDao = new CredentialDao();

    public static User signUp(
            String fullName,
            int age,
            String email,
            String password
    ) {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                if (credentialDao.emailExists(conn, email)) {
                    throw new AuthException("auth.emailExists");
                }

                int accountId = userDao.createAccount(
                        conn,
                        Role.PARTICIPANT
                );

                userDao.createProfile(
                        conn,
                        accountId,
                        fullName,
                        age
                );

                credentialDao.create(
                        conn,
                        accountId,
                        email.toLowerCase(),
                        PasswordHasher.hash(password)
                );

                conn.commit();

                User user = userDao.findById(conn, accountId)
                        .orElseThrow(() ->
                                new DataAccessException(
                                        "New account could not be read back"
                                )
                        );

                CurrentSession.login(user);

                return user;

            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not create account: " + e.getMessage()
            );
        }
    }

    public static User login(String email, String password) {

        try (Connection conn = Database.getConnection()) {

            Optional<Credential> credential =
                    credentialDao.findByEmail(conn, email);

            if (credential.isEmpty()
                    || !PasswordHasher.verify(
                    password,
                    credential.get().getPasswordHash()
            )) {

                throw new AuthException("auth.wrongCredentials");
            }

            User user = userDao.findById(
                    conn,
                    credential.get().getAccountId()
            ).orElseThrow(() ->
                    new AuthException("auth.accountMissing")
            );

            CurrentSession.login(user);

            return user;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not log in: " + e.getMessage()
            );
        }
    }
}

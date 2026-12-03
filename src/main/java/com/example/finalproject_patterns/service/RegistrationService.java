package com.example.finalproject_patterns.service;
import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.dao.ConferenceDao;
import com.example.finalproject_patterns.dao.RegistrationDao;
import com.example.finalproject_patterns.exception.ConstraintViolationException;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.exception.ServiceException;
import com.example.finalproject_patterns.models.Registration;
import com.example.finalproject_patterns.models.RegistrationStatus;
import com.example.finalproject_patterns.models.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public class RegistrationService {

    private static final ConferenceDao conferenceDao = new ConferenceDao();
    private static final RegistrationDao registrationDao = new RegistrationDao();

    public static Registration register(User user, int conferenceId) {

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                if (conferenceDao.findById(conn, conferenceId).isEmpty()) {
                    throw new ServiceException("error.conferenceNotFound");
                }

                if (registrationDao.find(conn, user.getAccountId(), conferenceId).isPresent()) {
                    throw new ServiceException("error.alreadyRegistered");
                }

                if (registrationDao.hasScheduleConflict(
                        conn, user.getAccountId(), conferenceId)) {
                    throw new ServiceException("error.scheduleConflict");
                }

                Optional<Integer> seats =
                        registrationDao.getSeatsLeft(conn, conferenceId);

                if (seats.isEmpty()) {
                    throw new ServiceException("error.conferenceNotFound");
                }

                Registration registration;

                if (seats.get() > 0) {
                    registration = registrationDao.insert(
                            conn, user.getAccountId(), conferenceId,
                            RegistrationStatus.CONFIRMED, null
                    );
                } else {
                    int position =
                            registrationDao.nextWaitlistPosition(conn, conferenceId);

                    registration = registrationDao.insert(
                            conn, user.getAccountId(), conferenceId,
                            RegistrationStatus.WAITLISTED, position
                    );
                }

                conn.commit();
                return registration;

            } catch (RuntimeException e) {
                rollback(conn, e);
                throw translate(e);
            }

        } catch (SQLException e) {
            throw new ServiceException("error.database");
        }
    }

    public void cancel(User user, int conferenceId) {

        if (user == null) {
            throw new ServiceException("error.invalidUser");
        }

        cancelRegistration(user.getAccountId(), conferenceId);
    }

    public void cancelAsAdmin(User admin, User participant, int conferenceId) {

        if (admin == null || !admin.isAdmin()) {
            throw new ServiceException("error.adminRequired");
        }

        if (participant == null) {
            throw new ServiceException("error.invalidUser");
        }

        cancelRegistration(participant.getAccountId(), conferenceId);
    }

    private void cancelRegistration(int accountId, int conferenceId) {

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Registration registration = registrationDao
                        .find(conn, accountId, conferenceId)
                        .orElseThrow(() ->
                                new ServiceException("error.registrationNotFound"));

                boolean wasConfirmed =
                        registration.getStatus().equals("CONFIRMED");

                registrationDao.delete(
                        conn, registration.getRegistrationId()
                );

                if (wasConfirmed) {
                    promoteNextPerson(conn, conferenceId);
                } else {
                    registrationDao.renumberWaitlist(conn, conferenceId);
                }

                conn.commit();

            } catch (RuntimeException e) {
                rollback(conn, e);
                throw translate(e);
            }

        } catch (SQLException e) {
            throw new ServiceException("error.database");
        }
    }

    private void promoteNextPerson(Connection conn, int conferenceId) {

        List<Registration> waiting =
                registrationDao.findWaitlist(conn, conferenceId);

        Deque<Registration> queue = new ArrayDeque<>(waiting);

        while (!queue.isEmpty()) {

            Registration candidate = queue.pollFirst();

            if (!registrationDao.hasScheduleConflict(
                    conn, candidate.getAccountId(), conferenceId)) {

                registrationDao.promote(
                        conn, candidate.getRegistrationId()
                );

                break;
            }
        }

        registrationDao.renumberWaitlist(conn, conferenceId);
    }

    private static void rollback(Connection conn, RuntimeException e) {
        try {
            conn.rollback();
        } catch (SQLException rollbackError) {
            e.addSuppressed(rollbackError);
        }
    }

    private static RuntimeException translate(RuntimeException e) {

        if (e instanceof ServiceException) {
            return e;
        }

        if (e instanceof ConstraintViolationException) {
            return new ServiceException("error.alreadyRegistered");
        }

        if (e instanceof DataAccessException) {
            return new ServiceException("error.database");
        }

        return e;
    }
}

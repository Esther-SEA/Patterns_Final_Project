PRAGMA foreign_keys = ON;

-- Login passwords for these sample users:
--   admin@example.com   Admin123!
--   alex@example.com    Password123!
--   sam@example.com     Password123!
--   jordan@example.com  Password123!

INSERT INTO ACCOUNT (account_id, role)
VALUES
    (1, 'ADMIN'),
    (2, 'PARTICIPANT'),
    (3, 'PARTICIPANT'),
    (4, 'PARTICIPANT');

INSERT INTO PROFILE (profile_id, account_id, full_name, age)
VALUES
    (1, 1, 'System Administrator', 35),
    (2, 2, 'Alex Martin', 22),
    (3, 3, 'Sam Taylor', 27),
    (4, 4, 'Jordan Smith', 24);

INSERT INTO USER_CREDENTIALS
(account_id, email, password_hash)
VALUES
    (1, 'admin@example.com',
     'pbkdf2_sha256$120000$aa66b5cb3536143fc467edde266b76a3$4b24cc5abd374813e4c23ad54bf60c58397245fe306beb0bc9a721a95793ee1a'),

    (2, 'alex@example.com',
     'pbkdf2_sha256$120000$f8c9154cd008d8b0e16f87d01324df7d$bd475148424f52b1b22141cc22c5be9928481e306c018e8221d8582a4434da51'),

    (3, 'sam@example.com',
     'pbkdf2_sha256$120000$27c795acbc2a7382ffe815f09ec475c5$acea88e925ba8a2a3286c14be08719c9176067faa9ee53800aab6cc5286cddf9'),

    (4, 'jordan@example.com',
     'pbkdf2_sha256$120000$d0aa38caba86d9196c24e18d8a29ad3d$5f1786d0e51bcf1d600a6422d8809e25ebb8a9da972884fb0f5880d5141daaf4');

INSERT INTO CONFERENCE
    (conference_id, title, capacity,
     start_datetime, end_datetime, venue)
VALUES
    (1, 'Technology and Innovation Summit',
     100, '2027-03-10 09:00:00',
     '2027-03-10 17:00:00',
     'Montreal Convention Centre'),

    (2, 'Cybersecurity and Data Protection',
     60, '2027-04-15 10:00:00',
     '2027-04-15 16:00:00',
     'Science Campus'),

    (3, 'Software Development Workshop',
     2, '2027-05-20 09:30:00',
     '2027-05-20 12:30:00',
     'Room 204');

INSERT INTO REGISTRATION
    (registration_id, account_id, conference_id,
     status, registration_date, waitlist_position)
VALUES
    (1, 2, 1, 'CONFIRMED',
     '2027-01-05 10:00:00', NULL),

    (2, 3, 1, 'CONFIRMED',
     '2027-01-06 11:30:00', NULL),

    (3, 2, 2, 'CONFIRMED',
     '2027-01-07 09:15:00', NULL),

    (4, 2, 3, 'CONFIRMED',
     '2027-01-08 14:00:00', NULL),

    (5, 3, 3, 'CONFIRMED',
     '2027-01-09 16:45:00', NULL),

    (6, 4, 3, 'WAITLISTED',
     '2027-01-10 08:20:00', 1);
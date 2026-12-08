-- Booking Service database schema (database: booking_service)
--
-- Follows the ERD (Gambar 3.7) and Tabel 3.10, plus the four booking_request_log
-- columns added on 17 Nov for the fairness test (not in the ERD yet).
--
-- Notes:
-- - Columns marked "no FK" point to data owned by another service (user_id), or must
--   accept invalid values so rejected requests can still be logged.
-- - booking_date and slot times are local office time (Asia/Jakarta).
-- - MyBatis-Plus: put @TableId(type = IdType.AUTO) on generated IDs (room_id,
--   booking_id, log_id). Otherwise MyBatis-Plus sends its own ID and PostgreSQL
--   rejects it, because the columns are GENERATED ALWAYS.

-- Run this first ONLY if the old tables (user_tier_cache, preemption_log, the old
-- bookings) are still in the database. It deletes all their data.
DROP TABLE IF EXISTS preemption_log, user_tier_cache, booking_request_log, bookings,
    urgent_case_assignees, urgent_case_cache, user_cache, slots, rooms,
    booking_settings CASCADE;


-- ---------- Tables ----------

CREATE TABLE rooms (
    room_id      INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, --basically AUTO INCREMENT
    name         VARCHAR(100) NOT NULL,
    capacity     INT NOT NULL CHECK (capacity > 0),
    is_active    BOOLEAN NOT NULL DEFAULT true     -- set by an admin, e.g. false while a room is renovated
);
-- No is_occupied column: whether a room is in use depends on the time, so it is
-- worked out from bookings + slots instead of being stored here.

-- Fixed 1-hour slots. slot_id is the slot number (1, 2, 3...). It is set by hand,
-- not generated, so the numbers are the same on every Neon branch.
CREATE TABLE slots (
    slot_id     INT PRIMARY KEY CHECK (slot_id > 0),
    start_time  TIME NOT NULL UNIQUE,
    end_time    TIME NOT NULL,
    CHECK (end_time > start_time)
);

-- Copy of User Service data, filled by the UserCreated and UserTierChanged events.
-- Conflicts are decided with this copy, never by calling User Service (KNF-03).
CREATE TABLE user_cache (
    user_id     UUID PRIMARY KEY,                       -- users.user_id in User Service, no FK
    tier        INT NOT NULL CHECK (tier IN (1, 2)),    -- 1 = normal, 2 = priority. Higher wins
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL
);

-- Incidents received through POST /webhooks/cases (upsert by case_id).
CREATE TABLE urgent_case_cache (
    case_id     VARCHAR(50) PRIMARY KEY,                -- ID from the incident system, e.g. INC-001
    source      VARCHAR(50),                            -- system that sent it, e.g. the simulator script
    priority    INT NOT NULL CHECK (priority BETWEEN 1 AND 3),  -- 1 = P1. A SMALLER number is MORE serious
    status      VARCHAR(10) NOT NULL CHECK (status IN ('ACTIVE', 'RESOLVED')),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Users assigned to each incident. Replaced on every webhook call:
-- delete this case's rows, then insert the new list.
CREATE TABLE urgent_case_assignees (
    case_id  VARCHAR(50) NOT NULL REFERENCES urgent_case_cache (case_id),
    user_id  UUID NOT NULL,                             -- no FK
    PRIMARY KEY (case_id, user_id)
);

-- One booking = one room + one date + one slot.
-- A displaced booking is not deleted: status becomes PREEMPTED, preempt_count + 1,
-- and preempted_by_booking_id points to the booking that took its place.
CREATE TABLE bookings (
    booking_id               INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    preempted_by_booking_id  INT REFERENCES bookings (booking_id),
    room_id                  INT NOT NULL REFERENCES rooms (room_id),
    case_id                  VARCHAR(50) REFERENCES urgent_case_cache (case_id),  -- empty if no incident was given
    user_id                  UUID NOT NULL,             -- no FK
    booking_date             DATE NOT NULL,
    slot_id                  INT NOT NULL REFERENCES slots (slot_id),
    attendee_count           INT NOT NULL CHECK (attendee_count > 0),
    is_urgent                BOOLEAN NOT NULL DEFAULT false,
    incident_priority        INT CHECK (incident_priority BETWEEN 1 AND 3),  -- saved at booking time, not re-read through case_id
    preempt_count            INT NOT NULL DEFAULT 0 CHECK (preempt_count >= 0),
    status                   VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
                             CHECK (status IN ('ACTIVE', 'PREEMPTED', 'CANCELLED')),  -- no COMPLETED: a past booking stays ACTIVE
    submitted_at             TIMESTAMPTZ NOT NULL       -- the `now` passed into the service. No DEFAULT now() on purpose
);

-- Used by the conflict check, the free-room search and the alternatives search.
-- Deliberately NOT unique: double booking is prevented by pg_advisory_xact_lock, and
-- the concurrency comparison run (lock removed) must be able to save two ACTIVE
-- bookings for the same room + date + slot.
CREATE INDEX idx_bookings_room_date_slot ON bookings (room_id, booking_date, slot_id);

-- One row per booking request with its result, rejections included (KF-19).
-- room_id, slot_id and case_id have no FK, so requests with invalid data can still be logged.
CREATE TABLE booking_request_log (
    log_id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    booking_id           INT REFERENCES bookings (booking_id),  -- empty for rejected requests
    user_id              UUID NOT NULL,                 -- no FK
    room_id              INT,                           -- no FK
    case_id              VARCHAR(50),                   -- no FK
    booking_date         DATE,
    slot_id              INT,                           -- no FK
    is_urgent            BOOLEAN NOT NULL DEFAULT false,
    result               VARCHAR(30) NOT NULL CHECK (result IN (
                             'ACCEPTED', 'URGENCY_WIN', 'TIER_WIN',
                             'REJECTED_INVALID_DATA', 'REJECTED_INVALID_INCIDENT',
                             'REJECTED_ROOM_AVAILABLE', 'REJECTED_GRACE_WINDOW',
                             'REJECTED_CAP', 'REJECTED_OCCUPANT_RETAINED')),
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- Added 17 Nov for the fairness SQL (not in the ERD yet)
    request_time         TIMESTAMPTZ NOT NULL,          -- the `now` used for the decision (X-Simulated-Time on the test branch)
    incident_priority    INT,
    tier                 INT,                           -- requester's tier at decision time
    occupant_booking_id  INT REFERENCES bookings (booking_id)  -- booking that held the slot, if there was one
);

-- Rule values (KNF-06). The service reads them, so changing a rule needs no code change.
CREATE TABLE booking_settings (
    setting_key    VARCHAR(50) PRIMARY KEY,
    setting_value  INT NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);


-- ---------- Seed data ----------

INSERT INTO booking_settings (setting_key, setting_value) VALUES
    ('grace_window_minutes', 60),
    ('preemption_cap',       1),
    ('slot_minutes',         60);

-- Office hours 08:00-17:00 = 9 slots. Change these if you use other hours.
INSERT INTO slots (slot_id, start_time, end_time) VALUES
    (1, '08:00', '09:00'),
    (2, '09:00', '10:00'),
    (3, '10:00', '11:00'),
    (4, '11:00', '12:00'),
    (5, '12:00', '13:00'),
    (6, '13:00', '14:00'),
    (7, '14:00', '15:00'),
    (8, '15:00', '16:00'),
    (9, '16:00', '17:00');

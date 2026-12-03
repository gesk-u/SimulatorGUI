-- =====================================================================
--  Dental Clinic Simulator: database schema
-- =====================================================================
--  Creates every table the simulator needs to save a run:
--    simulation_run        one row per run: settings from the Set up screen
--                          and the totals shown on the Results screen
--    service_time_param    the mean and variance of each service time
--    reason_result         how many patients finished, per visit reason
--    service_point_result  the service points table of the Results screen
--    patient               every patient of a run (optional detail)
--  and two views that work out the averages the Results screen shows.
--
--  Written for MariaDB 10.4+ (also runs on MySQL 8.0.16+).
--  Run it with:   mariadb -u root -p < docs/create-database.sql
--
--  WARNING: it drops the tables first, so it deletes all saved runs.
--  Times are simulated minutes, as everywhere in the simulator.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS dental_clinic_sim
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dental_clinic_sim;

-- Children first, so the foreign keys do not block the drops
DROP VIEW  IF EXISTS service_point_summary;
DROP VIEW  IF EXISTS run_summary;
DROP TABLE IF EXISTS patient;
DROP TABLE IF EXISTS service_point_result;
DROP TABLE IF EXISTS reason_result;
DROP TABLE IF EXISTS service_time_param;
DROP TABLE IF EXISTS simulation_run;


-- ---------------------------------------------------------------------
--  simulation_run
--  Inputs:  ISimulatorUI.getTime() and SimulationParams
--  Results: MyEngine.results() -> controller.showTimeStats(...)
-- ---------------------------------------------------------------------
CREATE TABLE simulation_run (
    run_id                INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    created_at            TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- settings (Set up screen)
    simulation_time       DOUBLE        NOT NULL COMMENT 'closing time: no new patients after it',
    arrival_mean          DOUBLE        NOT NULL COMMENT 'mean minutes between arrivals (Negexp)',
    prob_checkup          DOUBLE        NOT NULL COMMENT 'share of CHECKUP patients, 0..1',
    prob_tooth_pain       DOUBLE        NOT NULL COMMENT 'share of TOOTH_PAIN patients, 0..1; the rest are CLEANING',

    -- results (Results screen)
    arrived_count         INT UNSIGNED  NOT NULL DEFAULT 0,
    finished_count        INT UNSIGNED  NOT NULL DEFAULT 0,
    total_waiting_time    DOUBLE        NOT NULL DEFAULT 0 COMMENT 'sum over finished patients',
    total_time_in_clinic  DOUBLE        NOT NULL DEFAULT 0 COMMENT 'sum over finished patients',
    last_departure_time   DOUBLE        NOT NULL DEFAULT 0,
    total_time            DOUBLE        NOT NULL DEFAULT 0 COMMENT 'max(last_departure_time, simulation_time), base of utilization',

    PRIMARY KEY (run_id),
    CONSTRAINT chk_run_time        CHECK (simulation_time > 0),
    CONSTRAINT chk_run_arrival     CHECK (arrival_mean > 0),
    CONSTRAINT chk_run_probs       CHECK (prob_checkup >= 0 AND prob_tooth_pain >= 0
                                          AND prob_checkup + prob_tooth_pain <= 1),
    CONSTRAINT chk_run_finished    CHECK (finished_count <= arrived_count)
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
--  service_time_param
--  The five Normal distributions of SimulationParams (mean, variance).
--  CHECK_IN and PAYMENT both belong to the reception.
-- ---------------------------------------------------------------------
CREATE TABLE service_time_param (
    run_id    INT UNSIGNED  NOT NULL,
    stage     ENUM('CHECK_IN', 'PAYMENT', 'XRAY', 'HYGIENIST', 'DENTIST') NOT NULL,
    mean      DOUBLE        NOT NULL,
    variance  DOUBLE        NOT NULL,

    PRIMARY KEY (run_id, stage),
    CONSTRAINT fk_param_run FOREIGN KEY (run_id)
        REFERENCES simulation_run (run_id) ON DELETE CASCADE,
    CONSTRAINT chk_param_mean     CHECK (mean > 0),
    CONSTRAINT chk_param_variance CHECK (variance >= 0)
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
--  reason_result
--  controller.showReasons(checkUp, cleaning, pain): finished patients
--  per VisitReason.
-- ---------------------------------------------------------------------
CREATE TABLE reason_result (
    run_id          INT UNSIGNED  NOT NULL,
    reason          ENUM('CHECKUP', 'CLEANING', 'TOOTH_PAIN') NOT NULL,
    finished_count  INT UNSIGNED  NOT NULL DEFAULT 0,

    PRIMARY KEY (run_id, reason),
    CONSTRAINT fk_reason_run FOREIGN KEY (run_id)
        REFERENCES simulation_run (run_id) ON DELETE CASCADE
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
--  service_point_result
--  controller.showServicePointsTable(...): one row per ServicePoint.
--  Only the raw totals are stored; see service_point_summary for the
--  average wait and the utilization.
-- ---------------------------------------------------------------------
CREATE TABLE service_point_result (
    run_id              INT UNSIGNED  NOT NULL,
    service_point       ENUM('RECEPTION', 'XRAY', 'DENTIST', 'HYGIENIST') NOT NULL,
    name                VARCHAR(40)   NOT NULL COMMENT 'ServicePoint.getName(), e.g. X-ray room',
    served              INT UNSIGNED  NOT NULL DEFAULT 0,
    total_waiting_time  DOUBLE        NOT NULL DEFAULT 0,
    total_busy_time     DOUBLE        NOT NULL DEFAULT 0,
    max_queue_length    INT UNSIGNED  NOT NULL DEFAULT 0,

    PRIMARY KEY (run_id, service_point),
    CONSTRAINT fk_sp_run FOREIGN KEY (run_id)
        REFERENCES simulation_run (run_id) ON DELETE CASCADE
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
--  patient
--  Optional: one row per Customer, saved in MyEngine.leaveClinic(c).
--  removal_time is NULL for a patient still inside when the run stopped.
-- ---------------------------------------------------------------------
CREATE TABLE patient (
    run_id              INT UNSIGNED  NOT NULL,
    patient_no          INT UNSIGNED  NOT NULL COMMENT 'Customer.getId() within the run',
    reason              ENUM('CHECKUP', 'CLEANING', 'TOOTH_PAIN') NOT NULL,
    arrival_time        DOUBLE        NOT NULL,
    removal_time        DOUBLE        NULL,
    total_waiting_time  DOUBLE        NOT NULL DEFAULT 0,

    PRIMARY KEY (run_id, patient_no),
    KEY idx_patient_reason (run_id, reason),
    CONSTRAINT fk_patient_run FOREIGN KEY (run_id)
        REFERENCES simulation_run (run_id) ON DELETE CASCADE,
    CONSTRAINT chk_patient_times CHECK (removal_time IS NULL OR removal_time >= arrival_time)
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
--  Views: the numbers the Results screen shows, worked out in SQL
-- ---------------------------------------------------------------------
CREATE VIEW run_summary AS
SELECT
    r.run_id,
    r.created_at,
    r.simulation_time,
    r.arrived_count,
    r.finished_count,
    CASE WHEN r.finished_count > 0
         THEN r.total_waiting_time / r.finished_count ELSE 0 END   AS avg_waiting_time,
    CASE WHEN r.finished_count > 0
         THEN r.total_time_in_clinic / r.finished_count ELSE 0 END AS avg_time_in_clinic,
    r.last_departure_time
FROM simulation_run r;

CREATE VIEW service_point_summary AS
SELECT
    sp.run_id,
    sp.service_point,
    sp.name,
    sp.served,
    CASE WHEN sp.served > 0
         THEN sp.total_waiting_time / sp.served ELSE 0 END         AS avg_waiting_time,
    sp.max_queue_length,
    CASE WHEN r.total_time > 0
         THEN sp.total_busy_time / r.total_time ELSE 0 END         AS utilization
FROM service_point_result sp
JOIN simulation_run r ON r.run_id = sp.run_id;


-- ---------------------------------------------------------------------
--  A user for the app, so it does not log in as root.
--  Run this part as root. Change the password before you run it.
--  'localhost' works only when the Java app runs on the same VM as the
--  database; if it connects from another machine, use 'appuser'@'%'.
-- ---------------------------------------------------------------------
CREATE USER IF NOT EXISTS 'appuser'@'localhost' IDENTIFIED BY 'password';

-- read and write saved runs
GRANT SELECT, INSERT, UPDATE, DELETE ON dental_clinic_sim.* TO 'appuser'@'localhost';
-- change the schema (lets appuser run this script itself next time)
GRANT CREATE, DROP, ALTER, INDEX, REFERENCES, CREATE VIEW, SHOW VIEW
    ON dental_clinic_sim.* TO 'appuser'@'localhost';

FLUSH PRIVILEGES;

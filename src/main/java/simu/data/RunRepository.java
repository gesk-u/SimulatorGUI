package simu.data;

import java.sql.*;
import java.util.Map;

import io.github.cdimascio.dotenv.Dotenv;
import simu.model.ServicePoint;
import simu.model.ServicePointType;
import simu.model.SimulationParams;
import simu.model.VisitReason;


//If the VM is off, the simulator still works.
//It only prints one error line when it tries to save.
/** Saves a finished run into the MariaDB database dental_clinic_sim (in the VM). */
public class RunRepository {

    private static final Dotenv ENV = Dotenv.configure().ignoreIfMissing().load();
    private static final String URL = ENV.get("DB_URL");
    private static final String USER = ENV.get("DB_USER");
    private static final String PASSWORD = ENV.get("DB_PASSWORD");

    /** Saves everything in one transaction: all rows are saved, or none. */
    public void save(SimulationParams p, double simulationTime,
                     int arrived, int finished, double totalWaiting, double totalInClinic,
                     double lastDeparture, double totalTime,
                     Map<VisitReason, Integer> finishedByReason,
                     Map<ServicePointType, ServicePoint> servicePoints) {
        if (URL == null || USER == null || PASSWORD == null) {
            System.err.println("Database settings not found: create a .env file (see .env.example).");
            return;
        }
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            c.setAutoCommit(false);
            try {
                int runId = insertRun(c, p, simulationTime, arrived, finished,
                        totalWaiting, totalInClinic, lastDeparture, totalTime);
                insertParams(c, runId, p);
                insertReasons(c, runId, finishedByReason);
                insertServicePoints(c, runId, servicePoints);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            // the simulator keeps working without the database
            System.err.println("Could not save the run to the database: " + e.getMessage());
        }
    }

    private int insertRun(Connection c, SimulationParams p, double simulationTime,
                          int arrived, int finished, double totalWaiting, double totalInClinic,
                          double lastDeparture, double totalTime) throws SQLException {
        String sql = """
            INSERT INTO simulation_run (simulation_time, arrival_mean, prob_checkup, prob_tooth_pain,
                arrived_count, finished_count, total_waiting_time, total_time_in_clinic,
                last_departure_time, total_time)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDouble(1, simulationTime);
            ps.setDouble(2, p.arrivalMean());
            ps.setDouble(3, p.probCheckup());
            ps.setDouble(4, p.probToothPain());
            ps.setInt(5, arrived);
            ps.setInt(6, finished);
            ps.setDouble(7, totalWaiting);
            ps.setDouble(8, totalInClinic);
            ps.setDouble(9, lastDeparture);
            ps.setDouble(10, totalTime);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);   // the new run_id
            }
        }
    }

    private void insertParams(Connection c, int runId, SimulationParams p) throws SQLException {
        String sql = "INSERT INTO service_time_param (run_id, stage, mean, variance) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            addParam(ps, runId, "CHECK_IN",  p.checkIn());
            addParam(ps, runId, "PAYMENT",   p.payment());
            addParam(ps, runId, "XRAY",      p.xray());
            addParam(ps, runId, "HYGIENIST", p.hygienist());
            addParam(ps, runId, "DENTIST",   p.dentist());
            ps.executeBatch();
        }
    }

    private void addParam(PreparedStatement ps, int runId, String stage,
                          SimulationParams.Dist d) throws SQLException {
        ps.setInt(1, runId);
        ps.setString(2, stage);
        ps.setDouble(3, d.mean());
        ps.setDouble(4, d.variance());
        ps.addBatch();
    }

    private void insertReasons(Connection c, int runId,
                               Map<VisitReason, Integer> byReason) throws SQLException {
        String sql = "INSERT INTO reason_result (run_id, reason, finished_count) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (VisitReason r : VisitReason.values()) {
                ps.setInt(1, runId);
                ps.setString(2, r.name());
                ps.setInt(3, byReason.get(r));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertServicePoints(Connection c, int runId,
                                     Map<ServicePointType, ServicePoint> points) throws SQLException {
        String sql = """
            INSERT INTO service_point_result (run_id, service_point, name, served,
                total_waiting_time, total_busy_time, max_queue_length)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Map.Entry<ServicePointType, ServicePoint> e : points.entrySet()) {
                ServicePoint sp = e.getValue();
                ps.setInt(1, runId);
                ps.setString(2, e.getKey().name());
                ps.setString(3, sp.getName());
                ps.setInt(4, sp.getServed());
                ps.setDouble(5, sp.getTotalWaitingTime());
                ps.setDouble(6, sp.getTotalBusyTime());
                ps.setInt(7, sp.getMaxQueueLength());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
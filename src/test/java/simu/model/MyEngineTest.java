package simu.model;

import controller.IControllerMtoV;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import simu.framework.Trace;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyEngineTest {

    /** Ignores the live updates and keeps the final results, so the test can check them. */
    private static class RecordingController implements IControllerMtoV {
        int checkUp, cleaning, pain;
        int arrived = -1, finished = -1;
        boolean ended = false;

        @Override public void visualiseCustomer() { }
        @Override public void updateRoom(ServicePointType room, Patient inService, List<Patient> waiting,
                                         double busy, int served, double avgWait) { }
        @Override public void updateRunningProgressSection(double time, int arrived, int inside, int finished) { }
        @Override public void showServicePointsTable(List<ServicePoint> servicePoints, double totalTime) { }

        @Override public void showReasons(int checkUp, int cleaning, int pain) {
            this.checkUp = checkUp;
            this.cleaning = cleaning;
            this.pain = pain;
        }

        @Override public void showTimeStats(int arrivedCount, int finishedCount, double totalWaitingTime,
                                            double totalTimeInClinic, double lastDepartureTime, double closingTime) {
            this.arrived = arrivedCount;
            this.finished = finishedCount;
        }

        @Override public void simulationEnded() { ended = true; }
    }

    @BeforeEach
    void setUp() {
        Trace.setTraceLevel(Trace.Level.ERR);
    }

    /** Test 5: a full day of simulation gives consistent totals. */
    @Test
    void fullRunGivesConsistentTotals() {
        RecordingController controller = new RecordingController();
        MyEngine engine = new MyEngine(controller, SimulationParams.defaults());
        engine.setSimulationTime(480);   // one 8-hour day
        engine.setDelay(0);

        engine.run();                    // run on this thread, not start()

        assertTrue(controller.ended, "the engine should report that the run is over");
        assertTrue(controller.arrived > 0, "some patients should arrive in 8 hours");
        assertTrue(controller.finished <= controller.arrived,
                "finished " + controller.finished + " > arrived " + controller.arrived);
        assertEquals(controller.finished, controller.checkUp + controller.cleaning + controller.pain,
                "finished counts per visit reason should add up to the total finished");
    }
}

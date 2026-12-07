package simu.model;

import eduni.distributions.ContinuousGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import simu.framework.Clock;
import simu.framework.EventList;
import simu.framework.Trace;

import static org.junit.jupiter.api.Assertions.*;

class ServicePointTest {

    /** Always returns the same service time, so the results are predictable. */
    private static class FixedGenerator implements ContinuousGenerator {
        private final double value;
        FixedGenerator(double value) { this.value = value; }
        @Override public double sample() { return value; }
        @Override public void setSeed(long seed) { }
        @Override public long getSeed() { return 0; }
        @Override public void reseed() { }
    }

    private static final double DELTA = 1e-9;

    private EventList eventList;
    private ServicePoint dentist;

    @BeforeEach
    void setUp() {
        Trace.setTraceLevel(Trace.Level.ERR);
        Clock.getInstance().setClock(0);
        Customer.resetIds();
        eventList = new EventList();
        dentist = new ServicePoint("Dentist", new FixedGenerator(5.0), eventList, EventType.DEP_DENTIST);
    }

    /** Test 3: waiting time is measured from joining the queue to the start of service. */
    @Test
    void measuresWaitingTimeAndSchedulesDeparture() {
        Customer c = new Customer(VisitReason.CHECKUP);
        dentist.addQueue(c);                       // joins the queue at time 0

        Clock.getInstance().setClock(4);
        dentist.beginService();                    // service starts at time 4

        assertEquals(4.0, c.getTotalWaitingTime(), DELTA);
        assertEquals(4.0, dentist.getTotalWaitingTime(), DELTA);
        assertEquals(9.0, eventList.getNextTime(), DELTA, "departure = start 4 + service 5");
        assertEquals(EventType.DEP_DENTIST, eventList.remove().getType());
    }

    /** Test 4: utilization = busy time / total time. */
    @Test
    void utilizationIsBusyTimeOverTotalTime() {
        dentist.addQueue(new Customer(VisitReason.CHECKUP));
        dentist.addQueue(new Customer(VisitReason.CHECKUP));

        dentist.beginService();                    // first patient: 5 min
        dentist.removeQueue();
        dentist.beginService();                    // second patient: 5 min
        dentist.removeQueue();

        assertEquals(10.0, dentist.getTotalBusyTime(), DELTA);
        assertEquals(0.5, dentist.getUtilization(20), DELTA);
        assertEquals(2, dentist.getServed());
    }

    @Test
    void utilizationIsZeroWhenNoTimeHasPassed() {
        assertEquals(0.0, dentist.getUtilization(0), DELTA);
        assertEquals(0.0, dentist.getUtilization(-1), DELTA);
    }
}

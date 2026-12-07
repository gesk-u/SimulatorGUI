package simu.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import simu.framework.Clock;
import simu.framework.Trace;

import static org.junit.jupiter.api.Assertions.*;
import static simu.model.ServicePointType.*;

class CustomerTest {

    @BeforeEach
    void setUp() {
        Trace.setTraceLevel(Trace.Level.ERR);   // Trace.out crashes if no level is set
        Clock.getInstance().setClock(0);        // Clock is a singleton: reset it for every test
        Customer.resetIds();
    }

    /** Test 1: each visit reason gets the right route, and nextStop() walks it. */
    @Test
    void toothPainPatientFollowsTheirRouteThenLeaves() {
        Customer c = new Customer(VisitReason.TOOTH_PAIN);

        assertEquals(RECEPTION, c.getCurrentStop());
        assertEquals(XRAY, c.nextStop());
        assertEquals(DENTIST, c.nextStop());
        assertEquals(RECEPTION, c.nextStop());
        assertNull(c.nextStop(), "after the last stop the patient leaves the clinic");
    }

    @Test
    void everyVisitReasonHasTheRightRoute() {
        assertArrayEquals(new ServicePointType[]{RECEPTION, XRAY, DENTIST, RECEPTION},
                VisitReason.TOOTH_PAIN.getRoute());
        assertArrayEquals(new ServicePointType[]{RECEPTION, HYGIENIST, RECEPTION},
                VisitReason.CLEANING.getRoute());
        assertArrayEquals(new ServicePointType[]{RECEPTION, DENTIST, RECEPTION},
                VisitReason.CHECKUP.getRoute());
    }

    /** Test 2: isLastStop() is true only on the final reception visit (that's when payment time is used). */
    @Test
    void isLastStopOnlyOnTheFinalReceptionVisit() {
        Customer c = new Customer(VisitReason.CLEANING);   // RECEPTION, HYGIENIST, RECEPTION

        assertEquals(RECEPTION, c.getCurrentStop());
        assertFalse(c.isLastStop(), "first reception visit is check-in, not payment");

        c.nextStop();                                      // HYGIENIST
        assertFalse(c.isLastStop());

        assertEquals(RECEPTION, c.nextStop());
        assertTrue(c.isLastStop(), "final reception visit is payment");
    }
}

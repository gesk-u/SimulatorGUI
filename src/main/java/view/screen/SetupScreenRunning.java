package view.screen;

import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import simu.model.ServicePointType;
import simu.model.VisitReason;
import view.IVisualisation;
import view.clinic.ClinicPlanRunning;
import view.clinic.ToothIcon;
import view.frame.IllustratedFrame;
import view.sidebar.SidebarRunning;
import javafx.scene.layout.StackPane;
//import view.theme.Assets;
import view.theme.SmoothProgress;

/**
 * The whole Set up screen: the sidebar on the left, and on the right the heading,
 * a short text and the clinic plan. The layout is in /fxml/SetupScreenRunningStart.fxml;
 * this class loads it and wires it up.
 */
public class SetupScreenRunning extends BorderPane implements IVisualisation {
     private int arrivedCount = 0;

    // the last snapshot, so the frame can see what changed
    private int lastArrived = 0;
    private int lastFinished = 0;
    private final Map<ServicePointType, Integer> waitingByRoom = new EnumMap<>(ServicePointType.class);

      /** Called by the controller when a simulation starts: everything back to zero. */
    @Override
    public void clearDisplay() {
        arrivedCount = 0;
        clock.setText("0");
        arrived.setText("0");
        inside.setText("0");
        finished.setText("0");
        SmoothProgress.set(dayBar, 0);   // new run: jump back to the start, no animation
        // the rooms: empty seats, "No one waiting", 0% busy
        plan.showXray(0, 0, 0);      plan.showXraySeat(null);      plan.showXrayQueue(List.of());
        plan.showDentist(0, 0, 0);   plan.showDentistSeat(null);   plan.showDentistQueue(List.of());
        plan.showHygienist(0, 0, 0); plan.showHygienistSeat(null); plan.showHygienistQueue(List.of());
        plan.showReception(0, 0, 0); plan.showReceptionSeat(null); plan.showReceptionQueue(List.of());

        // the frame wakes up
        lastArrived = 0;
        lastFinished = 0;
        waitingByRoom.clear();
        frame.wake();
    }

    /**
     * Each snapshot: the moon hops when more patients arrived, coins fly when more finished.
     * Compares with the last snapshot, so the engine does not need to tell us.
     */
    public void followCounts(int arrived, int finished) {
        if (arrived > lastArrived) {
            frame.patientEntered();
        }
        if (finished > lastFinished) {
            frame.patientPaid();
        }
        lastArrived = arrived;
        lastFinished = finished;
    }

    /** A room's queue changed: the more patients wait in all rooms together, the faster the frame moves. */
    public void followQueue(ServicePointType room, int waiting) {
        waitingByRoom.put(room, waiting);
        int total = 0;
        for (int n : waitingByRoom.values()) {
            total += n;
        }
        frame.setWaiting(total);
    }

    /** The run is over: the frame slows down and stops, looking like before Start. */
    public void settleFrame() {
        frame.settle();
    }

    /** Called by the controller each time a patient arrives. */
    @Override
    public void newCustomer() {
        arrivedCount++;
        arrived.setText(String.valueOf(arrivedCount));
    }
    
    // filled in by FXMLLoader from the fx:id attributes in the FXML
    @FXML private SidebarRunning sidebar;
    @FXML private Label clock, clockOf, arrived, inside, finished;
    @FXML private IllustratedFrame frame;
    @FXML private ClinicPlanRunning plan;
    @FXML private ProgressBar dayBar;

    public SetupScreenRunning() {
        FXMLLoader loader = new FXMLLoader(SetupScreenRunning.class.getResource("/fxml/SetupScreenRunning.fxml"));
        loader.setRoot(this);       // <fx:root> becomes this BorderPane
        loader.setController(this); // @FXML fields above get filled in
        loader.setClassLoader(SetupScreenRunning.class.getClassLoader()); // find our own classes, also in Scene Builder
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load SetupScreenRunningStart.fxml", e);
        }
    }

    public void showDayProgress(ProgressBar dayBar, double time, double totalTime) {
        SmoothProgress.animateTo(dayBar, totalTime > 0 ? time / totalTime : 0);
    }

    public Label getClock() { return clock; }
    public Label getClockOf() { return clockOf; } 
    public Label getArrived(){ return arrived; }
    public Label getInside(){ return inside; }
    public Label getFinished(){ return finished; }
    public ProgressBar getDayBar(){ return dayBar; }
    public SidebarRunning getSidebar() { return sidebar; }
    public IllustratedFrame getFrame() { return frame; }
    public ClinicPlanRunning getPlan() { return plan; }
}

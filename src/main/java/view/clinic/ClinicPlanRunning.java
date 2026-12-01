package view.clinic;

import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import simu.model.VisitReason;
import view.theme.SmoothProgress;

/**
 * The clinic plan while the simulation runs: how busy every room is, and a seat for the patient in service.
 * The layout is in /fxml/ClinicPlanRunning.fxml.
 *
 * Put it into the frame when the simulation starts:  frame.setPlan(new ClinicPlanRunning());
 */
public class ClinicPlanRunning extends ClinicPlan {

    // filled in by FXMLLoader from the fx:id attributes
    @FXML private StackPane xraySeat, dentistSeat, hygienistSeat, receptionSeat;
    @FXML private Label xrayQueue, dentistQueue, hygienistQueue, receptionQueue;
    @FXML private Label xrayBusy, dentistBusy, hygienistBusy, receptionBusy;
    @FXML private ProgressBar xrayBar, dentistBar, hygienistBar, receptionBar;
    @FXML private Label xrayServed, dentistServed, hygienistServed, receptionServed;
    @FXML private Label xrayAvgWait, dentistAvgWait, hygienistAvgWait, receptionAvgWait;

    public ClinicPlanRunning() {
        loadFxml("/fxml/ClinicPlanRunning.fxml");
    }

    private static void show(Label busyLabel, ProgressBar bar, Label servedLabel, Label waitLabel,
                             double busy, int served, double avgWait) {
        busyLabel.setText(Math.round(busy * 100) + "% busy");
        SmoothProgress.animateTo(bar, busy);
        servedLabel.setText(served + " served");
        waitLabel.setText(Math.round(avgWait) + " min average wait");
    }


    // colour of each visit reason, the same as in the sidebar
    private static String toothColor(VisitReason reason) {
        switch (reason) {
            case TOOTH_PAIN: return "#D9614C";
            case CLEANING:   return "#9CC3CC";
            default:         return "#FFFDF3";   // CHECKUP
        }
    }

    /** Empty queue: "No one waiting". Otherwise one small tooth per waiting patient. */
    private static void showQueue(Label label, List<VisitReason> waiting) {
        if (waiting.isEmpty()) {
            label.setGraphic(null);
            label.setText("No one waiting");
            return;
        }
        HBox teeth = new HBox(4);                                   // 4px between teeth
        for (VisitReason r : waiting) {
            teeth.getChildren().add(new ToothIcon(toothColor(r), 0.6));
        }
        label.setText("");
        label.setGraphic(teeth);
    }

    private static void showSeat(StackPane seat, VisitReason inService) {
        if (inService == null) {
            seat.getChildren().clear();                                     // empty seat
        } else {
            seat.getChildren().setAll(new ToothIcon(toothColor(inService), 1.5));
        }
    }

    
    // busy: 0.0 – 1.0 (share of the time the room was in use), avgWait in minutes
    public void showXray(double busy, int served, double avgWait) {
        show(xrayBusy, xrayBar, xrayServed, xrayAvgWait, busy, served, avgWait);
    }
    public void showDentist(double busy, int served, double avgWait) {
        show(dentistBusy, dentistBar, dentistServed, dentistAvgWait, busy, served, avgWait);
    }
    public void showHygienist(double busy, int served, double avgWait) {
        show(hygienistBusy, hygienistBar, hygienistServed, hygienistAvgWait, busy, served, avgWait);
    }
    public void showReception(double busy, int served, double avgWait) {
        show(receptionBusy, receptionBar, receptionServed, receptionAvgWait, busy, served, avgWait);
    }
    public void showXraySeat(VisitReason inService)      { showSeat(xraySeat, inService); }
    public void showDentistSeat(VisitReason inService)   { showSeat(dentistSeat, inService); }
    public void showHygienistSeat(VisitReason inService) { showSeat(hygienistSeat, inService); }
    public void showReceptionSeat(VisitReason inService) { showSeat(receptionSeat, inService); }

    public void showXrayQueue(List<VisitReason> waiting)      { showQueue(xrayQueue, waiting); }
    public void showDentistQueue(List<VisitReason> waiting)   { showQueue(dentistQueue, waiting); }
    public void showHygienistQueue(List<VisitReason> waiting) { showQueue(hygienistQueue, waiting); }
    public void showReceptionQueue(List<VisitReason> waiting) { showQueue(receptionQueue, waiting); }

    // The seats: put the patient in service in, for example
    //   getDentistSeat().getChildren().setAll(new ToothIcon("#D9614C", 1));
    // and empty it with getDentistSeat().getChildren().clear();
    public StackPane getXraySeat() { return xraySeat; }
    public StackPane getDentistSeat() { return dentistSeat; }
    public StackPane getHygienistSeat() { return hygienistSeat; }
    public StackPane getReceptionSeat() { return receptionSeat; }
}

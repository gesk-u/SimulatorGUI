package view.clinic;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;

/**
 * The clinic plan while the simulation runs: how busy every room is, and a seat for the patient in service.
 * The layout is in /fxml/ClinicPlanRunning.fxml.
 *
 * Put it into the frame when the simulation starts:  frame.setPlan(new ClinicPlanRunning());
 */
public class ClinicPlanRunning extends ClinicPlan {

    // filled in by FXMLLoader from the fx:id attributes
    @FXML private StackPane xraySeat, dentistSeat, hygienistSeat, receptionSeat;
    @FXML private Label xrayBusy, dentistBusy, hygienistBusy, receptionBusy;
    @FXML private ProgressBar xrayBar, dentistBar, hygienistBar, receptionBar;
    @FXML private Label xrayServed, dentistServed, hygienistServed, receptionServed;
    @FXML private Label xrayAvgWait, dentistAvgWait, hygienistAvgWait, receptionAvgWait;

    public ClinicPlanRunning() {
        loadFxml("/fxml/ClinicPlanRunning.fxml");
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

    private static void show(Label busyLabel, ProgressBar bar, Label servedLabel, Label waitLabel,
                             double busy, int served, double avgWait) {
        busyLabel.setText(Math.round(busy * 100) + "% busy");
        bar.setProgress(busy);
        servedLabel.setText(served + " served");
        waitLabel.setText(Math.round(avgWait) + " min average wait");
    }

    // The seats: put the patient in service in, for example
    //   getDentistSeat().getChildren().setAll(new ToothIcon("#D9614C", 1));
    // and empty it with getDentistSeat().getChildren().clear();
    public StackPane getXraySeat() { return xraySeat; }
    public StackPane getDentistSeat() { return dentistSeat; }
    public StackPane getHygienistSeat() { return hygienistSeat; }
    public StackPane getReceptionSeat() { return receptionSeat; }
}

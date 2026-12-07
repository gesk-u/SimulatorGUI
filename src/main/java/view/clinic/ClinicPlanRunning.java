package view.clinic;

import java.util.List;

import java.util.ArrayList;
import java.util.Collections;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import simu.model.Patient;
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
    @FXML private HBox xrayQueue, dentistQueue, hygienistQueue, receptionQueue;

    /** How many teeth a queue shows; the rest become one "+N". */
    private static final int MAX_TEETH = 3;

    /** Size of a waiting tooth (big enough for its number on the crown) and of the tooth on a seat. */
    private static final double QUEUE_TOOTH_SCALE = 1.0;
    private static final double SEAT_TOOTH_SCALE = 1.5;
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

    /**
     * Empty queue: "No one waiting". Otherwise the first 3 waiting patients as teeth with their
     * patient number, first in line nearest the door, and one "+N" for everyone after them.
     * towardsLeft: the door is on the right (reception), so the line runs to the left: +N  c b a |door.
     */
    private static void showQueue(HBox queue, List<Patient> waiting, boolean towardsLeft) {
        if (waiting.isEmpty()) {
            queue.getChildren().setAll(new Label("No one waiting"));
            return;
        }
        List<Node> line = new ArrayList<>();
        int shown = Math.min(waiting.size(), MAX_TEETH);
        for (int i = 0; i < shown; i++) {
            line.add(numberedTooth(waiting.get(i), QUEUE_TOOTH_SCALE));
        }
        if (waiting.size() > MAX_TEETH) {
            Label more = new Label("+" + (waiting.size() - MAX_TEETH));
            more.getStyleClass().add("queue-more");
            line.add(more);
        }
        if (towardsLeft) {
            Collections.reverse(line);
        }
        queue.getChildren().setAll(line);
    }

    /**
     * One patient: a tooth in the colour of the visit reason, with the patient's number on its crown.
     * The same patient keeps the same number in every room, so you can follow them through the clinic.
     */
    private static Node numberedTooth(Patient patient, double scale) {
        String text = String.valueOf(patient.id());
        Label number = new Label(text);
        number.getStyleClass().add("tooth-number");
        if (scale > QUEUE_TOOTH_SCALE) {
            number.getStyleClass().add("tooth-number-seat");   // the bigger tooth on a seat
        }
        if (text.length() >= 3) {
            number.getStyleClass().add("tooth-number-long");   // 100 and up: a smaller font, so it stays on the crown
        }
        // the crown is the top part of the tooth, its middle about 10 px (times the scale) from the top:
        // centre the digits there, whatever the font size
        StackPane.setAlignment(number, Pos.TOP_CENTER);
        number.heightProperty().addListener((o, old, h) ->
                number.setTranslateY(10.3 * scale - h.doubleValue() / 2 - 1.3));

        StackPane tooth = new StackPane(new ToothIcon(toothColor(patient.reason()), scale), number);
        tooth.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);
        return tooth;
    }

    private static void showSeat(StackPane seat, Patient inService) {
        if (inService == null) {
            seat.getChildren().clear();                                     // empty seat
        } else {
            seat.getChildren().setAll(numberedTooth(inService, SEAT_TOOTH_SCALE));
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
    public void showXraySeat(Patient inService)      { showSeat(xraySeat, inService); }
    public void showDentistSeat(Patient inService)   { showSeat(dentistSeat, inService); }
    public void showHygienistSeat(Patient inService) { showSeat(hygienistSeat, inService); }
    public void showReceptionSeat(Patient inService) { showSeat(receptionSeat, inService); }

    public void showXrayQueue(List<Patient> waiting)      { showQueue(xrayQueue, waiting, false); }
    public void showDentistQueue(List<Patient> waiting)   { showQueue(dentistQueue, waiting, false); }
    public void showHygienistQueue(List<Patient> waiting) { showQueue(hygienistQueue, waiting, false); }
    public void showReceptionQueue(List<Patient> waiting) { showQueue(receptionQueue, waiting, true); }

    // The seats: put the patient in service in, for example
    //   getDentistSeat().getChildren().setAll(new ToothIcon("#D9614C", 1));
    // and empty it with getDentistSeat().getChildren().clear();
    public StackPane getXraySeat() { return xraySeat; }
    public StackPane getDentistSeat() { return dentistSeat; }
    public StackPane getHygienistSeat() { return hygienistSeat; }
    public StackPane getReceptionSeat() { return receptionSeat; }
}

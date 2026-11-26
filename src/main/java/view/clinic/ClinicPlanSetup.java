package view.clinic;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** The clinic plan on the Set up screen: every room gets its Mean and Variance fields. */
public class ClinicPlanSetup extends ClinicPlan {

    private final TextField xrayMean = new TextField();
    private final TextField xrayVariance = new TextField();
    private final TextField dentistMean = new TextField();
    private final TextField dentistVariance = new TextField();
    private final TextField hygienistMean = new TextField();
    private final TextField hygienistVariance = new TextField();
    private final TextField checkInMean = new TextField();
    private final TextField checkInVariance = new TextField();
    private final TextField paymentMean = new TextField();
    private final TextField paymentVariance = new TextField();

    public ClinicPlanSetup() {
        xray.getChildren().add(meanAndVariance(xrayMean, xrayVariance));
        dentist.getChildren().add(meanAndVariance(dentistMean, dentistVariance));
        hygienist.getChildren().add(meanAndVariance(hygienistMean, hygienistVariance));

        // Reception has two parts: Check-in and Payment
        reception.getChildren().add(new HBox(28,
                part("Check-in", checkInMean, checkInVariance),
                part("Payment", paymentMean, paymentVariance)));
    }

    private VBox part(String name, TextField mean, TextField variance) {
        Label label = new Label(name);
        label.getStyleClass().add("part-title");

        VBox part = new VBox(10, label, meanAndVariance(mean, variance));
        HBox.setHgrow(part, Priority.ALWAYS);
        return part;
    }

    /** Two fields next to each other, each with its label above it. */
    private HBox meanAndVariance(TextField mean, TextField variance) {
        return new HBox(12, labeledField("Mean", mean), labeledField("Variance", variance));
    }

    private VBox labeledField(String text, TextField field) {
        Label label = new Label(text);
        label.getStyleClass().add("room-label");

        VBox box = new VBox(6, label, field);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public TextField getXrayMean() { return xrayMean; }
    public TextField getXrayVariance() { return xrayVariance; }
    public TextField getDentistMean() { return dentistMean; }
    public TextField getDentistVariance() { return dentistVariance; }
    public TextField getHygienistMean() { return hygienistMean; }
    public TextField getHygienistVariance() { return hygienistVariance; }
    public TextField getCheckInMean() { return checkInMean; }
    public TextField getCheckInVariance() { return checkInVariance; }
    public TextField getPaymentMean() { return paymentMean; }
    public TextField getPaymentVariance() { return paymentVariance; }
}

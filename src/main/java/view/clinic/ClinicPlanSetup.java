package view.clinic;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

/**
 * The clinic plan on the Set up screen: every room gets its Mean and Variance fields.
 * The layout is in /fxml/ClinicPlanStart.fxml.
 */
public class ClinicPlanSetup extends ClinicPlan {

    // filled in by FXMLLoader from the fx:id attributes (no "= new TextField()" here,
    // or it would replace the fields from the FXML)
    @FXML private TextField xrayMean;
    @FXML private TextField xrayVariance;
    @FXML private TextField dentistMean;
    @FXML private TextField dentistVariance;
    @FXML private TextField hygienistMean;
    @FXML private TextField hygienistVariance;
    @FXML private TextField checkInMean;
    @FXML private TextField checkInVariance;
    @FXML private TextField paymentMean;
    @FXML private TextField paymentVariance;

    public ClinicPlanSetup() {
        loadFxml("/fxml/ClinicPlanStart.fxml");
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

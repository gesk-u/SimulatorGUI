package view.screen;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import view.clinic.ClinicPlanSetup;
import view.frame.IllustratedFrame;
import view.sidebar.Sidebar;

/**
 * The main part of the Set up screen: heading, short text and the clinic plan.
 * The layout is in /fxml/SetupScreen.fxml; this class loads it and wires it up.
 */
public class SetupScreen extends VBox {

    // filled in by FXMLLoader from the fx:id attributes in the FXML
    @FXML private Label title;
    @FXML private IllustratedFrame frame;
    @FXML private ClinicPlanSetup plan;

    public SetupScreen() {
        FXMLLoader loader = new FXMLLoader(SetupScreen.class.getResource("/fxml/SetupScreen.fxml"));
        loader.setRoot(this);       // <fx:root> becomes this VBox
        loader.setController(this); // @FXML fields above get filled in
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load SetupScreen.fxml", e);
        }
    }

    /** Called by FXMLLoader once all @FXML fields are set. */
    @FXML
    private void initialize() {
        title.setText(Sidebar.spaced(title.getText()));
    }

    public IllustratedFrame getFrame() {
        return frame;
    }

    public ClinicPlanSetup getPlan() {
        return plan;
    }
}

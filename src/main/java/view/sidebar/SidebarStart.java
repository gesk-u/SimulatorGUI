package view.sidebar;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;


/**
 * The sidebar of the Set up screen: the settings and the Start button.
 */
public class SidebarStart extends VBox {

    @FXML
    private TextField simuTime, simuDelay, simuArrivalInt, checkUp, toothPain;
    @FXML
    private Label cleaning, errorLabel;
    @FXML
    private Button startButton;

    public SidebarStart() {
        FXMLLoader loader = new FXMLLoader(SidebarStart.class.getResource("/fxml/SideBarStart.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        loader.setClassLoader(SidebarStart.class.getClassLoader()); // finds ToothIcon, also in Scene Builder
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load SideBarStart.fxml", e);
        }
    }

    public TextField getSimuTime() {
        return simuTime;
    }

    public TextField getSimuDelay() {
        return simuDelay;
    }

    public TextField getSimuArrivalInt() {
        return simuArrivalInt;
    }

    public TextField getCheckUp() {
        return checkUp;
    }

    public TextField getToothPain() {
        return toothPain;
    }

    public Label getCleaning() {
        return cleaning;
    }

    public Label getErrorLabel() { return errorLabel; }

    public Button getStartButton() {
        return startButton;
    }
}

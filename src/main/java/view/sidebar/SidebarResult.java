package view.sidebar;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class SidebarResult extends VBox{
    @FXML private Label simuTime, arrivalInt, checkUp, toothPain, cleaning;
    @FXML private Button settingsButton, runButton;

    public SidebarResult() {
        FXMLLoader loader = new FXMLLoader(SidebarResult.class.getResource("/fxml/SideBarResult.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        loader.setClassLoader(SidebarResult.class.getClassLoader()); // finds ToothIcon, also in Scene Builder
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load SidebarResult.fxml", e);
        }
    }

    public Label getSimuTime(){
        return simuTime;
    }

    public Label getArrivalInt(){
        return arrivalInt;
    }


    public Label getCheckUp() { return checkUp; }
    public Label getToothPain() { return toothPain; }
    public Label getCleaning() { return cleaning; }

    public Button getSettingsButton(){
        return settingsButton;
    }

    public Button getRunButton(){
        return runButton;
    }
}

package view.sidebar;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class SidebarRunning extends VBox{
    @FXML private Label simuTime, arrivalInt, delay;
    @FXML private Button slowButton, speedUpButton, skipButton;
    @FXML private Label checkUp, toothPain, cleaning;

    public SidebarRunning() {
        FXMLLoader loader = new FXMLLoader(SidebarRunning.class.getResource("/fxml/SideBarRunning.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        loader.setClassLoader(SidebarRunning.class.getClassLoader()); // finds ToothIcon, also in Scene Builder
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load SideBarRunning.fxml", e);
        }
    }

    public Label getSimuTime(){
        return simuTime;
    }

    public Label getArrivalInt(){
        return arrivalInt;
    }

    public Label getDelay(){
        return delay;
    }

    public Label getCheckUp(){
        return checkUp;
    }

    public Label getToothPain(){
        return toothPain;
    }

    public Label getCleaning(){
        return cleaning;
    }

    public Button getSlowButton(){
        return slowButton;
    }

    public Button getSpeedUpButton(){
        return speedUpButton;
    }
    public Button getSkipButton(){
        return skipButton;
    }
}

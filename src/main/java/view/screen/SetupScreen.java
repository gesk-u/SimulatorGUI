package view.screen;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import view.clinic.ClinicPlanSetup;
import view.frame.IllustratedFrame;
import view.sidebar.Sidebar;

/** The main part of the Set up screen: heading, short text and the clinic plan. */
public class SetupScreen extends VBox {

    private final ClinicPlanSetup plan = new ClinicPlanSetup();
    private final IllustratedFrame frame = new IllustratedFrame();

    public SetupScreen() {
        getStyleClass().add("screen");

        Label title = new Label(Sidebar.spaced("SET UP THE CLINIC"));
        title.getStyleClass().add("page-title");

        Label text = new Label("Service times are in minutes and follow a normal distribution. "
                + "Change them in the room they belong to.");
        text.getStyleClass().add("page-text");
        text.setWrapText(true);

        VBox heading = new VBox(4, title, text);
        heading.getStyleClass().add("page-heading");

        // the plan sits inside the illustrated frame, and the frame is centred
        frame.setPlan(plan);
        VBox frameBox = new VBox(frame);
        frameBox.setAlignment(Pos.TOP_CENTER);

        getChildren().addAll(heading, frameBox);
    }

    public IllustratedFrame getFrame() {
        return frame;
    }

    public ClinicPlanSetup getPlan() {
        return plan;
    }
}

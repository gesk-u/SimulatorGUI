package view.sidebar;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import view.clinic.ToothIcon;

/** The sidebar of the Set up screen: the settings and the Start button. */
public class SetupSidebar extends Sidebar {

    private final TextField simuTime = new TextField();
    private final TextField simuDelay = new TextField();
    private final TextField simuArrivalInt = new TextField();

    private final TextField checkUp = new TextField();
    private final TextField toothPain = new TextField();
    private final Label cleaning = new Label("35");

    private final Button startButton = new Button(spaced("START SIMULATION"));

    public SetupSidebar() {
        VBox fields = new VBox(10,
                labeledField("Simulation time (min)", simuTime),
                labeledField("Delay between events (ms)", simuDelay),
                labeledField("New patient every (min, average)", simuArrivalInt));

        startButton.getStyleClass().add("start-button");
        startButton.setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(
                fields,
                section("REASON FOR VISIT", reasonsGrid()),
                spacer(),
                startButton);
    }

    /** Tooth, name, field and % for each reason for visit. */
    private GridPane reasonsGrid() {
        checkUp.getStyleClass().add("percent-field");
        toothPain.getStyleClass().add("percent-field");
        cleaning.getStyleClass().add("percent-value");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        grid.addRow(0, new ToothIcon("#FFFDF3", 0.78), new Label("Check-up"), checkUp, new Label("%"));
        grid.addRow(1, new ToothIcon("#D9614C", 0.78), new Label("Tooth pain"), toothPain, new Label("%"));
        grid.addRow(2, new ToothIcon("#9CC3CC", 0.78), new Label("Cleaning\n(the rest)"), cleaning, new Label("%"));

        // the name column takes the free space, so the boxes line up on the right
        ColumnConstraints grow = new ColumnConstraints();
        grow.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(new ColumnConstraints(), grow);

        return grid;
    }

    /** A label with its field under it. */
    private static VBox labeledField(String text, TextField field) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return new VBox(2, label, field);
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

    public Button getStartButton() {
        return startButton;
    }
}

package view.clinic;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import view.clinic.ToothIcon;

public class Results extends VBox {
    @FXML private Label headline, lastPatient, avgWait, avgTimeInClinic;
    @FXML private StackPane creatureSlot;
    @FXML private GridPane reasonTable, servicePointTable;

    protected void loadFxml(String path) {
        FXMLLoader loader = new FXMLLoader(ClinicPlan.class.getResource(path));
        loader.setRoot(this);
        loader.setController(this);
        loader.setClassLoader(ClinicPlan.class.getClassLoader());
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load " + path, e);
        }
    }

    public Results(){
        loadFxml("/fxml/Results.fxml");
        setReasonTable(0, 0, 0);
    }

    public void setReasonTable(int checkUp, int cleaning, int pain) {
        Label checkUpLabel = new Label(String.valueOf(checkUp) + " check-up");
        Label cleaningLabel = new Label(String.valueOf(cleaning) + " cleaning");
        Label painLabel = new Label(String.valueOf(pain) + " tooth pain");

        reasonTable.getChildren().clear();

        reasonTable.addColumn(0, checkUpLabel, cleaningLabel, painLabel);
        reasonTable.add(addTeeth(checkUp, 0, "#FBF6E6"), 1, 0);
        reasonTable.add(addTeeth(cleaning, 0, "#9CC3CC"), 1, 1);
        reasonTable.add(addTeeth(pain, 0, "#D9614C"), 1, 2);

    }

    private FlowPane addTeeth(int count, int row, String color) {
        FlowPane teeth = new FlowPane(6, 6);
        for (int i = 1; i <= count; i++) {
             teeth.getChildren().add(new ToothIcon(color, 1.125));
        }
        return teeth;
    }









}

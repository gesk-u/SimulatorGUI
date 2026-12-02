package view.clinic;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import simu.model.ServicePoint;
import simu.model.ServicePointType;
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
        setServicePointsTable(java.util.Collections.emptyList(), 0);
        setTimeStats(0, 0, 0, 0, 0, 0);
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

    public void setServicePointsTable(List<ServicePoint> servicePointsValues, double totalTime) {
        servicePointTable.getChildren().removeIf(n -> {
            Integer r = GridPane.getRowIndex(n);
            return r != null && r > 0;
        });

        servicePointsValues.sort(Comparator.comparingDouble((ServicePoint p) -> p.getUtilization(totalTime)).reversed());

        DecimalFormat one = new DecimalFormat("#0.0");
        int row = 1;

        for (ServicePoint p : servicePointsValues) {
            double util = p.getUtilization(totalTime);

            Region line = new Region();
            line.getStyleClass().add("sp-row-line");
            servicePointTable.add(line, 0, row, 5, 1);

            ProgressBar bar = new ProgressBar(util);
            bar.getStyleClass().add("busy-bar");
            bar.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(bar, Priority.ALWAYS);
            Label pct = new Label(Math.round(util * 100) + "%");
            pct.getStyleClass().add("sp-busy-value");
            HBox busy = new HBox(8, bar, pct);
            busy.getStyleClass().addAll("sp-cell", "sp-busy");

            // exact columns: addRow would start after the line, which already fills columns 0-4
            servicePointTable.add(cell(p.getName(), "sp-name"), 0, row);
            servicePointTable.add(busy, 1, row);
            servicePointTable.add(cell(String.valueOf(p.getServed())), 2, row);
            servicePointTable.add(cell(one.format(p.getAverageWaitingTime()) + " min"), 3, row);
            servicePointTable.add(cell(String.valueOf(p.getMaxQueueLength())), 4, row);

            row++;
        }
    }

    private Label cell(String text, String... extraClasses) {
        Label l = new Label(text);
        l.getStyleClass().add("sp-cell");
        l.getStyleClass().addAll(extraClasses);
        l.setMinWidth(Region.USE_PREF_SIZE); // never shorten to "..."
        return l;
    }

    public void setTimeStats(int arrivedCount, int finishedCount, double totalWaitingTime,
                             double totalTimeInClinic, double lastDepartureTime, double closingTime) {
        DecimalFormat one = new DecimalFormat("#0.0");

        headline.setText(arrivedCount + " ARRIVED, " + finishedCount + " FINISHED");

        if (finishedCount == 0) {
            lastPatient.setText("No patient finished their visit.");
        } else {
            double overtime = lastDepartureTime - closingTime;
            lastPatient.setText("The last patient left at " + one.format(lastDepartureTime) + " min, "
                    + (overtime > 0
                        ? one.format(overtime) + " min after the clinic closed to new patients."
                        : "before the clinic closed to new patients."));
        }

        // no patients finished: show 0.0 instead of NaN (0 / 0)
        avgWait.setText(one.format(finishedCount > 0 ? totalWaitingTime / finishedCount : 0));
        avgTimeInClinic.setText(one.format(finishedCount > 0 ? totalTimeInClinic / finishedCount : 0));
    }
}

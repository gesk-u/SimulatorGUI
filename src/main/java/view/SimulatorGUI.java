package view;

import java.text.DecimalFormat;
import java.util.List;

import controller.Controller;
import controller.IControllerVtoM;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import simu.framework.Trace;
import simu.framework.Trace.Level;
import simu.model.ServicePointType;
import simu.model.VisitReason;
import javafx.geometry.Rectangle2D;

import view.sidebar.SidebarRunning;
import view.sidebar.SidebarStart;

import view.clinic.ClinicPlanRunning;

import view.screen.SetupScreen;
import view.screen.SetupScreenRunning;

import view.theme.Assets;


public class SimulatorGUI extends Application implements ISimulatorUI {

	// Controller object (UI needs)
	private IControllerVtoM controller;

	private SetupScreenRunning runningScreen; // implements IVisualisation
	private SetupScreen startScreen;

	// UI STart Components:
		// Start Side Bar
	private TextField startTime;
	private TextField startDelay;
	private TextField startArrivalInt;

	private TextField checkUp;
	private TextField toothPain;
	private Label cleaning;
	private Button startButton;

	// UI Running Components: read from runningScreen (getClock(), getDayBar(), ...)

	private Label results;
	


	@Override
	public void init() {
		Trace.setTraceLevel(Level.INFO);
		controller = new Controller(this);
	}

	@Override
	public void start(Stage primaryStage) {
		Assets.loadFonts();
		
		// UI creation
		try {
			primaryStage.setOnCloseRequest(t -> {
                Platform.exit();
                System.exit(0);
            });

			primaryStage.setTitle("Simulator");

			// The whole Set up screen (sidebar + scrolling main part) comes from SetupScreenStart.fxml
			startScreen = new SetupScreen();
			runningScreen = new SetupScreenRunning();

			SidebarRunning runningSidebar = runningScreen.getSidebar();
			runningSidebar.getSkipButton().setOnAction(e -> {
				controller.skipToEnd();
				runningSidebar.getDelay().setText("0");
			});

			// LEFT: the sidebar inside that screen
			SidebarStart startSidebar = startScreen.getSidebar();
			startTime = startSidebar.getSimuTime();
			startDelay = startSidebar.getSimuDelay();
			startArrivalInt = startSidebar.getSimuArrivalInt();
			checkUp = startSidebar.getCheckUp();
			toothPain = startSidebar.getToothPain();
			cleaning = startSidebar.getCleaning();
			startTime.textProperty().addListener((o, a, b) -> validate());
			startDelay.textProperty().addListener((o, a, b) -> validate());
			startArrivalInt.textProperty().addListener((o, a, b) -> validate());
			checkUp.textProperty().addListener((o, a, b) -> {
				validate();
				updateCleaning();
			});
			toothPain.textProperty().addListener((o, a, b) -> {
				validate();
				updateCleaning();
			});

			startButton = startSidebar.getStartButton();

			startButton.setOnAction(event -> {
				validate();
				if (startButton.isDisabled()) {
					return;
				}
				runningSidebar.getSkipButton().setDisable(false);
				controller.startSimulation();
				primaryStage.getScene().setRoot(runningScreen);
				runningScreen.getClockOf().setText("of " + new DecimalFormat("#0").format(getTime()) + " min");
			});

			Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
			double width  = Math.min(1284, bounds.getWidth());
			double height = Math.min(900,  bounds.getHeight());

			Scene scene = new Scene(startScreen, width, height);

			
	        primaryStage.setScene(scene);
	        primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	private void updateCleaning() {
		try {
			double rest = 100 - Double.parseDouble(checkUp.getText().trim())
							- Double.parseDouble(toothPain.getText().trim());
			cleaning.setText(rest >= 0 ? String.valueOf(Math.round(rest)) : "–");
		} catch (NumberFormatException e) {
			cleaning.setText("–");
		}
	}
	/* UI interface methods (controller calls) */
	@Override
	public double getTime(){
		return Double.parseDouble(startTime.getText());
	}

	@Override
	public long getDelay(){
		return Long.parseLong(startDelay.getText());
	}

	private void validate() {
		try {
			boolean ok = Double.parseDouble(startTime.getText().trim()) > 0
					&& Long.parseLong(startDelay.getText().trim()) >= 0
					&& Double.parseDouble(startArrivalInt.getText().trim()) > 0
					&& Double.parseDouble(checkUp.getText().trim())
					+ Double.parseDouble(toothPain.getText().trim()) <= 100;
			startButton.setDisable(!ok);
		} catch (NumberFormatException e) {
			startButton.setDisable(true);
    	}
	}

	public double getArrivalInterval() { return Double.parseDouble(startArrivalInt.getText().trim()); }

	public double getCheckUpShare()    { return Double.parseDouble(checkUp.getText().trim()) / 100; }

	public double getToothPainShare()  { return Double.parseDouble(toothPain.getText().trim()) / 100; }

	public double getCleaningShare()  { return Double.parseDouble(cleaning.getText().trim()) / 100; }


	@Override
	public void setEndingTime(double time) {
    	if (results != null) {
        	results.setText(new DecimalFormat("#0.00").format(time));
    	}
	}

	@Override
	public void updateRunningProgressSection(double time, int arrived, int inside, int finished) {
		runningScreen.getClock().setText(new DecimalFormat("#0").format(time));
		runningScreen.getArrived().setText(String.valueOf(arrived));
		runningScreen.getInside().setText(String.valueOf(inside));
		runningScreen.getFinished().setText(String.valueOf(finished));
		runningScreen.showDayProgress(runningScreen.getDayBar(), time, getTime());
	}

	@Override
	public void updateRoom(ServicePointType room, VisitReason inService, List<VisitReason> waiting,
                       double busy, int served, double avgWait) {
		ClinicPlanRunning plan = runningScreen.getPlan();
		switch (room) {
			case XRAY:
				plan.showXray(busy, served, avgWait);
				plan.showXraySeat(inService);
				plan.showXrayQueue(waiting);
				break;
			case DENTIST:
				plan.showDentist(busy, served, avgWait);
				plan.showDentistSeat(inService);
				plan.showDentistQueue(waiting);
				break;
			case HYGIENIST:
				plan.showHygienist(busy, served, avgWait);
				plan.showHygienistSeat(inService);
				plan.showHygienistQueue(waiting);
				break;
			case RECEPTION:
				plan.showReception(busy, served, avgWait);
				plan.showReceptionSeat(inService);
				plan.showReceptionQueue(waiting);
				break;
		}
	}		

	@Override
	public IVisualisation getVisualisation() {
		 return runningScreen;
	}

	/* JavaFX-application (UI) start-up */
	public static void main(String[] args) {
		launch(args);
	}
}

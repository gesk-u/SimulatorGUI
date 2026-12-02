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
import simu.model.SimulationParams;
import simu.model.VisitReason;
import javafx.geometry.Rectangle2D;

import view.clinic.ClinicPlanSetup;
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
	private Label errorLabel;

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

			runningSidebar.getSlowButton().setOnAction(e -> {
				controller.decreaseSpeed();
				runningSidebar.getDelay().setText(controller.getCurrentDelay() + " ms");
			});

			runningSidebar.getSpeedUpButton().setOnAction(e -> {
				controller.increaseSpeed();
				runningSidebar.getDelay().setText(controller.getCurrentDelay() + " ms");
			});

			runningSidebar.getSkipButton().setOnAction(e -> {
				controller.skipToEnd();
				runningSidebar.getDelay().setText("0 ms");
				runningSidebar.getSlowButton().setDisable(true);
				runningSidebar.getSpeedUpButton().setDisable(true);
				runningSidebar.getSkipButton().setDisable(true);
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
			errorLabel = startSidebar.getErrorLabel();

			ClinicPlanSetup plan = startScreen.getPlan();
			for (TextField f : List.of(
					plan.getCheckInMean(), plan.getCheckInVariance(),
					plan.getPaymentMean(), plan.getPaymentVariance(),
					plan.getXrayMean(), plan.getXrayVariance(),
					plan.getHygienistMean(), plan.getHygienistVariance(),
					plan.getDentistMean(), plan.getDentistVariance())) {
				f.textProperty().addListener((o, a, b) -> validate());
			}

			startButton.setOnAction(event -> {
				validate();
				if (startButton.isDisabled()) {
					return;
				}
				runningSidebar.getSlowButton().setDisable(false);
				runningSidebar.getSpeedUpButton().setDisable(false);
				runningSidebar.getSkipButton().setDisable(false);				controller.startSimulation();
				primaryStage.getScene().setRoot(runningScreen);
				runningScreen.getClockOf().setText("of " + new DecimalFormat("#0").format(getTime()) + " min");
				runningSidebar.getSimuTime().setText(new DecimalFormat("#0.##").format(getTime()) + " min");
				runningSidebar.getArrivalInt().setText(new DecimalFormat("#0.##").format(getArrivalInterval()) + " min");
				runningSidebar.getDelay().setText(getDelay() + " ms");

				double check = Double.parseDouble(checkUp.getText().trim());
				double pain  = Double.parseDouble(toothPain.getText().trim());
				DecimalFormat pct = new DecimalFormat("#0.##");
				runningSidebar.getCheckUp().setText(pct.format(check) + "%");
				runningSidebar.getToothPain().setText(pct.format(pain) + "%");
				runningSidebar.getCleaning().setText(pct.format(100 - check - pain) + "%");
			});

			Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
			double width  = Math.min(1284, bounds.getWidth());
			double height = Math.min(900,  bounds.getHeight());

			Scene scene = new Scene(startScreen, width, height);

			
	        primaryStage.setScene(scene);
			validate();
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

	@Override
	public SimulationParams getParams() {
		ClinicPlanSetup plan = startScreen.getPlan();
		return new SimulationParams(
				getArrivalInterval(),
				getCheckUpShare(),
				getToothPainShare(),
				dist(plan.getCheckInMean(), plan.getCheckInVariance()),
				dist(plan.getPaymentMean(), plan.getPaymentVariance()),
				dist(plan.getXrayMean(), plan.getXrayVariance()),
				dist(plan.getHygienistMean(), plan.getHygienistVariance()),
				dist(plan.getDentistMean(), plan.getDentistVariance()));
	}

	private static SimulationParams.Dist dist(TextField mean, TextField variance) {
		return new SimulationParams.Dist(
				Double.parseDouble(mean.getText().trim()),
				Double.parseDouble(variance.getText().trim()));
	}

	private void validate() {
		if (startButton == null || startScreen == null || errorLabel == null) return;
		String error = findError();
		startButton.setDisable(error != null);
		errorLabel.setText(error == null ? "" : error);
		errorLabel.setVisible(error != null);
		errorLabel.setManaged(error != null);
	}
	private String findError() {
		try {
			if (read(startTime) <= 0)
				return "Simulation time must be greater than 0.";
			if (Long.parseLong(startDelay.getText().trim()) < 0)
				return "Delay must be 0 or more.";
			if (read(startArrivalInt) <= 0)
				return "New patient interval must be greater than 0.";

			double check = read(checkUp);
			double pain = read(toothPain);
			if (check < 0 || pain < 0 || check + pain > 100)
				return "Check-up and tooth pain must be 0 or more, and 100% or less together.";

			ClinicPlanSetup plan = startScreen.getPlan();
			String error = roomError("Reception check-in", plan.getCheckInMean(), plan.getCheckInVariance());
			if (error == null) error = roomError("Reception payment", plan.getPaymentMean(), plan.getPaymentVariance());
			if (error == null) error = roomError("X-ray", plan.getXrayMean(), plan.getXrayVariance());
			if (error == null) error = roomError("Hygienist", plan.getHygienistMean(), plan.getHygienistVariance());
			if (error == null) error = roomError("Dentist", plan.getDentistMean(), plan.getDentistVariance());
			return error;

		} catch (NumberFormatException e) {
			return "Every field must be a number (Delay: a whole number).";
		}
	}

	private String roomError(String room, TextField mean, TextField variance) {
		if (read(mean) <= 0)
			return room + ": mean must be greater than 0.";
		if (read(variance) < 0)
			return room + ": variance must be 0 or more.";
		return null;
	}

	private double read(TextField field) {
		double x = Double.parseDouble(field.getText().trim());
		if (Double.isNaN(x) || Double.isInfinite(x)) {
			throw new NumberFormatException("not a finite number");
		}
		return x;
	}

	public double getArrivalInterval() { return Double.parseDouble(startArrivalInt.getText().trim()); }

	public double getCheckUpShare()    { return Double.parseDouble(checkUp.getText().trim()) / 100; }

	public double getToothPainShare()  { return Double.parseDouble(toothPain.getText().trim()) / 100; }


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

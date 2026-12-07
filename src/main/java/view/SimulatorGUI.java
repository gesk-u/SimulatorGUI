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
import simu.model.ServicePoint;
import simu.model.ServicePointType;
import simu.model.SimulationParams;
import simu.model.Patient;
import javafx.geometry.Rectangle2D;

import view.clinic.ClinicPlanSetup;
import view.sidebar.SidebarRunning;
import view.sidebar.SidebarStart;

import view.clinic.ClinicPlanRunning;
import view.sidebar.SidebarResult;

import view.screen.SetupScreen;
import view.screen.SetupScreenResults;
import view.screen.SetupScreenRunning;

import view.theme.Assets;


public class SimulatorGUI extends Application implements ISimulatorUI {

	// Controller object (UI needs)
	private IControllerVtoM controller;

	private SetupScreenRunning runningScreen; // implements IVisualisation
	private SetupScreen startScreen;
	private SetupScreenResults resultScreen;
	private Stage stage;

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
			stage = primaryStage;

			// The whole Set up screen (sidebar + scrolling main part) comes from SetupScreenStart.fxml
			startScreen = new SetupScreen();
			runningScreen = new SetupScreenRunning();
			resultScreen = new SetupScreenResults();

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

			startButton.setOnAction(event -> runSimulation());

			// Results screen: back to the settings, or the same settings once more
			SidebarResult resultSidebar = resultScreen.getSidebar();
			resultSidebar.getSettingsButton().setOnAction(e -> stage.getScene().setRoot(startScreen));
			resultSidebar.getRunButton().setOnAction(e -> runSimulation());

			Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
			double width  = Math.min(1284, bounds.getWidth());
			double height = Math.min(900, bounds.getHeight());

			Scene scene = new Scene(startScreen, width, height);

			
	        primaryStage.setScene(scene);
			validate();
	        primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	/** Starts a run with the settings on the Set up screen (Start and Run again). */
	private void runSimulation() {
		validate();
		if (startButton.isDisabled()) {
			return;
		}
		SidebarRunning runningSidebar = runningScreen.getSidebar();
		runningSidebar.getSlowButton().setDisable(false);
		runningSidebar.getSpeedUpButton().setDisable(false);
		runningSidebar.getSkipButton().setDisable(false);

		controller.startSimulation();
		stage.getScene().setRoot(runningScreen);

		DecimalFormat num = new DecimalFormat("#0.##");
		String time = num.format(getTime()) + " min";
		String interval = num.format(getArrivalInterval()) + " min";
		double check = Double.parseDouble(checkUp.getText().trim());
		double pain  = Double.parseDouble(toothPain.getText().trim());
		String checkText = num.format(check) + "%";
		String painText = num.format(pain) + "%";
		String cleaningText = num.format(100 - check - pain) + "%";

		runningScreen.getClockOf().setText("of " + new DecimalFormat("#0").format(getTime()) + " min");
		runningSidebar.getSimuTime().setText(time);
		runningSidebar.getArrivalInt().setText(interval);
		runningSidebar.getDelay().setText(getDelay() + " ms");
		runningSidebar.getCheckUp().setText(checkText);
		runningSidebar.getToothPain().setText(painText);
		runningSidebar.getCleaning().setText(cleaningText);

		// the Results sidebar shows the same settings
		SidebarResult resultSidebar = resultScreen.getSidebar();
		resultSidebar.getSimuTime().setText(time);
		resultSidebar.getArrivalInt().setText(interval);
		resultSidebar.getCheckUp().setText(checkText);
		resultSidebar.getToothPain().setText(painText);
		resultSidebar.getCleaning().setText(cleaningText);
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
	public void updateRunningProgressSection(double time, int arrived, int inside, int finished) {
		runningScreen.getClock().setText(new DecimalFormat("#0").format(time));
		runningScreen.getArrived().setText(String.valueOf(arrived));
		runningScreen.getInside().setText(String.valueOf(inside));
		runningScreen.getFinished().setText(String.valueOf(finished));
		runningScreen.showDayProgress(runningScreen.getDayBar(), time, getTime());
		runningScreen.followCounts(arrived, finished);
	}

	@Override
	public void updateRoom(ServicePointType room, Patient inService, List<Patient> waiting,
                       double busy, int served, double avgWait) {
		ClinicPlanRunning plan = runningScreen.getPlan();
		runningScreen.followQueue(room, waiting.size());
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

	@Override
	public void showReasons(int checkUp, int cleaning, int pain) {
    	resultScreen.getResults().setReasonTable(checkUp, cleaning, pain);
	}

	@Override
	public void showServicePointsTable(List<ServicePoint> servicePointsValues,  double totalTime) {
		resultScreen.getResults().setServicePointsTable(servicePointsValues, totalTime);
	}

	@Override
	public void showTimeStats(int arrivedCount, int finishedCount, double totalWaitingTime, double totalTimeInClinic, double lastDepartureTime, double closingTime) {
		resultScreen.getResults().setTimeStats(arrivedCount, finishedCount, totalWaitingTime, totalTimeInClinic, lastDepartureTime, closingTime);
	}

	/** Called when the run is over (also after Skip to the end). */
	@Override
	public void showResultsScreen() {
		runningScreen.settleFrame();
		stage.getScene().setRoot(resultScreen);
	}
}

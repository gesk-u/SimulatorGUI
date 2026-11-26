package view;

import java.text.DecimalFormat;

import controller.Controller;
import controller.IControllerVtoM;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import simu.framework.Trace;
import simu.framework.Trace.Level;
import view.clinic.ClinicPlanSetup;
import view.screen.SetupScreen;
import view.sidebar.SetupSidebar;
import view.sidebar.Sidebar;
import view.theme.Assets;


public class SimulatorGUI extends Application implements ISimulatorUI {

	// Controller object (UI needs)
	private IControllerVtoM controller;

	// UI Components:
	private TextField time;
	private TextField delay;
	private Label results;

	
	private Button sideButton;
	private Button slowButton;
	private Button speedUpButton;

	private IVisualisation display;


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

			// LEFT: sidebar
			SetupSidebar sidebar = new SetupSidebar();
			time = sidebar.getSimuTime();
			delay = sidebar.getSimuDelay();
			

			Button sideButton = sidebar.getStartButton();
			sideButton.setOnAction(event -> {
				controller.startSimulation();
				sideButton.setText(Sidebar.spaced("SEE THE RESULTS"));
				//TODO implement 1)final change 2)goes to results when clicked
			});

			//CENTER: main screen
			SetupScreen setupScreen = new SetupScreen();
			ClinicPlanSetup clinic = setupScreen.getPlan(); // the plan inside the frame

			// the frame is taller than many screens, so the main part can scroll
			ScrollPane center = new ScrollPane(setupScreen);
			center.setFitToWidth(true);


			// startButton = new Button();
			// startButton.setText("Start simulation");
			// startButton.setOnAction(event -> {
            //     controller.startSimulation();
            //     startButton.setDisable(true);
            // });

			// slowButton = new Button();
			// slowButton.setText("Slow down");
			// slowButton.setOnAction(e -> controller.decreaseSpeed());

			// speedUpButton = new Button();
			// speedUpButton.setText("Speed up");
			// speedUpButton.setOnAction(e -> controller.increaseSpeed());

			// timeLabel = new Label("Simulation time:");
			// timeLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
	        // time = new TextField("Give time");
	        // time.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
	        // time.setPrefWidth(150);

	        // delayLabel = new Label("Delay:");
			// delayLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
	        // delay = new TextField("Give delay");
	        // delay.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
	        // delay.setPrefWidth(150);
	                	        
	        // resultLabel = new Label("Total time:");
			// resultLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
	        // results = new Label();
	        // results.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
	        // results.setPrefWidth(150);

	        // HBox hBox = new HBox();
	        // hBox.setPadding(new Insets(15, 12, 15, 12)); // margins up, right, bottom, left
	        // hBox.setSpacing(10);   // node distance 10 pixel
	        
	        // GridPane grid = new GridPane();
	        // grid.setAlignment(Pos.CENTER);
	        // grid.setVgap(10);
	        // grid.setHgap(5);

	        // grid.add(timeLabel, 0, 0);   // column, row
	        // grid.add(time, 1, 0);
	        // grid.add(delayLabel, 0, 1);
	        // grid.add(delay, 1, 1);
	        // grid.add(resultLabel, 0, 2);
	        // grid.add(results, 1, 2);
	        // grid.add(startButton,0, 3);
	        // grid.add(speedUpButton, 0, 4);
	        // grid.add(slowButton, 1, 4);
	        
	        // display = new Visualisation2(400,200);
			// //display = new Visualisation2(400,200);

	        // // Fill the box:
	        // hBox.getChildren().addAll(grid, (Canvas) display);
	        
	        //Scene scene = new Scene(hBox);
			BorderPane root = new BorderPane();
			root.setLeft(sidebar);
			root.setCenter(center);
			Scene scene = new Scene(root, 1300, 800); // 300 sidebar + 964 frame + scroll bar
			
			scene.getStylesheets().add(
				Assets.class.getResource("/css/clinic.css").toExternalForm());
	        primaryStage.setScene(scene);
	        primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	/* UI interface methods (controller calls) */
	@Override
	public double getTime(){
		return Double.parseDouble(time.getText());
	}

	@Override
	public long getDelay(){
		return Long.parseLong(delay.getText());
	}

	@Override
	public void setEndingTime(double time) {
		 DecimalFormat formatter = new DecimalFormat("#0.00");
		 this.results.setText(formatter.format(time));
	}

	@Override
	public IVisualisation getVisualisation() {
		 return display;
	}

	/* JavaFX-application (UI) start-up */
	public static void main(String[] args) {
		launch(args);
	}
}

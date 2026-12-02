package controller;

import java.util.List;
import java.util.Map;

import javafx.application.Platform;
import simu.framework.IEngine;
import simu.model.MyEngine;
import simu.model.ServicePoint;
import simu.model.ServicePointType;
import simu.model.VisitReason;
import view.ISimulatorUI;
import simu.model.ServicePoint;
import simu.model.ServicePointType;
import java.util.Map;

public class Controller implements IControllerVtoM, IControllerMtoV {   // NEW
	private IEngine engine;
	private ISimulatorUI ui;
	
	public Controller(ISimulatorUI ui) {
		this.ui = ui;
	}

	/* Engine control: */
	@Override
	public void startSimulation() {
		engine = new MyEngine(this,  ui.getParams()); // new Engine thread is created for every simulation
		engine.setSimulationTime(ui.getTime());
		engine.setDelay(ui.getDelay());
		ui.getVisualisation().clearDisplay();
		((Thread) engine).start();
		//((Thread)engine).run(); // Never like this, why?
	}

	@Override
	public void decreaseSpeed() {
		if (engine == null) return;
		long d = engine.getDelay();
		engine.setDelay(Math.max(d + 1, (long)(d * 1.10)));
	}

	@Override
	public void increaseSpeed() {
		if (engine == null) return;
		engine.setDelay((long)(engine.getDelay() * 0.9));
	}

	@Override
	public long getCurrentDelay() {
		return engine == null ? 0 : engine.getDelay();
	}
	@Override
	public void skipToEnd() {
		if (engine == null) return;
		engine.setDelay(0);
	}

	/* Simulation results passing to the UI
	 * Because FX-UI updates come from engine thread, they need to be directed to the JavaFX thread
	 */

	@Override
	public void visualiseCustomer() {
		Platform.runLater(() -> ui.getVisualisation().newCustomer());
	}

	@Override
	public void updateRoom(ServicePointType room, VisitReason inService, List<VisitReason> waiting,
                       double busy, int served, double avgWait) {
    	Platform.runLater(() -> ui.updateRoom(room, inService, waiting, busy, served, avgWait));
	}

	@Override
	public void updateRunningProgressSection(double time, int arrived, int inside, int finished) {
		Platform.runLater(() -> ui.updateRunningProgressSection(time, arrived, inside, finished));
	}

	@Override
	public void showReasons(int checkUp, int cleaning, int pain){
		Platform.runLater(() -> ui.showReasons(checkUp, cleaning, pain));
	}

	@Override
	public void showServicePointsTable(List<ServicePoint> servicePointsValues,  double totalTime) {
		Platform.runLater(() -> ui.showServicePointsTable(servicePointsValues, totalTime));
	}

	@Override
	public void showTimeStats(int arrivedCount, int finishedCount, double totalWaitingTime, double totalTimeInClinic, double lastDepartureTime, double closingTime) {
		Platform.runLater(() -> ui.showTimeStats(arrivedCount, finishedCount, totalWaitingTime, totalTimeInClinic, lastDepartureTime, closingTime));
	}

	@Override
	public void simulationEnded() {
		// runLater keeps the order: the results above are filled in before the screen changes
		Platform.runLater(() -> ui.showResultsScreen());
	}
}

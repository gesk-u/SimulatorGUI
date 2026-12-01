package controller;

import java.util.List;

import javafx.application.Platform;
import simu.framework.IEngine;
import simu.model.MyEngine;
import simu.model.ServicePointType;
import simu.model.VisitReason;
import view.ISimulatorUI;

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
	public void decreaseSpeed() { // hidastetaan moottorisäiettä
		engine.setDelay((long)(engine.getDelay()*1.10));
	}

	@Override
	public void increaseSpeed() { // nopeutetaan moottorisäiettä
		engine.setDelay((long)(engine.getDelay()*0.9));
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
	public void showEndTime(double time) {
		Platform.runLater(()->ui.setEndingTime(time));
	}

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
}

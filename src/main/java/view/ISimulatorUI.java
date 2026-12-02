package view;

import java.util.List;

import simu.model.ServicePoint;
import simu.model.ServicePointType;
import simu.model.VisitReason;
import simu.model.SimulationParams;


public interface ISimulatorUI {
	// The Controller needs input which is passed to the Engine
	public double getTime();
	public long getDelay();
	
	// Controller gives Engine produced results to the UI
	public void updateRoom(ServicePointType room, VisitReason inService, List<VisitReason> waiting,
                       double busy, int served, double avgWait);
	public void updateRunningProgressSection(double time, int arrived, int inside, int finished);
	public void showReasons(int checkUp, int cleaning, int pain);
	public void showServicePointsTable(List<ServicePoint> servicePointsValues,  double totalTime);
	public void showTimeStats(int arrivedCount, int finishedCount, double totalWaitingTime, double totalTimeInClinic, double lastDepartureTime, double closingTime);
	public void showResultsScreen();
	
	
	// Controller requires
	public IVisualisation getVisualisation();
	public SimulationParams getParams();
}

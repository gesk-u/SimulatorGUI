package controller;

import java.util.List;
import java.util.Map;

import simu.model.ServicePoint;
import simu.model.ServicePointType;
import simu.model.VisitReason;

/* interface for the engine */
public interface IControllerMtoV {

	public void visualiseCustomer();

	void updateRoom(ServicePointType room, VisitReason inService, List<VisitReason> waiting,
                double busy, int served, double avgWait);
	void updateRunningProgressSection(double time, int arrived, int inside, int finished);

	void showReasons(int checkUp, int cleaning, int pain);

	void showServicePointsTable(List<ServicePoint> servicePointsValues,  double totalTime);

	void showTimeStats(int arrivedCount, int finishedCount, double totalWaitingTime, double totalTimeInClinic, double lastDepartureTime, double closingTime);

	/** The run is over and every result has been sent: the UI can show the Results screen. */
	void simulationEnded();

}



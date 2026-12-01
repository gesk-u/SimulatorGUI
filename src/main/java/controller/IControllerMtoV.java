package controller;

import java.util.List;

import simu.model.ServicePointType;
import simu.model.VisitReason;

/* interface for the engine */
public interface IControllerMtoV {
		public void showEndTime(double time);
		public void visualiseCustomer();

	void updateRoom(ServicePointType room, VisitReason inService, List<VisitReason> waiting,
                double busy, int served, double avgWait);
	void updateRunningProgressSection(double time, int arrived, int inside, int finished);

	void showReasons(int checkUp, int cleaning, int pain);

}



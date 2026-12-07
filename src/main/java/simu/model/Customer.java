package simu.model;

import simu.framework.*;

public class Customer {
	private double arrivalTime;
	private double removalTime;
	private int id;
	private static int i = 1;

	/**
	 * Create a unique customer
	 */
	private VisitReason reason;
	private ServicePointType[] route;
	private int step = 0;               //at which stop of the route
	private double queueStart;
	private double totalWaitingTime = 0;


	/** Patient numbers start again at 1 (called when a new run starts). */
	public static void resetIds() {
		i = 1;
	}

	public Customer(VisitReason reason) {
		id = i++;
		this.reason = reason;
		this.route = reason.getRoute();
		arrivalTime = Clock.getInstance().getClock();
		Trace.out(Trace.Level.INFO, "New customer #" + id + " arrived at  " + arrivalTime);
	}

	/**
	 * Give the time when customer has been removed (from the system to be simulated)
	 * @return Customer removal time
	 */
	public double getRemovalTime() {
		return removalTime;
	}

	/**
	 * Mark the time when the customer has been removed (from the system to be simulated)
	 * @param removalTime Customer removal time
	 */
	public void setRemovalTime(double removalTime) {
		this.removalTime = removalTime;
	}

	/**
	 * Give the time when the customer arrived to the system to be simulated
	 * @return Customer arrival time
	 */
	public double getArrivalTime() {
		return arrivalTime;
	}

	/**
	 * Mark the time when the customer arrived to the system to be simulated
	 * @param arrivalTime Customer arrival time
	 */
	public void setArrivalTime(double arrivalTime) {
		this.arrivalTime = arrivalTime;
	}

	/**
	 * Get the (unique) customer id
	 * @return Customer id
	 */
	public int getId() {
		return id;
	}


	//add specific methods for the patient to get the route, step, and reason

	public VisitReason getReason() {
		return reason;
	}

	public ServicePointType getCurrentStop() {
		return route[step];
	}

	public ServicePointType nextStop() {
		step++;
		if (step < route.length) {
			return route[step];
		} else {
			return null; // return null if patient leaves the clinic
		}
	}

	public boolean isLastStop() {
		return step == route.length - 1;
	}

	public double getQueueStart() {
		return queueStart;
	}

	public void setQueueStart(double queueStart) {
		this.queueStart = queueStart;
	}

	public double getTotalWaitingTime() {
		return totalWaitingTime;
	}

	public void addWaitingTime(double t) {
		totalWaitingTime += t;
	}

	public double getTimeSpent() {
		return removalTime - arrivalTime;  //total time spent in the system
	}

	/**
	 * Report the measured variables of the customer. In this case to the diagnostic output.
	 */
	public void reportResults() {
		Trace.out(Trace.Level.INFO, "\nCustomer " + id + " ready! ");
		Trace.out(Trace.Level.INFO, "Customer "   + id + " arrived: " + arrivalTime);
		Trace.out(Trace.Level.INFO,"Customer "    + id + " removed: " + removalTime);
		Trace.out(Trace.Level.INFO,"Customer "    + id + " stayed: "  + (removalTime - arrivalTime));
		Trace.out(Trace.Level.INFO,"Customer "    + id + " waited: "  + totalWaitingTime);
	}
}

package simu.model;

import eduni.distributions.ContinuousGenerator;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import simu.framework.*;

/**
 * Service Point implements the functionalities, calculations and reporting.
 *
 * TODO: This must be modified to actual implementation. Things to be added:
 *     - functionalities of the service point
 *     - measurement variables added
 *     - getters to obtain measurement values
 *
 * Service point has a queue where customers are waiting to be serviced.
 * Service point simulated the servicing time using the given random number generator which
 * generated the given event (customer serviced) for that time.
 *
 * Service point collects measurement parameters.
 */
public class ServicePoint {
	private LinkedList<Customer> queue = new LinkedList<>(); // Data Structure used
	private ContinuousGenerator generator;
	private ContinuousGenerator paymentGenerator;
	private EventList eventList;
	private EventType eventTypeScheduled;
	//Queuestrategy strategy; // option: ordering of the customer ???????
	private boolean reserved = false;
	private final String name;
	private int served = 0;
	private double totalWaitingTime = 0;
	private double totalBusyTime = 0;
	private int maxQueueLength = 0;

	/**
	 * Create the service point with a waiting queue.
	 *
	 * @param generator Random number generator for service time simulation
	 * @param eventList Simulator event list, needed for the insertion of service ready event
	 * @param type Event type for the service end event
	 */
	public ServicePoint(String name, ContinuousGenerator generator, EventList eventList, EventType type){
		this(name, generator, null, eventList, type);
	}

	public ServicePoint(String name, ContinuousGenerator generator, ContinuousGenerator paymentGenerator,
						EventList eventList, EventType type){
		this.name = name;
		this.eventList = eventList;
		this.generator = generator;
		this.paymentGenerator = paymentGenerator;
		this.eventTypeScheduled = type;
	}

	/**
	 * Add a customer to the service point queue.
	 *
	 * @param a Customer to be queued
	 */
	public void addQueue(Customer a) {	// The first customer of the queue is always in service
		a.setQueueStart(Clock.getInstance().getClock());
		queue.add(a);
		maxQueueLength = Math.max(maxQueueLength, queue.size() - 1);
	}

	/**
	 * Remove customer from the waiting queue.
	 * Here we calculate also the appropriate measurement values.
	 *
	 * @return Customer retrieved from the waiting queue
	 */
	public Customer removeQueue() {		// Remove serviced customer
		reserved = false;
		served++;
		return queue.poll();
	}

	/**
	 * Begins a new service, customer is on the queue during the service
	 *
	 * Inserts a new event to the event list when the service should be ready.
	 */
	public void beginService() {		// Begins a new service, customer is on the queue during the service
		Customer c = queue.peek();
		Trace.out(Trace.Level.INFO, "Starting a new service at " + name + " for the customer #" + c.getId());

		double wait = Clock.getInstance().getClock() - c.getQueueStart();
		c.addWaitingTime(wait);
		totalWaitingTime += wait;

		reserved = true;
		ContinuousGenerator g = (paymentGenerator != null && c.isLastStop()) ? paymentGenerator : generator;
		double sample = g.sample();
		if (Double.isNaN(sample) || Double.isInfinite(sample)) {
			throw new IllegalStateException("Invalid service time at " + name + ": " + sample
					+ " (check the distribution parameters and seed)");
		}
		double serviceTime = Math.max(0, sample);

		totalBusyTime += serviceTime;
		eventList.add(new Event(eventTypeScheduled, Clock.getInstance().getClock() + serviceTime));
	}

	/** The reason of the patient being served now, or null if the room is free. */
	public VisitReason getInServiceReason() {
    	return reserved && !queue.isEmpty() ? queue.getFirst().getReason() : null;
	}

	/** The reasons of the patients waiting in line, without the one being served. */
	public List<VisitReason> getWaitingReasons() {
		List<VisitReason> list = new ArrayList<>();
		for (int i = reserved ? 1 : 0; i < queue.size(); i++) {   // queue.get(0) is in service while reserved
			list.add(queue.get(i).getReason());
		}
		return list;
	}
	/**
	 * Check whether the service point is busy
	 *
	 * @return logical value indicating service state
	 */
	public boolean isReserved(){
		return reserved;
	}

	/**
	 * Check whether there is customers on the waiting queue
	 *
	 * @return logival value indicating queue status
	 */
	public boolean isOnQueue(){
		return !queue.isEmpty();
	}

	public String getName() { return name; }
	public int getServed() { return served; }
	public double getTotalBusyTime() { return totalBusyTime; }
	public double getTotalWaitingTime() { return totalWaitingTime; }
	public int getMaxQueueLength() { return maxQueueLength; }

	public double getAverageWaitingTime() {
		return served == 0 ? 0 : totalWaitingTime / served;
	}

	public double getUtilization(double totalTime) {
		return totalTime <= 0 ? 0 : totalBusyTime / totalTime;
	}
}

package simu.model;

import eduni.distributions.ContinuousGenerator;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import simu.framework.*;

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

	public void addQueue(Customer a) {	// The first customer of the queue is always in service
		a.setQueueStart(Clock.getInstance().getClock());
		queue.add(a);
		maxQueueLength = Math.max(maxQueueLength, queue.size() - 1);
	}

	public Customer removeQueue() {		// Remove serviced customer
		reserved = false;
		served++;
		return queue.poll();
	}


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

	public boolean isReserved(){
		return reserved;
	}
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

package simu.model;

import controller.IControllerMtoV;
import eduni.distributions.Negexp;
import eduni.distributions.Normal;
import simu.framework.*;
import simu.data.RunRepository;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import java.util.ArrayList;


public class MyEngine extends Engine {
	private ArrivalProcess arrivalProcess;
	private final Map<ServicePointType, ServicePoint> servicePoints = new EnumMap<>(ServicePointType.class);
	private final Random random = new Random();

	private final double probCheckup;
	private final double probToothPain;

	private int arrivedCount = 0;
	private int finishedCount = 0;
	private double totalTimeInClinic = 0;
	private double totalWaitingTime = 0;
	private double lastDepartureTime = 0;
	private final Map<VisitReason, Integer> finishedByReason = new EnumMap<>(VisitReason.class);
	private final SimulationParams params;
	private final RunRepository repository = new RunRepository();

	public MyEngine(IControllerMtoV controller, SimulationParams p) {
		super(controller);
		Customer.resetIds();   // every run starts again at patient 1
		this.params = p;
		this.probCheckup = p.probCheckup();
		this.probToothPain = p.probToothPain();

		servicePoints.put(ServicePointType.RECEPTION, new ServicePoint("Reception",
				new Normal(p.checkIn().mean(), p.checkIn().variance(), newSeed()),
				new Normal(p.payment().mean(), p.payment().variance(), newSeed()),
				eventList, EventType.DEP_RECEPTION));

		servicePoints.put(ServicePointType.XRAY, new ServicePoint("X-ray room",
				new Normal(p.xray().mean(), p.xray().variance(), newSeed()),
				eventList, EventType.DEP_XRAY));

		servicePoints.put(ServicePointType.HYGIENIST, new ServicePoint("Hygienist",
				new Normal(p.hygienist().mean(), p.hygienist().variance(), newSeed()),
				eventList, EventType.DEP_HYGIENIST));

		servicePoints.put(ServicePointType.DENTIST, new ServicePoint("Dentist",
				new Normal(p.dentist().mean(), p.dentist().variance(), newSeed()),
				eventList, EventType.DEP_DENTIST));

		arrivalProcess = new ArrivalProcess(
				new Negexp(p.arrivalMean(), newSeed()), eventList, EventType.ARRIVAL);

		for (VisitReason reason : VisitReason.values()) {
			finishedByReason.put(reason, 0);
		}
	}

	private long newSeed() {
		return 1 + Integer.toUnsignedLong(random.nextInt());
	}

	@Override
	protected void  initialization() {	// First arrival in the system
		arrivalProcess.generateNextEvent();
	}

	@Override
	protected void runEvent(Event t) {  // B phase events
		switch ((EventType) t.getType()) {
			case ARRIVAL:
				// If clinic is closed patient is nor allowed
				if (Clock.getInstance().getClock() >= getSimulationTime()) {
					break;
				}
				Customer c = new Customer(randomReason());
				arrivedCount++;
				servicePoints.get(ServicePointType.RECEPTION).addQueue(c);
				arrivalProcess.generateNextEvent();
				controller.visualiseCustomer();
				break;
			
			case DEP_RECEPTION: movePatient(ServicePointType.RECEPTION); break;
			case DEP_XRAY:      movePatient(ServicePointType.XRAY);      break;
			case DEP_HYGIENIST: movePatient(ServicePointType.HYGIENIST); break;
			case DEP_DENTIST:   movePatient(ServicePointType.DENTIST);   break;
		}
	}

	private void movePatient(ServicePointType from) {
		Customer c = servicePoints.get(from).removeQueue();
		ServicePointType next = c.nextStop();
		if (next != null) {
			servicePoints.get(next).addQueue(c);
		} else {
			leaveClinic(c);
		}
	}

	private void leaveClinic(Customer c) {
		double now = Clock.getInstance().getClock();
		c.setRemovalTime(now);
		c.reportResults();
		finishedCount++;
		totalTimeInClinic += c.getTimeSpent();
		totalWaitingTime += c.getTotalWaitingTime();
		lastDepartureTime = now;
		finishedByReason.merge(c.getReason(), 1, Integer::sum);
	}

	private VisitReason randomReason() {
		double x = random.nextDouble();
		if (x < probCheckup) return VisitReason.CHECKUP;
		if (x < probCheckup + probToothPain) return VisitReason.TOOTH_PAIN;
		return VisitReason.CLEANING;
	}

	@Override
	protected void tryCEvents() {
		for (ServicePoint p : servicePoints.values()) {
			if (!p.isReserved() && p.isOnQueue()) {
				p.beginService();
			}
		}

		// the rooms are settled for this moment: show them
		double now = Clock.getInstance().getClock();
		for (Map.Entry<ServicePointType, ServicePoint> e : servicePoints.entrySet()) {
			ServicePoint p = e.getValue();
			controller.updateRoom(e.getKey(),
					p.getInService(),                          // who sits on the seat (or null)
					p.getWaiting(),                            // who waits in the corridor
					Math.min(1.0, p.getUtilization(now)),      // busy 0.0–1.0
					p.getServed(),
					p.getAverageWaitingTime());
		}

		// the top of the Running screen: clock, counts and day bar (once per event)
		controller.updateRunningProgressSection(now,
												arrivedCount,
												arrivedCount - finishedCount,
												finishedCount);
	}

	@Override
	protected boolean simulate() {
		return !eventList.isEmpty();
	}

	
	@Override
	protected void results() {
		controller.showReasons(
			finishedByReason.get(VisitReason.CHECKUP),
			finishedByReason.get(VisitReason.CLEANING),
			finishedByReason.get(VisitReason.TOOTH_PAIN));

		// how long the clinic was open: until closing, or until the last patient left
		double totalTime = Math.max(lastDepartureTime, getSimulationTime());

		controller.showServicePointsTable(new ArrayList<>(servicePoints.values()), totalTime);

		controller.showTimeStats(arrivedCount, finishedCount, totalWaitingTime, totalTimeInClinic, lastDepartureTime, getSimulationTime());

		controller.simulationEnded();

		System.out.println("\n========== SIMULATION RESULTS ==========");
		System.out.printf("Clinic closed to new patients at: %.1f min%n", getSimulationTime());
		System.out.printf("Last patient left at:             %.1f min%n", lastDepartureTime);
		System.out.println("Patients arrived:                 " + arrivedCount);
		System.out.println("Throughput (patients finished):   " + finishedCount);

		for (VisitReason reason : VisitReason.values()) {
			System.out.printf("   %-18s %d%n", reason, finishedByReason.get(reason));
		}
		if (finishedCount > 0) {
			System.out.printf("Average waiting time per patient: %.1f min%n", totalWaitingTime / finishedCount);
			System.out.printf("Average time in the clinic:       %.1f min%n", totalTimeInClinic / finishedCount);
		}

		System.out.println("\nService point        services  avg wait  max queue  utilization");
		for (ServicePoint p : servicePoints.values()) {
			System.out.printf("%-20s %8d  %8.1f  %9d  %10.1f%%%n",
					p.getName(), p.getServed(), p.getAverageWaitingTime(),
					p.getMaxQueueLength(), p.getUtilization(totalTime) * 100);
		}
		repository.save(params, getSimulationTime(), arrivedCount, finishedCount,
				totalWaitingTime, totalTimeInClinic, lastDepartureTime, totalTime,
				finishedByReason, servicePoints);
	}
}

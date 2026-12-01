package simu.model;

public class SimulationParams {

    /** Normal distribution: mean and variance (the second argument of eduni Normal). */
    public static class Dist {
        private final double mean;
        private final double variance;

        public Dist(double mean, double variance) {
            this.mean = mean;
            this.variance = variance;
        }

        public double mean()     { return mean; }
        public double variance() { return variance; }
    }

    private final double arrivalMean;
    private final double probCheckup;
    private final double probToothPain;
    private final Dist checkIn;
    private final Dist payment;
    private final Dist xray;
    private final Dist hygienist;
    private final Dist dentist;

    public SimulationParams(double arrivalMean, double probCheckup, double probToothPain,
                            Dist checkIn, Dist payment,
                            Dist xray, Dist hygienist, Dist dentist) {
        this.arrivalMean = arrivalMean;
        this.probCheckup = probCheckup;
        this.probToothPain = probToothPain;
        this.checkIn = checkIn;
        this.payment = payment;
        this.xray = xray;
        this.hygienist = hygienist;
        this.dentist = dentist;
    }

    public double arrivalMean()   { return arrivalMean; }
    public double probCheckup()   { return probCheckup; }
    public double probToothPain() { return probToothPain; }
    public Dist checkIn()         { return checkIn; }
    public Dist payment()         { return payment; }
    public Dist xray()            { return xray; }
    public Dist hygienist()       { return hygienist; }
    public Dist dentist()         { return dentist; }

    public static SimulationParams defaults() {
        return new SimulationParams(15, 0.40, 0.25,
                new Dist(3, 1), new Dist(2, 0.5),
                new Dist(8, 4), new Dist(25, 25), new Dist(20, 36));
    }
}
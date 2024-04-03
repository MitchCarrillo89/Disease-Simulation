package DiseasePackage;

public class Disease {
    private double recoveryProbability;
    private int incubationPeriod;
    private int sicknessTime;
    public Disease(double recoveryProbability, int incubationPeriod, int sicknessTime) {
        this.recoveryProbability = recoveryProbability;
        this.incubationPeriod = incubationPeriod;
        this.sicknessTime = sicknessTime;
    }

    public double getRecoveryProbability() {
        return recoveryProbability;
    }

    public int getIncubationPeriod() {
        return incubationPeriod;
    }

    public int getSicknessTime() {
        return sicknessTime;
    }
}

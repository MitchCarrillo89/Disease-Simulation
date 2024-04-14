package DiseasePackage.simulation;

/**
 * Class that holds information on the disease
 */
public class Disease {
    private final double recoveryProbability;
    private final int incubationPeriod;
    private final int sicknessTime;

    /**
     * Constructs a new Disease instance with the specified recovery probability, incubation period, and sickness time.
     *
     * @param recoveryProbability the probability (from 0.0 to 1.0) that an agent will recover from the disease
     * @param incubationPeriod the time in seconds before symptoms appear after an agent is infected
     * @param sicknessTime the time in seconds an agent remains sick before recovery or death
     */
    public Disease(double recoveryProbability, int incubationPeriod, int sicknessTime) {
        this.recoveryProbability = recoveryProbability;
        this.incubationPeriod = incubationPeriod;
        this.sicknessTime = sicknessTime;
    }

    /**
     * Gets the recovery probability of the disease.
     *
     * @return the probability (from 0.0 to 1.0) that an agent will recover from the disease
     */
    public double getRecoveryProbability() {
        return recoveryProbability;
    }

    /**
     * Gets the incubation period of the disease.
     *
     * @return the time in seconds before symptoms appear after an agent is infected
     */
    public int getIncubationPeriod() {
        return incubationPeriod;
    }

    /**
     * Gets the sickness time of the disease.
     *
     * @return the time in seconds an agent remains sick before recovery or death
     */
    public int getSicknessTime() {
        return sicknessTime;
    }

    /**
     * Determines whether this disease instance is equal to another object.
     *
     * The method checks if the other object is an instance of Disease with the same
     * recovery probability, incubation period, and sickness time.
     *
     * @param obj the object to compare with
     * @return true if the specified object is equal to this one, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Disease other = (Disease) obj;
        return Double.compare(recoveryProbability, other.recoveryProbability) == 0 &&
                incubationPeriod == other.incubationPeriod &&
                sicknessTime == other.sicknessTime;
    }
}


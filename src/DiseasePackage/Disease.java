package DiseasePackage;

import java.util.Objects;

public class Disease {
    private final double recoveryProbability;
    private final int incubationPeriod;
    private final int sicknessTime;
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

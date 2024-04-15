package DiseasePackage.simulation;

/**
 * Class representing a transmission event in a disease simulation.
 * It contains information about the transmitted state and disease.
 */
public class Transmission {
    private final State state;
    private final Disease disease;

    /**
     * Constructs a new Transmission instance with the specified state and disease.
     *
     * @param state   The state being transmitted.
     * @param disease The disease being transmitted.
     */
    public Transmission(State state, Disease disease) {
        this.state = state;
        this.disease = disease;
    }

    /**
     * Retrieves the disease involved in the transmission.
     *
     * @return The disease being transmitted.
     */
    public Disease getDisease() {
        return disease;
    }
}


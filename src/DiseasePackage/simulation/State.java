package DiseasePackage.simulation;

/**
 * Enumeration representing the possible states of an agent in a disease simulation.
 */
public enum State {
    /**
     * The agent is vulnerable to infection.
     */
    VULNERABLE,
    /**
     * The agent is currently sick with the disease.
     */
    SICK,
    /**
     * The agent is immune to the disease, either through recovery or prior immunity.
     */
    IMMUNE,
    /**
     * The agent has died due to the disease.
     */
    DEAD,
    /**
     * The agent is infected with the disease but has not yet developed symptoms.
     */
    INFECTED
}


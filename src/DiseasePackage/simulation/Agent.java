package DiseasePackage.simulation;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Class that holds the agent logic.
 * Runs the logic on a runnable thread
 */
public class Agent implements Runnable {
    private double x;
    private double y;
    private double xDir;
    private double yDir;
    private final int id;
    private State state;
    private Disease disease;
    private long startSick;
    private long startTime;
    private final Set<Agent> neighbors;
    private final BlockingQueue<Transmission> queue;

    /**
     * Constructs a new Agent instance with the specified ID.
     * Initializes the start time to the current system time,
     * and sets up an empty set of neighbors and a linked blocking queue.
     *
     * @param id the unique identifier for this agent
     */
    public Agent(int id) {
        this.id = id;
        this.startTime = System.currentTimeMillis();
        this.neighbors = new HashSet<>();
        this.queue = new LinkedBlockingQueue<>();
    }


    /**
     * Constructs a new Agent instance with the specified ID and disease.
     * Initializes the agent with the current system time for its start time and start sick time,
     * and sets up an empty set of neighbors and a linked blocking queue.
     *
     * @param id      the unique identifier for this agent
     * @param disease the disease the agent is infected with
     */
    public Agent(int id, Disease disease) {
        this.id = id;
        this.startTime = System.currentTimeMillis();
        this.startSick = System.currentTimeMillis();
        this.disease = disease;
        this.neighbors = new HashSet<>();
        this.queue = new LinkedBlockingQueue<>();
    }


    /**
     * Gets the current state of the agent.
     *
     * @return the current state of the agent
     */
    public State getState() {
        return state;
    }

    /**
     * Sets the state of the agent.
     *
     * @param state the new state of the agent
     */
    public void setState(State state) {
        this.state = state;
    }

    /**
     * Gets the current x-coordinate of the agent.
     *
     * @return the current x-coordinate of the agent
     */
    public double getXPosition() {
        return x;
    }

    /**
     * Gets the current y-coordinate of the agent.
     *
     * @return the current y-coordinate of the agent
     */
    public double getYPosition() {
        return y;
    }

    /**
     * Gets the current direction in the x-axis of the agent.
     *
     * @return the current x-axis direction of the agent
     */
    public double getXDir() {
        return xDir;
    }

    /**
     * Gets the current direction in the y-axis of the agent.
     *
     * @return the current y-axis direction of the agent
     */
    public double getYDir() {
        return yDir;
    }


    /**
     * Sets the position of the agent.
     *
     * @param x the new x-coordinate of the agent
     * @param y the new y-coordinate of the agent
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Sets the direction of the agent's movement.
     *
     * @param xDir the new direction in the x-axis
     * @param yDir the new direction in the y-axis
     */
    public void setDir(double xDir, double yDir) {
        this.xDir = xDir;
        this.yDir = yDir;
    }

    /**
     * Reverses the agent's direction along the x-axis.
     */
    public void reverseXDir() {
        this.xDir = -xDir;
    }

    /**
     * Reverses the agent's direction along the y-axis.
     */
    public void reverseYDir() {
        this.yDir = -yDir;
    }

    /**
     * Adds a set of neighboring agents to the agent's list of neighbors.
     *
     * @param neighboringAgents the set of agents to be added to the neighbors list
     */
    public void setNeighbors(Set<Agent> neighboringAgents) {
        if (state == State.SICK) {
            neighbors.addAll(neighboringAgents);
        }
    }


    /**
     * Sends a disease transmission to neighboring agents if the current agent is sick and the neighbor is vulnerable.
     * Iterates through the neighbors set, and for each vulnerable neighbor, creates a new Transmission message and
     * sends it to the neighbor.
     * <p>
     * This method is synchronized to ensure thread safety when iterating through the set of neighbors and modifying the
     * neighbor's state.
     *
     * @throws InterruptedException if the thread is interrupted while waiting or performing an operation
     */
    private void sendTransmission() throws InterruptedException {
        synchronized (this) {
            for (Agent neighbor : neighbors) {
                if (state == State.SICK && neighbor.getState() == State.VULNERABLE) {
                    Transmission msg = new Transmission(state, disease);
                    neighbor.receiveTransmission(msg);
                }
            }
        }
    }


    /**
     * Receives a transmission message and adds it to the agent's queue.
     *
     * @param msg the transmission message to be received and added to the queue
     */
    private void receiveTransmission(Transmission msg) {
        queue.add(msg);
    }


    /**
     * Processes a transmission message by infecting the agent with the disease contained in the message.
     * The method updates the agent's state to INFECTED and records the current system time as the start time of infection.
     * <p>
     * This method is synchronized to ensure thread safety when modifying the agent's state and disease.
     *
     * @param msg the transmission message containing the disease information to be processed
     * @throws InterruptedException if the thread is interrupted while processing the transmission
     */
    private void processTransmission(Transmission msg) throws InterruptedException {
        synchronized (this) {
            this.disease = msg.getDisease();
            setState(State.INFECTED);
            startTime = System.currentTimeMillis();
        }
    }


    /**
     * Attempts to transition the agent's state from INFECTED to SICK if the incubation period has elapsed.
     * Calculates the time elapsed since the agent was infected and, if it is greater than or equal to the disease's incubation period (in milliseconds),
     * updates the agent's state to SICK and records the current system time as the start time of sickness.
     *
     * @throws InterruptedException if the thread is interrupted during the process
     */
    private void trySick() throws InterruptedException {
        long timeElapsed = System.currentTimeMillis() - startTime;
        if (timeElapsed >= disease.getIncubationPeriod() * 1000L) {
            setState(State.SICK);
            startSick = System.currentTimeMillis();
        }
    }

    /**
     * Attempts to transition the agent's state from SICK to either IMMUNE or DEAD based on the disease's recovery probability.
     * <p>
     * Calculates the time the agent has been sick and checks if it is greater than or equal to the disease's sickness time (in milliseconds).
     * If so, it generates a random number between 0 and 1. If the random number is greater than the disease's recovery probability,
     * the agent's state is updated to IMMUNE; otherwise, it is updated to DEAD.
     *
     * @throws InterruptedException if the thread is interrupted during the process
     */
    private void tryRecovery() throws InterruptedException {
        double attempt = ThreadLocalRandom.current().nextDouble(0, 1);
        long sickTime = System.currentTimeMillis() - startSick;

        if (sickTime >= disease.getSicknessTime() * 1000L) {
            if (attempt > disease.getRecoveryProbability()) {
                setState(State.IMMUNE);
            } else {
                setState(State.DEAD);
            }
        }
    }


    /**
     * Runs the agent's behavior in a loop, responding to its current state and performing various actions.
     * <p>
     * The method runs in a loop until the current thread is interrupted.
     * Depending on the agent's current state, the method performs different actions:
     * <p>
     * - If the agent is in the IMMUNE or DEAD state, the method interrupts the thread and returns.
     * - If the agent is in the SICK state, it attempts to recover using `tryRecovery()` and sends disease transmissions using `sendTransmission()`.
     * - If the agent is in the INFECTED state, it checks whether the incubation period has elapsed and transitions to the SICK state using `trySick()`.
     * - If the agent is in the VULNERABLE state and the queue contains messages, it processes a transmission message using `processTransmission(msg)`.
     * <p>
     * After processing the agent's state, the method sleeps for 50 milliseconds to control the loop's iteration speed.
     * <p>
     * If the thread is interrupted, the method catches an `InterruptedException`, logs a message indicating interruption, and interrupts the current thread.
     */
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                if (state == State.IMMUNE || state == State.DEAD) {
                    Thread.currentThread().interrupt();
                    return;
                } else if (state == State.SICK) {
                    tryRecovery();
                    sendTransmission();
                } else if (state == State.INFECTED) {
                    trySick();
                } else if (state == State.VULNERABLE && !queue.isEmpty()) {
                    Transmission msg = queue.take();
                    processTransmission(msg);
                }

                Thread.sleep(50);
            } catch (InterruptedException e) {
                System.out.println(this + " was interrupted");
                Thread.currentThread().interrupt();
            }
        }
    }


    /**
     * Returns a string representation of the agent.
     * <p>
     * The representation includes the word "Agent" followed by the agent's unique identifier.
     *
     * @return a string representing the agent, in the format "Agent {id}"
     */
    @Override
    public String toString() {
        return "agent " + id;
    }
}


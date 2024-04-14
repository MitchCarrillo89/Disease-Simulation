package DiseasePackage;

import javafx.application.Platform;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Population {
    private final AtomicBoolean running = new AtomicBoolean(false);
    private ExecutorService executorService;
    private final Object lock = new Object();
    private final DisplayGUI displayGUI;
    private final AgentHistory agentHistory;
    private final int numAgents;
    private final int sickAgents;
    private final int immuneAgents;
    private final int width;
    private final int height;
    private final int radius;
    private int moveDistance;
    private int moveDelay;
    private final int exposureDist;
    private final Set<Agent> population;
    private final Set<Agent> sick;
    private final Set<Agent> immune;
    private final Set<Agent> healthy;
    private final Disease disease;
    private boolean isPaused;


    /**
     * Constructs a Population object with the specified parameters.
     * Initializes the population of agents with the given number of sick and immune agents.
     * Sets up the positions and initializes the GUI representation of the population.
     *
     * @param numAgents The total number of agents in the population.
     * @param sick The number of agents that are initially sick.
     * @param immune The number of agents that are initially immune.
     * @param exposureDist The exposure distance within which agents can transmit the disease to each other.
     * @param incubationPeriod The incubation period of the disease in seconds.
     * @param recoveryProb The probability of recovery from the disease.
     * @param sicknessTime The time in seconds an agent remains sick before possibly recovering or dying.
     * @param width The width of the display area for the simulation.
     * @param height The height of the display area for the simulation.
     *
     * @throws IllegalArgumentException if numAgents, width, or height is less than or equal to zero.
     */
    public Population(int numAgents, int sick, int immune, int exposureDist, int incubationPeriod, double recoveryProb, int sicknessTime, int width, int height) {
        // Check for invalid values in the number of agents, width, and height
        if (numAgents <= 0) {
            throw new IllegalArgumentException("Population must be greater than 0!");
        } else if (width <= 0) {
            throw new IllegalArgumentException("Width must be greater than 0");
        } else if (height <= 0) {
            throw new IllegalArgumentException("Height must be greater than 0");
        }

        // Initialize the display and agent history
        this.displayGUI = new DisplayGUI();
        this.agentHistory = new AgentHistory();

        // Store the provided parameters in instance variables
        this.numAgents = numAgents;
        this.sickAgents = sick;
        this.immuneAgents = immune;

        this.width = width;
        this.height = height;
        this.radius = 5;

        // Initialize the population and health state sets
        this.population = new HashSet<>(numAgents);
        this.sick = new HashSet<>(sickAgents);
        this.immune = new HashSet<>(immuneAgents);
        this.healthy = new HashSet<>();
        this.exposureDist = exposureDist;
        this.disease = new Disease(recoveryProb, incubationPeriod, sicknessTime);

        // Initialize the simulation state
        this.isPaused = false;

        // Create a fixed thread pool for concurrent execution of agents
        this.executorService = Executors.newFixedThreadPool(numAgents);

        // Initialize the population with the specified sick and immune agents
        initPopulation(sickAgents, immuneAgents);
        // Set up the positions of the agents in the population
        setUpPositions(population);
        // Initialize the GUI representation of the population
        displayGUI.initAgents(population);
    }


    /**
     * Initializes the population of agents in the simulation with the specified number of sick, immune, and healthy agents.
     *
     * @param sick The number of agents that are initially sick.
     * @param immune The number of agents that are initially immune.
     */
    private void initPopulation(int sick, int immune) {
        // Unique ID counter for agents
        int id = 1;

        // Initialize healthy agents
        // Loop through to create healthy agents until the total number of agents minus sick and immune is reached
        for (int i = 0; i < numAgents - sick - immune; i++) {
            // Create a new vulnerable agent with the current ID
            Agent newAgent = new Agent(id);
            newAgent.setState(State.VULNERABLE);
            // Add the agent to the population and the healthy set
            population.add(newAgent);
            healthy.add(newAgent);
            id++;
        }

        // Initialize sick agents
        // Loop through to create the specified number of sick agents
        for (int i = 0; i < sick; i++) {
            // Create a new sick agent with the current ID
            Agent sickAgent = new Agent(id, disease);
            sickAgent.setState(State.SICK);
            // Add the agent to the population and the sick set
            population.add(sickAgent);
            this.sick.add(sickAgent);
            id++;
            // Log the event of the agent getting sick
            agentHistory.addLogEntry(sickAgent + " got sick");
        }

        // Initialize immune agents
        // Loop through to create the specified number of immune agents
        for (int i = 0; i < immune; i++) {
            // Create a new immune agent with the current ID
            Agent immuneAgent = new Agent(id);
            immuneAgent.setState(State.IMMUNE);
            // Add the agent to the population
            population.add(immuneAgent);
            id++;
        }
    }


    /**
     * Sets up positions for agents within the specified population and assigns neighbors based on proximity.
     *
     * @param population The set of agents in the population to be assigned positions and neighbors.
     */
    public void setUpPositions(Set<Agent> population) {
        // Create a random number generator
        Random randomPos = new Random();

        // Assign random positions and random initial directions to agents
        for (Agent agent : population) {
            // Calculate random x and y coordinates within the width and height of the simulation area,
            // considering the bounds specified in the move method
            // Lower bound (-200, -175) as seen in the move method
            double x = randomPos.nextDouble() * (width - 20) + 10; // From 10 to width - 10
            double y = randomPos.nextDouble() * (height - 20) + 10; // From 10 to height - 10

            // Set the agent's position
            agent.setPosition(x, y);

            // Generate a random initial direction for the agent
            double angle = randomPos.nextDouble() * 2 * Math.PI; // Random angle between 0 and 2π
            double xDir = Math.cos(angle); // Calculate x-direction from the angle
            double yDir = Math.sin(angle); // Calculate y-direction from the angle
            agent.setDir(xDir, yDir);
        }

        // Set neighbors for each agent based on proximity
        for (Agent agent : population) {
            // Create a set to hold neighboring agents
            Set<Agent> neighboringAgents = new HashSet<>();

            // Iterate through the population to find neighbors
            for (Agent otherAgent : population) {
                // Skip the current agent and check distance to other agents
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist) {
                    neighboringAgents.add(otherAgent);
                }
            }

            // Assign the set of neighboring agents to the current agent
            agent.setNeighbors(neighboringAgents);
        }
    }



    /**
     * Calculates the distance between two agents' positions, adjusted for the radius of the agents.
     *
     * @param agent1 The first agent.
     * @param agent2 The second agent.
     * @return The adjusted distance between the two agents, taking into account the agents' radii.
     */
    private double distance(Agent agent1, Agent agent2) {
        // Retrieve the x and y positions of both agents
        double x1 = agent1.getXPosition();
        double y1 = agent1.getYPosition();
        double x2 = agent2.getXPosition();
        double y2 = agent2.getYPosition();

        // Calculate the adjusted distance between the agents
        // The adjustment involves subtracting the combined radius of both agents from the distances
        // in both x and y directions, ensuring a non-negative distance
        return Math.sqrt(
                Math.pow(Math.max(0, Math.abs(x2 - x1) - 2 * radius), 2) +
                        Math.pow(Math.max(0, Math.abs(y2 - y1) - 2 * radius), 2)
        );
    }


    /**
     * Moves all agents within the population based on their current direction and updates their position.
     * Agents will reverse direction upon hitting the boundaries of the given width and height dimensions.
     * The movement is executed only when the simulation is not paused.
     */
    private void move() {
        // Create a random number generator for potential future use (not currently utilized in this method)
        Random random = new Random();

        // Only proceed with movement if the simulation is not paused
        if (!isPaused) {
            // Iterate through each agent in the population
            for (Agent agent : population) {
                // Retrieve the agent's current x and y positions
                double x = agent.getXPosition();
                double y = agent.getYPosition();

                // Retrieve the agent's current movement direction in x and y axes
                double xDir = agent.getXDir();
                double yDir = agent.getYDir();

                // Check if the agent would move beyond the left or right boundaries of the simulation area
                // If so, reverse the agent's x-direction
                if (x + xDir < -200 || x + xDir > width - 10) {
                    agent.reverseXDir();
                }

                // Check if the agent would move beyond the top or bottom boundaries of the simulation area
                // If so, reverse the agent's y-direction
                if (y + yDir < -175 || y + yDir > height - 10) {
                    agent.reverseYDir();
                }

                // Update the agent's position based on its current movement direction
                x += agent.getXDir();
                y += agent.getYDir();
                agent.setPosition(x, y);
            }
        }
    }


    /**
     * Starts the simulation by submitting all agents in the population to the executor service for execution.
     * The method continues running until the simulation ends.
     * If the simulation is paused, the method waits for the simulation to resume.
     *
     * @throws InterruptedException if the current thread is interrupted while waiting for the simulation to resume.
     */
    public void start() throws InterruptedException {
        // Submit each agent in the population to the executor service for execution
        for (Agent agent : population) {
            executorService.submit(agent);
        }
    }


    /**
     * Stops the simulation by shutting down the executor service immediately.
     * This will interrupt any tasks currently executing and prevent new tasks from starting.
     */
    public void stop() {
        // Shuts down the executor service immediately, interrupting any executing tasks and preventing new tasks from starting
        executorService.shutdownNow();
    }

    /**
     * Pauses the simulation by setting the running state to false and marking the simulation as paused.
     * This will stop the agents from executing their tasks without terminating the simulation.
     */
    public void pause() {
        // Sets the running state to false to stop agents from executing tasks
        running.set(false);
        // Marks the simulation as paused
        isPaused = true;
    }


    /**
     * Resumes the simulation by setting the running state to true and using a synchronized block
     * to notify all waiting threads. This allows the agents to continue executing their tasks.
     */
    public void resume() {
        // Sets the running state to true to allow agents to execute tasks
        running.set(true);
        // Notifies all waiting threads that the simulation can continue
        Platform.runLater(() -> {
            synchronized (lock) {
                lock.notifyAll();
                // Marks the simulation as no longer paused
                isPaused = false;
            }
        });
    }

    /**
     * Resets the simulation by stopping and clearing the current state of the agents and initializing a new population.
     * This method performs the following actions:
     * - Stops the simulation by setting the running state to false and shutting down the executor service.
     * - Clears the population, sick, and healthy agent sets.
     * - Reinitializes the executor service with a fixed thread pool of the appropriate size.
     * - Initializes a new population of agents and sets up their positions.
     * - Resets the display and history logs.
     * - Restarts the simulation.
     *
     * @throws InterruptedException if the thread is interrupted during the reset process.
     */
    public void reset() throws InterruptedException {
        // Stop the simulation by setting the running state to false and shutting down the executor service
        running.set(false);
        executorService.shutdownNow();

        // Attempt to wait for the executor service to terminate within 1 second, if not, force shutdown
        try {
            if (!executorService.awaitTermination(1, TimeUnit.SECONDS))
                executorService.shutdownNow();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedException("Interruption during reset");
        }

        // Clear the population and agent state sets
        population.clear();
        sick.clear();
        healthy.clear();

        // Reset the paused state and initialize the executor service with a fixed thread pool
        isPaused = false;
        executorService = Executors.newFixedThreadPool(numAgents);

        // Initialize a new population of agents and set up their positions
        initPopulation(sickAgents, immuneAgents);
        setUpPositions(population);

        // Reinitialize the display with the new population of agents and clear the history log
        displayGUI.initAgents(population);
        agentHistory.clearLog();

        // Start the simulation
        start();
    }

    /**
     * Updates the set of sick agents based on their current state in the population.
     * This method iterates over all agents in the population and adds those that are sick to the 'sick' set.
     * If an agent is no longer sick, it is removed from the 'sick' set.
     */
    public void updateSick() {
        // Create sets to keep track of agents to add or remove
        Set<Agent> agentsToAdd = new HashSet<>();
        Set<Agent> agentsToRemove = new HashSet<>();

        // Iterate over all agents in the population
        for (Agent agent : population) {
            // If the agent is sick, add it to the agentsToAdd set
            if (agent.getState() == State.SICK) {
                agentsToAdd.add(agent);
            }
            // If the agent is not sick, add it to the agentsToRemove set
            else {
                agentsToRemove.add(agent);
            }
        }

        // Synchronize on the 'sick' set when modifying it
        synchronized (sick) {
            sick.addAll(agentsToAdd);
            sick.removeAll(agentsToRemove);
        }
    }

    /**
     * Updates the set of healthy agents based on their current state in the population.
     * This method iterates over all agents in the population and performs the following actions:
     * - If an agent is sick and is in the 'healthy' set, it removes the agent from the set and logs that the agent got sick.
     * - If an agent is immune and is not in the 'healthy' set, it adds the agent to the set and logs that the agent became immune.
     */
    public void updateHealthy() {
        // Iterate over all agents in the population
        for (Agent agent : population) {
            // If the agent is sick and in the 'healthy' set, remove it and log that it got sick
            if (agent.getState() == State.SICK && healthy.contains(agent)) {
                healthy.remove(agent);
                agentHistory.addLogEntry(agent + " got sick");
            }
            // If the agent is immune and not in the 'healthy' set, add it and log that it became immune
            if (agent.getState() == State.IMMUNE && !healthy.contains(agent)) {
                healthy.add(agent);
                agentHistory.addLogEntry(agent + " became immune");
            }
        }
    }


    /**
     * Updates the neighbors for each agent in the population.
     * This method iterates through each agent in the population and determines which other agents are within
     * the specified exposure distance, marking them as neighbors.
     * The method creates a set of neighboring agents for each agent based on the distance between them.
     * If another agent is within the exposure distance, it is added to the set of neighbors for the current agent.
     * After finding all neighbors for the current agent, it sets the neighbors using the setNeighbors method.
     */
    public void updateNeighbors() {
        // Iterate over each agent in the population
        for (Agent agent : population) {
            // Initialize a set to hold neighboring agents
            Set<Agent> neighboringAgents = new HashSet<>();

            // Check each other agent in the population
            for (Agent otherAgent : population) {
                // If the other agent is not the current agent and is within the exposure distance
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist - 10) {
                    // Add the other agent to the set of neighboring agents
                    neighboringAgents.add(otherAgent);
                }
            }
            // Set the neighbors for the current agent
            agent.setNeighbors(neighboringAgents);
//            System.out.println(agent + " neighbors: ");
//            for (Agent neighbor : neighboringAgents) {
//                System.out.println("\t" + neighbor);
//            }
        }
    }


    /**
     * Updates the state and positions of the agents in the population.
     * This method performs several updates to the population of agents in each iteration:
     * - Moves agents based on their current direction and position.
     * - Updates the set of sick agents based on their state.
     * - Updates the set of healthy agents based on their state transitions (e.g. from vulnerable to sick or immune).
     * - Updates the neighbors of each agent based on proximity to other agents within the exposure distance.
     * - Updates the visual representation of the agents in the display.
     */
    public void updatePopulation() {
        moveAsync();
    }

    private void moveAsync() {
        executorService.submit(() -> {
            // Move agents based on their current direction and position
            move();
            // Update the set of sick agents based on their state
            updateSick();
            // Update the set of healthy agents based on their state transitions
            updateHealthy();
            // Update the neighbors of each agent based on proximity to other agents within the exposure distance
            updateNeighbors();
            // Update the visual representation of the agents in the display
            Platform.runLater(() -> displayGUI.updateAgents(population));
        });
    }

    /**
     * Retrieves the graphical user interface (GUI) display for the simulation.
     *
     * @return The DisplayGUI instance representing the visual elements of the simulation.
     */
    public DisplayGUI getDisplayGUI() {
        return displayGUI;
    }

    /**
     * Retrieves the history of the agents' state transitions and events.
     *
     * @return The AgentHistory instance containing logs of agent state changes and events.
     */
    public AgentHistory getAgentHistory() {
        return agentHistory;
    }

    /**
     * Retrieves the number of agents currently in the sick state.
     *
     * @return The size of the set of sick agents.
     */
    public int getSick() {
        return sick.size();
    }

    /**
     * Retrieves the number of agents currently in the healthy state (including vulnerable and immune agents).
     *
     * @return The size of the set of healthy agents.
     */
    public int getHealthy() {
        return healthy.size();
    }

}

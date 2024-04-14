package DiseasePackage.simulation;

import DiseasePackage.display.AgentHistory;
import DiseasePackage.display.DisplayGUI;
import DiseasePackage.display.FileDisplay;
import javafx.application.Platform;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Class that sets up the simulation according to the config file params.
 * Holds the simulation logic
 */

public class Population {
    private final AtomicBoolean running = new AtomicBoolean(false);
    private ExecutorService executorService;
    private final DisplayGUI displayGUI;
    private final AgentHistory agentHistory;
    private final FileDisplay fileDisplay;
    private final int numAgents;
    private final int sickAgents;
    private final int immuneAgents;
    private final int width;
    private final int height;
    private final int radius;
    private final int exposureDist;
    private final Set<Agent> population;
    private final Set<Agent> sick;
    private final Set<Agent> infected;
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


        // Store the provided parameters in instance variables
        this.numAgents = numAgents;
        this.sickAgents = sick;
        this.immuneAgents = immune;

        this.width = width;
        this.height = height;
        this.radius = 5;

        // Initialize the display, agent history, and file config display
        this.displayGUI = new DisplayGUI(width, height, radius, exposureDist);
        this.agentHistory = new AgentHistory();
        this.fileDisplay = new FileDisplay(width, height, exposureDist, incubationPeriod, sicknessTime, recoveryProb, numAgents, sick, immune);

        // Initialize the population and health state sets
        this.population = new HashSet<>(numAgents);
        this.sick = new HashSet<>(sickAgents);
        this.infected = new HashSet<>();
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

        // Assign random positions and initial directions to agents
        for (Agent agent : population) {
            double minX = -width/2.0 + radius;
            double maxX = width/2.0 - radius;
            double minY = -height/2.0 + radius;
            double maxY = height/2.0 - radius;
            // Calculate random x and y coordinates within the width and height of the simulation area
            double x = randomPos.nextDouble() * (maxX - minX) + minX;
            double y = randomPos.nextDouble() * (maxY - minY) + minY;
            agent.setPosition(x, y);

            // Set initial direction for the agent
            double xDir = 0.5; // Initial x-direction
            double yDir = 0.5; // Initial y-direction
            agent.setDir(xDir, yDir);
        }

        // Set neighbors for each agent based on proximity
        for (Agent agent : population) {
            // Create a set to hold neighboring agents
            Set<Agent> neighboringAgents = new HashSet<>();

            // Iterate through the population to find neighbors
            for (Agent otherAgent : population) {
                // Skip the current agent and check distance to other agents
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist + radius) {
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
                if (x + xDir < -width/2.0 + radius || x + xDir > width/2.0 - radius) {
                    agent.reverseXDir();
                }

                // Check if the agent would move beyond the top or bottom boundaries of the simulation area
                // If so, reverse the agent's y-direction
                if (y + yDir < -height/2.0 + radius || y + yDir > height/2.0 - radius) {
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
     */
    public void start() {
        running.set(true);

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

        // Clear the population, agent state sets, and history log
        population.clear();
        sick.clear();
        healthy.clear();
        agentHistory.clearLog();

        // Reset the paused state and initialize the executor service with a fixed thread pool
        isPaused = false;
        executorService = Executors.newFixedThreadPool(numAgents);

        // Initialize a new population of agents and set up their positions
        initPopulation(sickAgents, immuneAgents);
        setUpPositions(population);

        // Reinitialize the display with the new population of agents
        displayGUI.initAgents(population);

        // Start the simulation
        start();
    }

    /**
     * Check if the simulation should end.
     * If all agents are not sick or infected, end the simulation
     */
    private void checkEnd() {
        if (sick.isEmpty() && infected.isEmpty()) {
            executorService.shutdown();
            agentHistory.addLogEntry("simulation complete");
            running.set(false);
        }
    }

    /**
     * Updates the set of sick agents based on their current state in the population.
     * This method iterates over all agents in the population and adds those that are sick to the 'sick' set.
     * If an agent is no longer sick, it is removed from the 'sick' set.
     */
    public void updateSick() {
        // Iterate over all agents in the population
        for (Agent agent : population) {
            // If the agent is sick, add it to the 'sick' set
            if (agent.getState() == State.SICK) {
                sick.add(agent);
            }
            // If the agent is not sick, remove it from the 'sick' set
            if (agent.getState() != State.SICK) {
                sick.remove(agent);
            }
        }
    }

    /**
     * Updates the set of infected agents based on their current state in the population
     * Iterates over the total agents, if agent is infected, add to infected sed
     * Else, remove it from the infected set
     */
    private void updateInfected() {
        for (Agent agent : population) {
            if (agent.getState() == State.INFECTED) {
                infected.add(agent);
            } else {
                infected.remove(agent);
            }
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

            // If the agent is dead and in the sick set, log that the agent has died
            if (agent.getState() == State.DEAD && sick.contains(agent)) {
                agentHistory.addLogEntry(agent + " died");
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
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist) {
                    // Add the other agent to the set of neighboring agents
                    neighboringAgents.add(otherAgent);
                }
            }
            // Set the neighbors for the current agent
            agent.setNeighbors(neighboringAgents);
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
        if (running.get()) {
            move();
            // Update the set of healthy agents based on their state transitions
            updateHealthy();
            // Update the set of sick agents based on their state
            updateSick();
            // Update the set of infected agents based on their state
            updateInfected();
            // Update the neighbors of each agent based on proximity to other agents within the exposure distance
            updateNeighbors();
            // Check if the simulation should end
            checkEnd();
            // Update the visual representation of the agents in the display
            Platform.runLater(() -> displayGUI.updateAgents(population));
        }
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
     * Retrieves the file display of the configuration file
     * @return The FileDisplay instance containing the text values of the configuration file params
     */
    public FileDisplay getFileDisplay() {
        return fileDisplay;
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

    /**
     * Retrieves an AtomicBoolean whether the program is still running or not
     * @return T/F if the program is still running
     */
    public AtomicBoolean getRunning() {
        return running;
    }

}

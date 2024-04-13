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
    private final int exposureDist;
    private final Set<Agent> population;
    private final Set<Agent> sick;
    private final Set<Agent> immune;
    private final Set<Agent> healthy;
    private final Disease disease;
    private boolean isPaused;
    public Population(int numAgents, int sick, int immune, int exposureDist, int incubationPeriod, double recoveryProb, int sicknessTime, int width, int height) {
        if (numAgents <= 0) {
            throw new IllegalArgumentException("Population must be greater than 0!");
        } else if (width <= 0) {
            throw new IllegalArgumentException("Width must be greater than 0");
        } else if (height <= 0) {
            throw new IllegalArgumentException("Height must be greater than 0");
        }

        this.displayGUI = new DisplayGUI();
        this.agentHistory = new AgentHistory();

        this.numAgents = numAgents;
        this.sickAgents = sick;
        this.immuneAgents = immune;

        this.width = width;
        this.height = height;
        this.radius = 5;

        this.population = new HashSet<>(numAgents);
        this.sick = new HashSet<>(sickAgents);
        this.immune = new HashSet<>(immuneAgents);
        this.healthy = new HashSet<>();
        this.exposureDist = exposureDist;
        this.disease = new Disease(recoveryProb, incubationPeriod, sicknessTime);

        this.isPaused = false;

        this.executorService = Executors.newFixedThreadPool(numAgents);
        initPopulation(sickAgents, immuneAgents);
        setUpPositions(population);
        displayGUI.initAgents(population);
    }

    private void initPopulation(int sick, int immune) {
        int id = 1;

        for (int i = 0; i < numAgents-sick-immune; i++) {
            Agent newAgent = new Agent(id);
            newAgent.setState(State.VULNERABLE);
            population.add(newAgent);
            healthy.add(newAgent);
            id++;
        }

        for (int i = 0; i < sick; i++) {
            Agent sickAgent = new Agent(id, disease);
            sickAgent.setState(State.SICK);
            population.add(sickAgent);
            this.sick.add(sickAgent);
            id++;
            agentHistory.addLogEntry(sickAgent + " got sick");
        }

        for (int i = 0; i < immune; i++) {
            Agent immuneAgent = new Agent(id);
            immuneAgent.setState(State.IMMUNE);
            population.add(immuneAgent);
            id++;
        }
    }

    public void setUpPositions(Set<Agent> population) {
        Random randomPos = new Random();

        // Assign positions to agents
        for (Agent agent : population) {
            double x = randomPos.nextDouble() * (width-2*radius) + radius;
            double y = randomPos.nextDouble() * (height-2*radius) + radius;
            agent.setPosition(x, y);

            double xDir = 0.5;
            double yDir = 0.5;
            agent.setDir(xDir, yDir);
        }

        // Set neighbors for each agent based on proximity
        for (Agent agent : population) {
            Set<Agent> neighboringAgents = new HashSet<>();

            for (Agent otherAgent : population) {
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist + 5) {
                    neighboringAgents.add(otherAgent);
                }
            }
            agent.setNeighbors(neighboringAgents);
        }
    }

    //TODO Added this method
    private double distance(Agent agent1, Agent agent2) {
        double x1 = agent1.getXPosition();
        double y1 = agent1.getYPosition();
        double x2 = agent2.getXPosition();
        double y2 = agent2.getYPosition();

        return Math.sqrt(Math.pow(Math.max(0, Math.abs(x2 - x1) - 2*radius), 2) + Math.pow(Math.max(0, Math.abs(y2 - y1) - 2*radius), 2));
    }


    private void move() {
        Random random = new Random();

        if (!isPaused) {
            for (Agent agent : population) {
                double x = agent.getXPosition();
                double y = agent.getYPosition();

                double xDir = agent.getXDir();
                double yDir = agent.getYDir();

                if (x + xDir < 0 || x + xDir > width - 20) {
                    agent.reverseXDir();
                }

                if (y + yDir < 0 || y + yDir > height - 20) {
                    agent.reverseYDir();
                }

                x += agent.getXDir();
                y += agent.getYDir();
                agent.setPosition(x, y);
            }
        }
    }

    public void start() throws InterruptedException {
        for (Agent agent : population) {
            executorService.submit(agent);
        }

        while (!simulationEnd()) {
            if (!running.get()) {
                try {
                    running.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new InterruptedException("Thread " + Thread.currentThread().threadId() + " was interrupted");
                }
            }
        }
    }

    public void stop() {
        executorService.shutdownNow();
    }

    public void pause() {
        running.set(false);
        isPaused = true;
    }

    public void resume() {
        running.set(true);
        Platform.runLater(() -> {
            synchronized (lock) {
                lock.notifyAll();
                isPaused = false;
            }
        });
    }

    public void reset() throws InterruptedException {
        running.set(false);
        executorService.shutdownNow();

        try {
            if (!executorService.awaitTermination(1, TimeUnit.SECONDS))
                executorService.shutdownNow();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedException("interruption during reset");
        }
        population.clear();
        sick.clear();
        healthy.clear();

        isPaused = false;
        executorService = Executors.newFixedThreadPool(numAgents);
        initPopulation(sickAgents, immuneAgents);
        setUpPositions(population);
        displayGUI.initAgents(population);
        agentHistory.clearLog();
        start();
    }

    private boolean simulationEnd() {
        int healthy = 0;
        int dead = 0;

        for (Agent agent : population) {
            if (agent.getState() == State.DEAD)
                dead++;
            else if (agent.getState() == State.VULNERABLE)
                healthy++;
        }

        if (healthy == population.size())
            return true;
        else if (dead == population.size())
            return true;
        return true;
    }

    public void updateSick() {
        for (Agent agent : population) {
            if (agent.getState() == State.SICK) {
                sick.add(agent);
            }
            if (agent.getState() != State.SICK)
                sick.remove(agent);
        }
    }

    public void updateHealthy() {
        for (Agent agent : population) {
            if (agent.getState() == State.SICK && healthy.contains(agent)) {
                healthy.remove(agent);
                agentHistory.addLogEntry(agent + " got sick");
            }
            if (agent.getState() == State.IMMUNE && !healthy.contains(agent)) {
                healthy.add(agent);
                agentHistory.addLogEntry(agent + " became immune");
            }
        }
    }

    public void updateNeighbors() {
        for (Agent agent : population) {
            Set<Agent> neighboringAgents = new HashSet<>();
            for (Agent otherAgent : population) {
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist) {
                    neighboringAgents.add(otherAgent);
                }
            }
            agent.setNeighbors(neighboringAgents);
        }
    }

    public void updatePopulation() {
        move();
        updateSick();
        updateHealthy();
        updateNeighbors();
        displayGUI.updateAgents(population);
    }
    public DisplayGUI getDisplayGUI() {
        return displayGUI;
    }
    public AgentHistory getAgentHistory() {
        return agentHistory;
    }

    public int getSick() {
        return sick.size();
    }

    public int getHealthy() {
        return healthy.size();
    }
}

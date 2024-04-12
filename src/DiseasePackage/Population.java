package DiseasePackage;

import javafx.application.Platform;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class Population {
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final Object lock = new Object();
    private final DisplayGUI displayGUI;
    private final AgentHistory agentHistory;
    private final List<Thread> threads;
    private final int numAgents;
    private final int sickAgents;
    private final int immuneAgents;
    private final int width;
    private final int height;
    private final int exposureDist;
    private final List<Agent> population;
    private final List<Agent> sick;
    private final List<Agent> immune;
    private final List<Agent> healthy;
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

        this.threads = new ArrayList<>(numAgents);
        this.width = width;
        this.height = height;

        this.population = new ArrayList<>(numAgents);
        this.sick = new ArrayList<>(sickAgents);
        this.immune = new ArrayList<>(immuneAgents);
        this.healthy = new ArrayList<>();
        this.exposureDist = exposureDist;
        this.disease = new Disease(recoveryProb, incubationPeriod, sicknessTime);

        this.isPaused = false;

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
        }

        for (int i = 0; i < immune; i++) {
            Agent immuneAgent = new Agent(id);
            immuneAgent.setState(State.IMMUNE);
            population.add(immuneAgent);
            id++;
        }
    }

    public void setUpPositions(List<Agent> population) {
        Random randomPos = new Random();

        // Assign positions to agents
        for (Agent agent : population) {
            double x = randomPos.nextDouble() * (width-10) + 5;
            double y = randomPos.nextDouble() * (height-10) + 5;
            agent.setPosition(x, y);

            double xDir = 0.5;
            double yDir = 0.5;
            agent.setDir(xDir, yDir);
        }

        // Set neighbors for each agent based on proximity
        for (Agent agent : population) {
            List<Agent> neighboringAgents = new ArrayList<>();
            for (Agent otherAgent : population) {
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist + 5) {
                    neighboringAgents.add(otherAgent);
                }
            }
            agent.setNeighbors(neighboringAgents);
        }

        for (Agent agent : population) {
            List<Agent> closeContact = new ArrayList<>();
            for (Agent other : population) {
                if (agent != other && distance(agent, other) <= 5) {
                    closeContact.add(other);
                }
            }
            agent.setVictims(closeContact);
        }
    }

    //TODO Added this method
    private double distance(Agent agent1, Agent agent2) {
        double x1 = agent1.getXPosition();
        double y1 = agent1.getYPosition();
        double x2 = agent2.getXPosition();
        double y2 = agent2.getYPosition();

        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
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
            Thread thread = new Thread(agent);
            threads.add(thread);
            thread.start();
        }

        while (!simulationEnd()) {
            if (!running.get()) {
                try {
                    running.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new InterruptedException("The thread was interrupted");
                }
            } else {
                //throw new InterruptedException("The thread was interrupted");
            }
        }
    }

    public void stop() {
        running.set(false);
        for (Thread thread : threads) {
            thread.interrupt();
        }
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
        for (Thread thread : threads) {
            thread.interrupt();
        }

        population.clear();
        sick.clear();
        healthy.clear();

        initPopulation(sickAgents, immuneAgents);
        setUpPositions(population);
        displayGUI.initAgents(population);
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
            if (agent.getState() == State.SICK && !sick.contains(agent))
                sick.add(agent);
            if (agent.getState() != State.SICK)
                sick.remove(agent);
        }
    }

    public void updateHealthy() {
        for (Agent agent : population) {
            if (agent.getState() == State.SICK)
                healthy.remove(agent);
            if (agent.getState() == State.IMMUNE && !healthy.contains(agent))
                healthy.add(agent);
        }
    }

    public void updateNeighbors() {
        for (Agent agent : population) {
            List<Agent> neighboringAgents = new ArrayList<>();
            for (Agent otherAgent : population) {
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist) {
                    neighboringAgents.add(otherAgent);
                }
            }
            agent.setNeighbors(neighboringAgents);
        }
    }

    private void updateCloseContact() {
        for (Agent agent : population) {
            List<Agent> closeContact = new ArrayList<>();
            for (Agent other : population) {
                if (agent != other && distance(agent, other) <= 1) {
                    closeContact.add(other);
                }
            }
            agent.setVictims(closeContact);
        }
    }

    public void updatePopulation() {
        move();
        updateSick();
        updateHealthy();
        updateNeighbors();
        updateCloseContact();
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

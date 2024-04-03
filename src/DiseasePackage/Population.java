package DiseasePackage;

import javafx.animation.AnimationTimer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class Population {
    private final AtomicBoolean exceptionOccurred = new AtomicBoolean(false);
    private DisplayGUI displayGUI;
    private final int numAgents;
    private final int rows;
    private final int cols;
    private final int exposureDist;
    private final Space[][] grid;
    private final List<Agent> population;
    private final Disease disease;
    public Population(int numAgents, int sick, int exposureDist, int incubationPeriod, double recoveryProb, int sicknessTime, int rows, int cols) {
        if (numAgents <= 0) {
            throw new IllegalArgumentException("Population must be greater than 0!");
        } else if (rows <= 0) {
            throw new IllegalArgumentException("Number of rows must be greater than 0");
        } else if (cols <= 0) {
            throw new IllegalArgumentException("Number of columns must be greater than 0");
        }

        this.displayGUI = new DisplayGUI();

        this.numAgents = numAgents;
        this.rows = rows;
        this.cols = cols;

        this.grid = new Space[rows][cols];
        this.population = new ArrayList<>(numAgents);
        this.exposureDist = exposureDist;
        this.disease = new Disease(recoveryProb, incubationPeriod, sicknessTime);

        initGrid();
        initPopulation(sick);
        setUpPositions(population);

        displayGUI.initAgents(population);
    }

    private void initGrid() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = new Space(exposureDist);
            }
        }
    }

    private void initPopulation(int sick) {
        int id = 1;

        for (int i = 0; i < numAgents-sick; i++) {
            Agent newAgent = new Agent(id);
            newAgent.setState(State.VULNERABLE);
            population.add(newAgent);
            id++;
        }

        for (int i = 0; i < sick; i++) {
            Agent sickAgent = new Agent(id, disease);
            sickAgent.setState(State.SICK);
            population.add(sickAgent);
            id++;
        }
    }

    private void setUpPositions(List<Agent> population) {
        Random randomPos = new Random();

        for (Agent agent : population) {
            int x = randomPos.nextInt(rows);
            int y = randomPos.nextInt(cols);
            agent.setPosition(x, y);
            grid[x][y].addAgent(agent);
        }

        for (Agent agent : population) {
            int x = agent.getXPosition();
            int y = agent.getYPosition();
            agent.setNeighbors(grid[x][y]);
        }
    }

    public void start() throws InterruptedException {
        List<Thread> threads = new ArrayList<>(numAgents);

        for (Agent agent : population) {
            Thread thread = new Thread(agent);
            threads.add(thread);
            thread.start();
        }

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                displayGUI.initAgents(population);
            }
        };
        timer.start();

        while (!simulationEnd()) {
            if (!exceptionOccurred.get()) {
                //fill
            } else {
                throw new InterruptedException("The thread was interrupted");
            }
        }
    }

    public DisplayGUI getDisplayGUI() {
        return displayGUI;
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
        return true;
    }
}

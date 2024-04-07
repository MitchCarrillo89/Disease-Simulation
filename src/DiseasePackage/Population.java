package DiseasePackage;

import javafx.animation.AnimationTimer;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;


import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class Population extends Pane {
    private final AtomicBoolean exceptionOccurred = new AtomicBoolean(false);
    private DisplayGUI displayGUI;
    private final int numAgents;
    private final int rows;
    private final int cols;
    private final int exposureDist;
    //private final Space[][] grid;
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

        //this.grid = new Space[rows][cols];
        this.population = new ArrayList<>(numAgents);
        this.exposureDist = exposureDist;
        this.disease = new Disease(recoveryProb, incubationPeriod, sicknessTime);

        //initGrid();
        initPopulation(sick);
        setUpPositions(population, displayGUI);

        displayGUI.initAgents(population);
    }

//    private void initGrid() {
//        for (int i = 0; i < rows; i++) {
//            for (int j = 0; j < cols; j++) {
//                grid[i][j] = new Space(exposureDist);
//            }
//        }
//    }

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

    public void setUpPositions(List<Agent> population, DisplayGUI displayGUI) {
        Random randomPos = new Random();

        // Assign positions to agents
        for (Agent agent : population) {
            int x = randomPos.nextInt(rows);
            int y = randomPos.nextInt(cols);
            agent.setPosition(x, y);

            // Create text element for agent ID
            Text text = new Text(String.valueOf(agent.getID()));
            text.setFill(Color.BLACK);
            text.setFont(Font.font(17)); // Set font size as needed

            // Position the text relative to the agent's position
            double textX = x * 20; // Adjust the offset as needed
            double textY = y * 25; // Adjust the offset as needed
            text.setTranslateX(textX);
            text.setTranslateY(textY);

            // Add text to the DisplayGUI instance
            displayGUI.getChildren().add(text);
        }

        // Set neighbors for each agent based on proximity
        for (Agent agent : population) {
            List<Agent> neighboringAgents = new ArrayList<>();
            for (Agent otherAgent : population) {
                if (agent != otherAgent && distance(agent, otherAgent) <= exposureDist) {
                    neighboringAgents.add(otherAgent);
                }
            }
            agent.setNeighbors(neighboringAgents);
            // Print the neighbors for the current agent
            System.out.println("Agent " + agent.getID() + " neighbors: " + neighboringAgents);
        }
    }

    //TODO Added this method
    private double distance(Agent agent1, Agent agent2) {
        int x1 = agent1.getXPosition();
        int y1 = agent1.getYPosition();
        int x2 = agent2.getXPosition();
        int y2 = agent2.getYPosition();

        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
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

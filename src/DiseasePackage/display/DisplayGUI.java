package DiseasePackage.display;

import DiseasePackage.simulation.Agent;
import DiseasePackage.simulation.State;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DisplayGUI extends StackPane {
    private final Map<Agent, Circle> agents;
    private final Map<Agent, Circle> sick;
    private final int width;
    private final int height;
    private final int radius;
    private final int exposureDist;

    /**
     * A class representing the graphical user interface for displaying the simulation.
     * This class extends a UI component and is responsible for visualizing agents, their states, and their interactions.
     *
     * @param width        the width of the display area
     * @param height       the height of the display area
     * @param radius       the radius of the circles representing the agents
     * @param exposureDist the exposure distance to be displayed around sick agents
     */
    public DisplayGUI(int width, int height, int radius, int exposureDist) {
        this.width = width;
        this.height = height;
        this.radius = radius;
        this.exposureDist = exposureDist;

        agents = new HashMap<>();
        sick = new HashMap<>();
        setPrefSize(width + radius, height + radius);
        setAlignment(Pos.CENTER);
        setStyle("-fx-border-color: black; " +
                "-fx-border-width: 1px; " +
                "-fx-border-style: solid;");
    }

    /**
     * Initializes the display with a set of agents, creating graphical representations of each agent and adding them to the display.
     *
     * @param population the set of agents to be visualized on the display
     */
    public void initAgents(Set<Agent> population) {
        agents.clear();
        getChildren().clear();

        Rectangle background = new Rectangle(width + radius, height + radius, Color.GHOSTWHITE);
        background.setStroke(Color.BLACK);
        getChildren().add(background);

        for (Agent agent : population) {
            double x = agent.getXPosition();
            double y = agent.getYPosition();

            Circle circle = new Circle(radius);
            circle.setTranslateX(x);
            circle.setTranslateY(y);

            setColor(agent, circle);

            if (agent.getState() == State.SICK) {
                setExposureRadii(agent);
            }

            // Add circle to the display
            getChildren().addAll(circle);

            // Add agent-circle pair to the map
            agents.put(agent, circle);
        }
    }

    /**
     * Updates the visual representations of the agents based on their current state and position.
     * This method iterates through the given set of agents and adjusts their graphical representations accordingly.
     *
     * @param population the set of agents to be updated
     */
    public void updateAgents(Set<Agent> population) {
        for (Agent agent : population) {
            double x = agent.getXPosition();
            double y = agent.getYPosition();

            if (agent.getState() == State.SICK && !sick.containsKey(agent)) {
                setExposureRadii(agent);
            }

            Circle exposure = sick.get(agent);
            if (agent.getState() != State.SICK) {
                sick.remove(agent);
                getChildren().remove(exposure);
            }

            if (exposure != null) {
                exposure.setTranslateX(x);
                exposure.setTranslateY(y);
            }

            Circle circle = agents.get(agent);
            if (circle != null) {
                setColor(agent, circle);
                circle.setTranslateX(x);
                circle.setTranslateY(y);
            }
        }
    }

    /**
     * Sets the color of the graphical representation of an agent based on its state.
     *
     * @param agent  the agent whose color is to be set
     * @param circle the graphical representation (circle) of the agent
     */
    private void setColor(Agent agent, Circle circle) {
        switch (agent.getState()) {
            case SICK:
                circle.setFill(Color.RED);
                break;
            case VULNERABLE:
                circle.setFill(Color.GREEN);
                break;
            case DEAD:
                circle.setFill(Color.GRAY);
                break;
            case IMMUNE:
                circle.setFill(Color.BLUE);
                break;
            default:
                circle.setFill(Color.PALETURQUOISE);
                break;
        }
    }

    /**
     * Sets the exposure radii around a sick agent.
     * <p>
     * Creates a circle representing the exposure radius around the agent and adds it to the display.
     *
     * @param agent the sick agent for which the exposure radius is to be set
     */
    private void setExposureRadii(Agent agent) {
        double x = agent.getXPosition();
        double y = agent.getYPosition();

        double exposureRadius = radius + exposureDist;

        Circle exposure = new Circle(x, y, exposureRadius);
        exposure.setTranslateX(x);
        exposure.setTranslateY(y);

        exposure.setStroke(Color.DARKRED);
        exposure.setFill(null);
        exposure.setOpacity(0.25);

        getChildren().add(exposure);
        sick.put(agent, exposure);
    }
}


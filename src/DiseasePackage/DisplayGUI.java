package DiseasePackage;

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

    public void initAgents(Set<Agent> population) {
        agents.clear();
        getChildren().clear();

        Rectangle background = new Rectangle(width+radius, height+radius, Color.GHOSTWHITE);
        background.setStroke(Color.BLACK);
        getChildren().add(background);

        for (Agent agent : population) {
            double x = agent.getXPosition();
            double y = agent.getYPosition();

            Circle circle = new Circle(radius);
            circle.setTranslateX(x);
            circle.setTranslateY(y);

            setColor(agent, circle);

            if (agent.getState() == State.SICK)
                setExposureRadii(agent);

            // Add circle to the scene
            getChildren().addAll(circle);

            // Add circle to the map of agents
            agents.put(agent, circle);
        }
    }

    public void updateAgents(Set<Agent> population) {
        for (Agent agent : population) {
            double x = agent.getXPosition();
            double y = agent.getYPosition();

            if (agent.getState() == State.SICK && !sick.containsKey(agent))
                setExposureRadii(agent);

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

    private void setColor(Agent agent, Circle circle) {
        if (agent.getState() == State.SICK) {
            circle.setFill(Color.RED);
        } else if (agent.getState() == State.VULNERABLE)
            circle.setFill(Color.GREEN);
        else if (agent.getState() == State.DEAD)
            circle.setFill(Color.GRAY);
        else if (agent.getState() == State.IMMUNE)
            circle.setFill(Color.BLUE);
        else
            circle.setFill(Color.PALETURQUOISE);
    }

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

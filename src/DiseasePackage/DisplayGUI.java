package DiseasePackage;

import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DisplayGUI extends StackPane {
    private Map<Agent, Circle> agents;
    private Map<Agent, Circle> sick;
    private boolean increaseOpacity = true;
    private final double increment = 0.009;

    public DisplayGUI() {
        agents = new HashMap<>();
        sick = new HashMap<>();
        setPrefSize(200+25, 200+25);
        //setAlignment(Pos.CENTER);
        setStyle("-fx-border-color: black; " +
                "-fx-border-width: 1px; " +
                "-fx-border-style: solid;");
    }

    public void initAgents(List<Agent> population) {
        agents.clear();
        getChildren().clear();

        for (Agent agent : population) {
            double x = agent.getXPosition();
            double y = agent.getYPosition();

            Circle circle = new Circle(x, y, 5);
            //circle.setTranslateX(x);
            //circle.setTranslateY(y);

            setColor(agent, circle);

            if (agent.getState() == State.SICK)
                setExposureRadii(agent);

            // Add circle to the scene
            getChildren().addAll(circle);

            // Add circle to the map of agents
            agents.put(agent, circle);
        }
    }

    public void updateAgents(List<Agent> population) {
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
                blink(exposure);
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

        double exposureRadius = 5 + 20;

        Circle exposure = new Circle(x, y, exposureRadius);
        exposure.setTranslateX(x);
        exposure.setTranslateY(y);

        exposure.setStroke(Color.DARKRED);
        exposure.setFill(null);
        exposure.setOpacity(1);

        getChildren().add(exposure);
        sick.put(agent, exposure);
    }

    private void blink(Circle circle) {
        double currentOpacity = circle.getOpacity();

        double newOpacity;

        if (increaseOpacity) {
            newOpacity = currentOpacity + increment;
            if (newOpacity >= 1.0) {
                newOpacity = 1.0;
                increaseOpacity = false;
            } else {
                newOpacity = currentOpacity + increment;
            }
        } else {
            newOpacity = currentOpacity - increment;
            if (newOpacity <= 0.0) {
                newOpacity = 0.0;
                increaseOpacity = true;
            } else {
                newOpacity = currentOpacity - increment;
            }
        }
        circle.setOpacity(newOpacity);
    }
}

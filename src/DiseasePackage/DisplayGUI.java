package DiseasePackage;

import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class DisplayGUI extends GridPane {
    private List<Circle> agents;

    public DisplayGUI() {
        agents = new ArrayList<>();
    }

    public void updateAgents(List<Agent> population) {
        agents.clear();
        getChildren().clear();

        for (Agent agent : population) {
            double x = agent.getXPosition() * 25;
            double y = agent.getYPosition() * 25;

            Circle circle = new Circle(x, y, 10);
            circle.setTranslateX(x);
            circle.setTranslateY(y);

            if (agent.getState() == State.SICK)
                circle.setFill(Color.RED);
            else if (agent.getState() == State.VULNERABLE)
                circle.setFill(Color.GREEN);
            else if (agent.getState() == State.DEAD)
                circle.setFill(Color.GRAY);
            else if (agent.getState() == State.IMMUNE)
                circle.setFill(Color.BLUE);
            else
                circle.setFill(Color.PALETURQUOISE);

            // Add circle and text to the scene
            getChildren().addAll(circle);

            // Add circle to the list of agents
            agents.add(circle);
        }
    }

}

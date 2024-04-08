package DiseasePackage;

import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.List;

public class DisplayGUI extends GridPane {
    private List<Circle> agents;

    public DisplayGUI() {
        agents = new ArrayList<>();
        setMinSize(200, 200);
        setAlignment(Pos.CENTER);
    }

    public void initAgents(List<Agent> population) {
        agents.clear();
        for (Agent agent : population) {
            int x = agent.getXPosition() * 25;
            int y = agent.getYPosition() * 25;

            Circle circle = new Circle(x, y, 25);
            circle.setTranslateX(x);
            circle.setTranslateY(y);

            if (agent.getState() == State.SICK)
                circle.setFill(Color.RED);
            else if (agent.getState() == State.VULNERABLE)
                circle.setFill(Color.GREEN);
            else if (agent.getState() == State.DEAD)
                circle.setFill(Color.GRAY);
            else
                circle.setFill(Color.BLUE);
            agents.add(circle);
            add(circle, x, y);
        }
    }

}

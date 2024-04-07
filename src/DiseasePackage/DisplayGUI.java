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
        //setMinSize(200, 200);
        //setAlignment(Pos.CENTER);
    }

    public void initAgents(List<Agent> population) {
        agents.clear();
        for (Agent agent : population) {
            int x = agent.getXPosition() * 25;
            int y = agent.getYPosition() * 25;
            //System.out.println("Agent id: "+agent+" x:"+x+" y: "+y);

            Circle circle = new Circle(x, y, 15);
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



            // Add circle and text to the scene
            getChildren().addAll(circle);

            // Add circle to the list of agents
            agents.add(circle);
        }
    }

}

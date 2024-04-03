package DiseasePackage;

import java.util.ArrayList;
import java.util.List;

public class Space {
    private int width;
    private int height;
    private List<Agent> agents;
    public Space(int size) {
        this.width = size;
        this.height = size;
        agents = new ArrayList<>();
    }

    public void addAgent(Agent agent) {
        agents.add(agent);
    }

    public List<Agent> getAgents() {
        return agents;
    }

    public boolean isEmpty() {
        return agents.isEmpty();
    }
}

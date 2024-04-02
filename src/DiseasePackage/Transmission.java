package DiseasePackage;

public class Transmission {
    private final State state;
    private final Disease disease;
    public Transmission(State state, Disease disease) {
        this.state = state;
        this.disease = disease;
    }

    public State getState() {
        return state;
    }

    public Disease getDisease() {
        return disease;
    }
}

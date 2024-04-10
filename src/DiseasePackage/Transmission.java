package DiseasePackage;

public class Transmission {
    private State state;
    private Disease disease;
    private String parasite;
    public Transmission(String parasite) {
        this.parasite = parasite;
    }
    public Transmission(State state, Disease disease) {
        this.state = state;
        this.disease = disease;
    }

    public State getState() {
        return state;
    }

    public String getParasite() {
        return parasite;
    }

    public Disease getDisease() {
        return disease;
    }
}

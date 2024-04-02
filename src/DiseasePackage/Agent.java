package DiseasePackage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Agent implements Runnable {
    private int x;
    private int y;
    private int id;
    private State state;
    private Disease disease;
    private List<Agent> neighbors;
    private BlockingQueue<Transmission> queue;
    public Agent(int id) {
        this.id = id;
        this.neighbors = new ArrayList<>();
        this.queue = new LinkedBlockingQueue<>();
    }

    public Agent(int id, Disease disease) {
        this.id = id;
        this.disease = disease;
        this.neighbors = new ArrayList<>();
        this.queue = new LinkedBlockingQueue<>();
    }

    public State getState() {
        return state;
    }
    public void setState(State state) {
        this.state = state;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    private void findNeighbors() {
        neighbors.clear();

    }

    private void sendTransmission() {
        for (Agent neighbor : neighbors) {
            Transmission msg = new Transmission(state, disease);
            neighbor.receiveTransmission(msg);
        }
    }

    private void receiveTransmission(Transmission msg) {
        queue.offer(msg);
    }

    private void processTransmission(Transmission msg) {
    }

    @Override
    public void run() {
        while(!Thread.currentThread().isInterrupted()) {
            try {
                while (!queue.isEmpty()) {
                    Transmission msg = queue.take();
                    processTransmission(msg);
                }

                Thread.sleep(100);
            } catch (InterruptedException e) {
                System.out.println("Thread was interrupted");
                Thread.currentThread().interrupt();
            }
        }
    }
}

package DiseasePackage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class Agent implements Runnable {
    private double x;
    private double y;
    private double xDir;
    private double yDir;
    private final int id;
    private State state;
    private Disease disease;
    private long startTime;
    private List<Agent> neighbors;
    private BlockingQueue<Transmission> queue;
    public Agent(int id) {
        this.id = id;
        this.neighbors = new ArrayList<>();
        this.queue = new LinkedBlockingQueue<>();
    }

    public Agent(int id, Disease disease) {
        this.id = id;
        this.startTime = System.currentTimeMillis();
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
    public double getXPosition() {
        return x;
    }
    public double getYPosition() {
        return y;
    }
    public double getXDir() {
        return xDir;
    }
    public double getYDir() {
        return yDir;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
    public void setDir(double xDir, double yDir) {
        this.xDir = xDir;
        this.yDir = yDir;
    }

    public void reverseXDir() {
        this.xDir = -xDir;
    }
    public void reverseYDir() {
        this.yDir = -yDir;
    }

    //TODO Changed from a grid to a list
    public void setNeighbors(List<Agent> neighboringAgents) {
        neighbors.addAll(neighboringAgents);
        neighbors.remove(this); // Remove self from neighbors list
    }

    private void sendTransmission() {
        //TODO sync here
        synchronized(this) {
            for (Agent neighbor : neighbors) {
                if (state == State.SICK && neighbor.getState() == State.VULNERABLE) {
                    Transmission msg = new Transmission(state, disease);
                    System.out.println(this + " sent disease to " + neighbor);
                    neighbor.receiveTransmission(msg);
                }
            }
        }
    }

    private void receiveTransmission(Transmission msg) {
        //TODO sync here
        synchronized(this) {
            queue.add(msg);
            System.out.println(this + " received disease");
        }
    }

    private void processTransmission(Transmission msg) throws InterruptedException {
        //TODO sync here
        synchronized(this) {
            if (disease == null) {
                this.disease = msg.getDisease();
                System.out.println(this + " is in the process of getting infected");
                Thread.sleep(disease.getIncubationPeriod() * 1000L);
                setState(State.SICK);
                System.out.println(this + " is infected");
                startTime = System.currentTimeMillis();
            }
        }
    }

    private void tryRecovery() {
        double attempt = ThreadLocalRandom.current().nextDouble(0, 1);
        long sickTime = System.currentTimeMillis() - startTime;

        if (attempt <= disease.getRecoveryProbability() && sickTime >= disease.getSicknessTime() * 1000L) {
            setState(State.IMMUNE);
            System.out.println(this + " has recovered");
        } else if (sickTime >= disease.getSicknessTime() * 1000L){
            setState(State.DEAD);
            System.out.println(this + " has died");
        }
    }

    @Override
    public void run() {
        while(!Thread.currentThread().isInterrupted()) {
            try {
                if (state == State.SICK) {
                    Thread.sleep(disease.getIncubationPeriod() * 1000L);
                    tryRecovery();
                    sendTransmission();
                }
                if (state == State.VULNERABLE) {
                    while (!queue.isEmpty()) {
                        Transmission msg = queue.take();
                        processTransmission(msg);
                    }
                }

                Thread.sleep(100);
            } catch (InterruptedException e) {
                System.out.println("Thread was interrupted");
                Thread.currentThread().interrupt();
            }
        }
    }


    //TODO added to get ID to see what is in the circle
    public int getID(){
        return id;
    }

    @Override
    public String toString() {
        return "Agent " + id;
    }
}

package DiseasePackage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
    private final Set<Agent> neighbors;
    private BlockingQueue<Transmission> queue;
    public Agent(int id) {
        this.id = id;
        this.neighbors = new HashSet<>();
        this.queue = new LinkedBlockingQueue<>();
    }

    public Agent(int id, Disease disease) {
        this.id = id;
        this.startTime = System.currentTimeMillis();
        this.disease = disease;
        this.neighbors = new HashSet<>();
        this.queue = new LinkedBlockingQueue<>();
    }

    public State getState() {
        return state;
    }
    public void setState(State state) {
        this.state = state;
    }
    public Disease getDisease() {
        return disease;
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
    public void setNeighbors(Set<Agent> neighboringAgents) {
        neighbors.addAll(neighboringAgents);
    }

    private void sendTransmission() {
        //TODO sync here
        synchronized(this) {
            if (neighbors.isEmpty())
                return;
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
            if (msg.getParasite() != null) {
                System.out.println(this + " received brain-controlling parasite");
                state = State.UNDEAD;
            }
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

    private void becomeSick() {
        setState(State.SICK);
        startTime = System.currentTimeMillis();
    }

    private void tryRecovery() {
        double attempt = ThreadLocalRandom.current().nextDouble(0, 1);
        long sickTime = System.currentTimeMillis() - startTime;

        if (attempt <= disease.getRecoveryProbability() && sickTime >= disease.getSicknessTime() * 1000L) {
                setState(State.IMMUNE);
                System.out.println(this + " has recovered");
        } else if (attempt > disease.getRecoveryProbability() && sickTime >= disease.getSicknessTime() * 1000L) {
            setState(State.DEAD);
        }
    }

    @Override
    public void run() {
        while(!Thread.currentThread().isInterrupted()) {
            try {
                if (state == State.IMMUNE || state == State.DEAD) {
                    Thread.currentThread().interrupt();
                    return;
                }

                if (state == State.SICK) {
                    tryRecovery();
                    sendTransmission();
                }

                if (state == State.VULNERABLE && !queue.isEmpty()) {
                    Transmission msg = queue.take();
                    processTransmission(msg);
                }

            } catch (InterruptedException e) {
                System.out.println(this + " was interrupted");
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

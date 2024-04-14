package DiseasePackage;

import java.util.HashSet;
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
    private long startSick;
    private long startTime;
    private final Set<Agent> neighbors;
    private BlockingQueue<Transmission> queue;
    public Agent(int id) {
        this.id = id;
        this.startTime = System.currentTimeMillis();
        this.neighbors = new HashSet<>();
        this.queue = new LinkedBlockingQueue<>();
    }

    public Agent(int id, Disease disease) {
        this.id = id;
        this.startTime = System.currentTimeMillis();
        this.startSick = System.currentTimeMillis();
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

    public void setNeighbors(Set<Agent> neighboringAgents) {
        neighbors.addAll(neighboringAgents);
    }

    private void sendTransmission() throws InterruptedException {
        synchronized(this) {
            for (Agent neighbor : neighbors) {
                if (state == State.SICK && neighbor.getState() == State.VULNERABLE) {
                    Transmission msg = new Transmission(state, disease);
                    neighbor.receiveTransmission(msg);
                }
            }
        }
    }

    private void receiveTransmission(Transmission msg) {
        queue.add(msg);
    }

    private void processTransmission(Transmission msg) throws InterruptedException {
        synchronized(this) {
            this.disease = msg.getDisease();
            setState(State.INFECTED);
            startTime = System.currentTimeMillis();
        }
    }

    private void trySick() throws InterruptedException {
        long timeElapsed = System.currentTimeMillis() - startTime;
        if (timeElapsed >= disease.getIncubationPeriod() * 1000L) {
            setState(State.SICK);
            startSick = System.currentTimeMillis();
        }
    }
    private void tryRecovery() throws InterruptedException {
        double attempt = ThreadLocalRandom.current().nextDouble(0, 1);
        long sickTime = System.currentTimeMillis() - startSick;

        if (sickTime >= disease.getSicknessTime() * 1000L) {
            if (attempt > disease.getRecoveryProbability()) {
                setState(State.IMMUNE);
            } else {
                setState(State.DEAD);
            }
        }
    }

    @Override
    public void run() {
        while(!Thread.currentThread().isInterrupted()) {
            try {
                if (state == State.IMMUNE || state == State.DEAD) {
                    Thread.currentThread().interrupt();
                    return;
                } else if (state == State.SICK) {
                    tryRecovery();
                    sendTransmission();

                } else if (state == State.INFECTED) {
                    trySick();
                } else if (state == State.VULNERABLE && !queue.isEmpty()) {
                    Transmission msg = queue.take();
                    processTransmission(msg);
                }

                Thread.sleep(100);
            } catch (InterruptedException e) {
                System.out.println(this + " was interrupted");
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public String toString() {
        return "Agent " + id;
    }
}

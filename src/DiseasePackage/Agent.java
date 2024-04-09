package DiseasePackage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class Agent implements Runnable {
    private int x;
    private int y;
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
        this.queue = new LinkedBlockingQueue<>(1);
    }

    public State getState() {
        return state;
    }
    public void setState(State state) {
        this.state = state;
    }
    public int getXPosition() {
        return x;
    }
    public int getYPosition() {
        return y;
    }
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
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
            this.disease = msg.getDisease();

            System.out.println(this + " is in the process of getting infected");
            Thread.sleep(disease.getIncubationPeriod() * 1000L);
            setState(State.SICK);
            startTime = System.currentTimeMillis();
            //System.out.println("Print start time: "+startTime);
        }
    }

    private void tryRecovery() {
        double attempt = ThreadLocalRandom.current().nextDouble(0, 1);
        long sickTime = System.currentTimeMillis() - startTime;

        System.out.println(this+" is in recovery Method");
        if (attempt <= disease.getRecoveryProbability() && sickTime >= disease.getSicknessTime()) {
            setState(State.IMMUNE);
            System.out.println(this + " has recovered");
        } else if(sickTime >= disease.getSicknessTime() && state == State.SICK) {
            setState(State.DEAD);
            System.out.println(this + " has died");
        }
    }

    int count = 0;
    @Override
    public void run() {
        //System.out.println("Times through simulation: "+count);
        while(!Thread.currentThread().isInterrupted()) {
            try {
                if (state == State.SICK) {
                    Thread.sleep(disease.getIncubationPeriod() * 1000L);
                    sendTransmission();
                    tryRecovery();
                } else if (state == State.VULNERABLE) {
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
            count++;
            //System.out.println("count is: "+count);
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

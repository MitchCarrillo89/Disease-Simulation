package DiseasePackage;

import java.io.*;
import java.util.*;

public class Parser {
    private int x;
    private int y;
    private int exposureDist;
    private int incubationPeriod;
    private int sicknessTime;
    private double recoveryProb;
    private int numAgents;
    private int sickAgents;
    private int immuneAgents;
    public Population readConfigFile(String file) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                getClass().getResourceAsStream("/" + file)))) {

            Map<Integer, String> lines = new HashMap<>();
            int readState = 0;

            String line;
            while ((line = reader.readLine()) != null) {
                lines.put(readState, line);
                readState++;
            }

            return parseInfo(lines);

        } catch (NullPointerException e) {
            System.out.println("File not found");
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("Error while reading file");
            throw new RuntimeException(e);
        }
    }

    private Population parseInfo(Map<Integer, String> info) {
        try {
            String[] dimension = info.get(0).split(" ");
            x = Integer.parseInt(dimension[0]);
            y = Integer.parseInt(dimension[1]);
            System.out.println("Width: " + x + ", Height: " + y);

            exposureDist = Integer.parseInt(info.get(1));
            System.out.println("Exposure distance: " + exposureDist);
            incubationPeriod = Integer.parseInt(info.get(2));
            System.out.println("Incubation period: " + incubationPeriod);
            sicknessTime = Integer.parseInt(info.get(3));
            System.out.println("Sickness time: " + sicknessTime);
            recoveryProb = Double.parseDouble(info.get(4));
            System.out.println("Recovery probability " + recoveryProb);

            String[] initialPos = info.get(5).split(" ");
            if (initialPos.length == 1) {
                numAgents = Integer.parseInt(initialPos[0]);
                System.out.println("Random arrangment of " + numAgents + " agents");
            } else {
                System.out.println("Unrecognized position specification");
            }

            sickAgents = Integer.parseInt(info.get(6));
            System.out.println("Number of initial sick: " + sickAgents);

            immuneAgents = Integer.parseInt(info.get(7));
            System.out.println("Number of initial immune: " + immuneAgents);

        } catch (Exception e) {
            System.out.println("Unrecognized config file specification");
            return null;
        }
        return new Population(numAgents, sickAgents, immuneAgents, exposureDist, incubationPeriod, recoveryProb, sicknessTime, x, y);
    }
}

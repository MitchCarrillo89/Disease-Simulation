package DiseasePackage;

import java.io.*;
import java.util.*;

public class Parser {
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
            int x;
            if (info.get(0).isEmpty()) {
                x = 200;
            } else {
                x = Integer.parseInt(dimension[0]);
            }

            int y;
            if (info.get(0).isEmpty() || dimension.length < 2) {
                y = 200;
            } else {
                y = Integer.parseInt(dimension[1]);
            }
            System.out.println("Width: " + x + ", Height: " + y);

            int exposureDist;
            if (info.get(1).isEmpty()) {
                exposureDist = 20;
            } else {
                exposureDist =Integer.parseInt(info.get(1));
            }
            System.out.println("Exposure distance: " + exposureDist);

            int incubationPeriod;
            if (info.get(2).isEmpty()) {
                incubationPeriod = 5;
            } else {
                incubationPeriod = Integer.parseInt(info.get(2));
            }
            System.out.println("Incubation period: " + incubationPeriod);

            int sicknessTime;
            if (info.get(3).isEmpty()) {
                sicknessTime = 10;
            } else {
                sicknessTime = Integer.parseInt(info.get(3));
            }
            System.out.println("Sickness time: " + sicknessTime);

            double recoveryProb;
            if (info.get(4).isEmpty()) {
                recoveryProb = 0.95;
            } else {
                recoveryProb = Double.parseDouble(info.get(4));
            }
            System.out.println("Recovery probability " + recoveryProb);

            int numAgents;
            String[] initialPos = info.get(5).split(" ");

            if (initialPos.length == 1 && !initialPos[0].isEmpty()) {
                numAgents = Integer.parseInt(initialPos[0]);
                System.out.println("Random arrangement of " + numAgents + " agents");
            } else {
                System.out.println("Unrecognized position specification");
                numAgents = 100;
            }

            int sickAgents;
            if (info.get(6).isEmpty()) {
                sickAgents = 1;
            } else {
                sickAgents = Integer.parseInt(info.get(6));
            }
            System.out.println("Number of initial sick: " + sickAgents);

            int immuneAgents;
            if (info.get(7).isEmpty()) {
                immuneAgents = 0;
            } else {
                immuneAgents = Integer.parseInt(info.get(7));
            }
            System.out.println("Number of initial immune: " + immuneAgents);

            return new Population(numAgents, sickAgents, immuneAgents, exposureDist, incubationPeriod, recoveryProb, sicknessTime, x, y);

        } catch (Exception e) {
            System.out.println("Unrecognized config file specification");
            return null;
        }
    }
}

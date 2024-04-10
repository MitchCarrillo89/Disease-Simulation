package DiseasePackage;

import java.io.*;
import java.util.*;

public class Parser {
    public void readConfigFile(String file) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                getClass().getResourceAsStream("/" + file)))) {

            Map<Integer, String> lines = new HashMap<>();
            int readState = 0;

            String line;
            while ((line = reader.readLine()) != null) {
                lines.put(readState, line);
                readState++;
            }

            parseInfo(lines);

        } catch (NullPointerException e) {
            System.out.println("File not found");
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("Error while reading file");
            throw new RuntimeException(e);
        }
    }

    private void parseInfo(Map<Integer, String> info) {
        try {
            String[] dimension = info.get(0).split(" ");
            int x = Integer.parseInt(dimension[0]);
            int y = Integer.parseInt(dimension[1]);
            System.out.println("Width: " + x + ", Height: " + y);

            int exposureDist = Integer.parseInt(info.get(1));
            System.out.println("Exposure distance: " + exposureDist);
            int incubationPeriod = Integer.parseInt(info.get(2));
            System.out.println("Incubation period: " + incubationPeriod);
            int sicknessTime = Integer.parseInt(info.get(3));
            System.out.println("Sickness time: " + sicknessTime);
            double recoveryProb = Double.parseDouble(info.get(4));
            System.out.println("Recovery probability " + recoveryProb);

            int rows;
            int cols;
            int numAgents;

            String[] initialPos = info.get(5).split(" ");
            if (initialPos.length == 1) {
                numAgents = Integer.parseInt(initialPos[0]);
                System.out.println("Random arrangment of " + numAgents + " agents");
            } else if (initialPos.length == 2) {
                rows = Integer.parseInt(initialPos[0]);
                cols = Integer.parseInt(initialPos[1]);
                System.out.println("Rectangular grid of " + rows + " rows and " + cols + " cols");
            } else if (initialPos.length == 3) {
                rows = Integer.parseInt(initialPos[0]);
                cols = Integer.parseInt(initialPos[1]);
                numAgents = Integer.parseInt(initialPos[2]);
                System.out.println("Random grid of " + rows + " rows and " + cols + " cols with " + numAgents + " agents");
            } else {
                System.out.println("Unrecognized position specification");
            }

            int sickAgent = Integer.parseInt(info.get(6));
            System.out.println("Number of initial sick: " + sickAgent);

            int immuneAgent = Integer.parseInt(info.get(7));
            System.out.println("Number of initial immune: " + immuneAgent);

        } catch (Exception e) {
            System.out.println("Unrecognized config file specification");
        }
    }
}

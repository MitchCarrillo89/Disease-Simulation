package DiseasePackage;

import DiseasePackage.simulation.Population;

import java.io.*;
import java.util.*;

/**
 * A class responsible for parsing configuration files and creating a Population object
 * based on the configuration parameters specified in the file.
 */
public class Parser {

    /**
     * Reads a configuration file and creates a Population object based on the parameters specified in the file.
     *
     * @param file the name of the configuration file to be read
     * @return a Population object representing the configuration specified in the file
     * @throws RuntimeException if the file is not found or an error occurs while reading the file
     */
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

    public Population loadConfigFile(String file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            Map<Integer, String> lines = new HashMap<>();
            int readState = 0;

            String line;
            while ((line = reader.readLine()) != null) {
                lines.put(readState, line);
                readState++;
            }

            return parseInfo(lines);

        } catch (FileNotFoundException e) {
            System.out.println("File not found");
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("Error while reading file");
            throw new RuntimeException(e);
        }
    }

    /**
     * Parses the information from a map of strings and creates a Population object
     * based on the parsed parameters.
     *
     * @param info a map of integers to strings representing the configuration file lines
     * @return a Population object based on the parsed parameters or null if there was an error parsing the file
     */
    private Population parseInfo(Map<Integer, String> info) {
        try {
            // Parse the first line to get the width and height of the simulation area
            String[] dimension = info.get(0).split(" ");
            int width;
            if (info.get(0).isEmpty()) {
                width = 200;
            } else {
                width = Integer.parseInt(dimension[0]);
            }

            int height;
            if (info.get(0).isEmpty() || dimension.length < 2) {
                height = 200;
            } else {
                height = Integer.parseInt(dimension[1]);
            }
            System.out.println("Width: " + width + ", Height: " + height);

            // Parse the exposure distance from the second line
            int exposureDist;
            if (info.get(1).isEmpty()) {
                exposureDist = 20;
            } else {
                exposureDist = Integer.parseInt(info.get(1));
            }
            System.out.println("Exposure distance: " + exposureDist);

            // Parse the incubation period from the third line
            int incubationPeriod;
            if (info.get(2).isEmpty()) {
                incubationPeriod = 5;
            } else {
                incubationPeriod = Integer.parseInt(info.get(2));
            }
            System.out.println("Incubation period: " + incubationPeriod);

            // Parse the sickness time from the fourth line
            int sicknessTime;
            if (info.get(3).isEmpty()) {
                sicknessTime = 10;
            } else {
                sicknessTime = Integer.parseInt(info.get(3));
            }
            System.out.println("Sickness time: " + sicknessTime);

            // Parse the recovery probability from the fifth line
            double recoveryProb;
            if (info.get(4).isEmpty()) {
                recoveryProb = 0.95;
            } else {
                recoveryProb = Double.parseDouble(info.get(4));
            }
            System.out.println("Recovery probability: " + recoveryProb);

            // Parse the number of agents and their arrangement from the sixth line
            int numAgents;
            String[] initialPos = info.get(5).split(" ");

            if (initialPos.length == 1 && !initialPos[0].isEmpty()) {
                numAgents = Integer.parseInt(initialPos[0]);
                System.out.println("Random arrangement of " + numAgents + " agents");
            } else {
                System.out.println("Unrecognized position specification");
                numAgents = 100;
            }

            // Parse the number of initial sick agents from the seventh line
            int sickAgents;
            if (info.get(6).isEmpty()) {
                sickAgents = 1;
            } else {
                sickAgents = Integer.parseInt(info.get(6));
            }
            System.out.println("Number of initial sick agents: " + sickAgents);

            // Parse the number of initial immune agents from the eighth line
            int immuneAgents;
            if (info.get(7).isEmpty()) {
                immuneAgents = 0;
            } else {
                immuneAgents = Integer.parseInt(info.get(7));
            }
            System.out.println("Number of initial immune agents: " + immuneAgents);

            // Create and return a new Population object based on the parsed parameters
            return new Population(numAgents, sickAgents, immuneAgents, exposureDist, incubationPeriod, recoveryProb, sicknessTime, width, height);

        } catch (Exception e) {
            System.out.println("Unrecognized config file specification");
            return null;
        }
    }
}


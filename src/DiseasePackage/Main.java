package DiseasePackage;

import DiseasePackage.simulation.Population;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Main class of the program. Holds the main method to run the simulation
 */
public class Main extends Application {
    private long startTime;
    private Population population;

    /**
     * Starts the application and initializes the primary stage.
     *
     * @param primaryStage The primary stage for this application.
     */
    @Override
    public void start(Stage primaryStage) {
        ProgressIndicator progress = new ProgressIndicator();
        progress.setMaxSize(100, 100);
        Scene loading = new Scene(new StackPane(progress), 200, 200);
        primaryStage.setScene(loading);

        primaryStage.setTitle("loading...");
        primaryStage.show();

        Thread initializationThread = getThread(primaryStage);
        initializationThread.start();

    }

    /**
     * Initializes a new thread with a task for setting up the population/program
     * If the task fails, exit the program
     * @param primaryStage the primary stage of the application
     * @return the initialization thread
     */
    private Thread getThread(Stage primaryStage) {
        Task<Void> initProgram = new Task<>() {
            @Override
            protected Void call() {
                initPopulation(primaryStage);
                return null;
            }
        };

        initProgram.setOnFailed(event -> {
            // Handle initialization failure
            System.err.println("Initialization failed: " + initProgram.getException().getMessage());
            primaryStage.close();
        });

        Thread initializationThread = new Thread(initProgram);
        initializationThread.setDaemon(true);
        return initializationThread;
    }

    /**
     * Initializes a new population from parsing in the command line args
     * Sets up the simulation scene according to the population
     * @param primaryStage the primary stage of the application
     */
    private void initPopulation(Stage primaryStage) {
        // Check if command-line parameters are provided
        if (getParameters().getRaw().isEmpty()) {
            // If no parameters are provided, print an error message
            System.out.println("Please input a file name");
            // Exit the method since the file name is required
            return;
        } else {
            // Retrieve the first command-line argument (the file name)
            String file = getParameters().getRaw().getFirst();

            // Create a Parser instance to read the configuration file
            Parser parser = new Parser();

            // Read the configuration file and initialize the population list
            population = parser.readConfigFile(file);
            Platform.runLater(() -> {
                try {
                    initScene(primaryStage);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        // Check if the population data was successfully loaded
        if (population == null) {
            // If the population data is null (failed to load), print an error message
            System.out.println("Could not run program");
            // Exit the method since the program cannot continue without valid population data
        }
    }

    /**
     * Initializes the scene and its components for the simulation
     * @param primaryStage the primary stage of the application
     * @throws InterruptedException if the thread managing the simulation is interrupted during the reset process
     */
    private void initScene(Stage primaryStage) throws InterruptedException {
        // Define the screen width and height for the application
        int SCREEN_SIZE_WIDTH = 1000;
        int SCREEN_SIZE_HEIGHT = 650;

        // Create a new pane to hold the UI components
        Pane pane = new Pane();
        // Create a new scene using the pane with specified width and height
        Scene scene = new Scene(pane, SCREEN_SIZE_WIDTH, SCREEN_SIZE_HEIGHT);

        // Create a new GridPane layout with specified number of rows and columns
        GridPane display = new GridPane(10, 10);

        // Create a NumberAxis for the x-axis (time) and set its label
        AreaChart<Number, Number> chart = getAreaChart();

        // Create a data series for sick agents and set its name
        XYChart.Series<Number, Number> sick = new XYChart.Series<>();
        sick.setName("sick agents");

        // Create a data series for healthy agents and set its name
        XYChart.Series<Number, Number> healthy = new XYChart.Series<>();
        healthy.setName("healthy agents");

        // Add the data series for sick and healthy agents to the chart
        chart.getData().addAll(sick, healthy);

        // Create a VBox layout to hold buttons, aligned at the bottom center
        VBox buttons = new VBox();
        buttons.setAlignment(Pos.BOTTOM_CENTER);

        // Create a button for restarting the simulation
        Button restart = new Button("restart");

        // Set an event handler for the restart button to handle restarting the simulation
        restart.setOnMouseClicked(event -> {
            try {
                handleRestart(sick, healthy, population);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        // Create a button for saving a custom config file
        Button save = getSave(primaryStage);

        // Create a button for loading in a config file
        Button load = getLoad(primaryStage);

        // Add restart, save, and load buttons to the VBox buttons layout
        buttons.getChildren().addAll(restart, save, load);

        // Add the chart to the display grid in the first cell (0, 0)
        display.add(chart, 0, 0);

        // Add the DisplayGUI (the graphical interface for the population) to the display grid in the second cell (1, 0)
        display.add(population.getDisplayGUI(), 1, 0);

        // Add the filed display to the display grid in the third cell (0, 1)
        display.add(population.getFileDisplay(), 0, 1);

        // Add the agent history visualization to the display grid in the fourth cell (1, 1)
        display.add(population.getAgentHistory(), 1, 1);

        // Add the buttons VBox layout to the display grid in the fifth cell (0, 2)
        display.add(buttons, 0, 2);

        // Add the entire display grid pane to the main pane
        pane.getChildren().addAll(display);

        // Set the scene of the primary stage to the scene containing the pane
        primaryStage.setScene(scene);

        // Set the title of the primary stage to "disease simulation"
        primaryStage.setTitle("disease simulation");

        // Show the primary stage to make it visible to the user
        primaryStage.show();

        // Start the population's simulation process
        population.start();

        // Record the current system time as the start time of the simulation
        startTime = System.currentTimeMillis();

        // Create an AnimationTimer that repeatedly updates the population and data
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Update the population state
                population.updatePopulation();

                // Update the data series (sick and healthy agents) for visualization
                updateData(sick, healthy, population);
            }
        };

        // Start the animation timer
        timer.start();

        // Set an event handler to stop the population simulation and close the primary stage when the window is closed
        primaryStage.setOnCloseRequest(e -> {
            population.stop();
            timer.stop();
            primaryStage.close();
        });
    }

    /**
     * Initializes a new save button and its mouse click handler
     * The button saves the custom config file as a text file in the resources dir
     * @param primaryStage the primary stage for this application
     * @return the save button
     */
    private Button getSave(Stage primaryStage) {
        Button save = new Button("save");

        save.setOnMouseClicked(event -> {
            FileChooser fileChooser = new FileChooser();
            String path = System.getProperty("user.dir");
            File resourcesFile = new File(path + "/resources");
            fileChooser.setInitialDirectory(resourcesFile);

            FileChooser.ExtensionFilter extensionFilter =
                    new FileChooser.ExtensionFilter("txt files (*.txt)", "*.txt");
            fileChooser.getExtensionFilters().add(extensionFilter);
            File file = fileChooser.showSaveDialog(primaryStage);

            if (file != null) {
                saveFile(population.getFileDisplay().getText(), file);
            }
        });
        return save;
    }

    /**
     * Initializes a new load button and its mouse click handler
     * The button loads in a config file from the resources dir and runs it
     * @param primaryStage the primary stage for this application
     * @return the load button
     */
    private Button getLoad(Stage primaryStage) {
        Button load = new Button("load");

        load.setOnMouseClicked(event -> {
            FileChooser fileChooser = new FileChooser();
            String path = System.getProperty("user.dir");
            File resourcesFile = new File(path + "/resources");
            fileChooser.setInitialDirectory(resourcesFile);

            File file = fileChooser.showOpenDialog(primaryStage);

            if (file != null) {
                population.stop();
                primaryStage.close();
                runFromNewFile(file.getName(), primaryStage);
            }
        });
        return load;
    }

    /**
     * Parses in the values from the new loaded config file
     * Creates a new population from the values and runs a new sim
     * @param file the file to be read from
     * @param primaryStage the primary stage for this application
     */
    private void runFromNewFile(String file, Stage primaryStage) {
        Parser parser = new Parser();
        // Read the configuration file and initialize the population list
        population = parser.readConfigFile(file);
        Platform.runLater(() -> {
            try {
                initScene(primaryStage);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        // Check if the population data was successfully loaded
        if (population == null) {
            // If the population data is null (failed to load), print an error message
            System.out.println("Could not run program");
            // Exit the method since the program cannot continue without valid population data
        }
    }

    /**
     * Initializes a new area chart representing the growth of illness
     * x-axis represents the time in sec
     * y-axis represents the number of agents
     * @return area chart representing the growth of illness
     */
    private static AreaChart<Number, Number> getAreaChart() {
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("time (sec)");

        // Create a NumberAxis for the y-axis (agents count) and set its label and tick unit
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("agents");
        yAxis.setTickUnit(2);

        // Create an AreaChart with the defined x-axis and y-axis
        AreaChart<Number, Number> chart = new AreaChart<>(xAxis, yAxis);

        // Disable symbol creation for chart points
        chart.setCreateSymbols(false);
        return chart;
    }

    /**
     * Updates the data series for sick and healthy agents for visualization.
     * This method is called periodically to add data points to the XYChart series
     * for sick and healthy agents based on the current state of the population.
     *
     * @param sick The XYChart series for sick agents.
     * @param healthy The XYChart series for healthy agents.
     * @param population The population object containing data about the agents.
     */
    private void updateData(XYChart.Series<Number, Number> sick, XYChart.Series<Number, Number> healthy, Population population) {
        // Only update data if the simulation is not paused
        if (population.getRunning().get()) {
            // Retrieve the number of sick and healthy agents from the population
            int numSick = population.getSick();
            int numHealthy = population.getHealthy();

            // Calculate the elapsed time since the start of the simulation in seconds
            long currentTime = System.currentTimeMillis();
            double elapsed = (currentTime - startTime) / 1000.0;

            // Add data points to the sick and healthy series based on the current elapsed time
            sick.getData().add(new XYChart.Data<>(elapsed, numSick));
            healthy.getData().add(new XYChart.Data<>(elapsed, numHealthy));
        }
    }

    /**
     * Handles the restart functionality for the simulation.
     * This method clears the data from the provided XYChart series for sick and healthy agents,
     * resets the paused state of the simulation, resets the population to its initial state,
     * and updates the start time for the simulation.
     *
     * @param sick The XYChart.Series representing the data for sick agents in the chart.
     * @param healthy The XYChart.Series representing the data for healthy agents in the chart.
     * @param population The Population instance representing the current state of the simulation.
     * @throws InterruptedException if the thread managing the simulation is interrupted during the reset process.
     */
    private void handleRestart(XYChart.Series<Number, Number> sick, XYChart.Series<Number, Number> healthy, Population population) throws InterruptedException {
        // Clear the data from the sick and healthy agent series
        sick.getData().clear();
        healthy.getData().clear();

        // Reset the population to its initial state
        population.reset();

        // Update the start time for the simulation
        startTime = System.currentTimeMillis();
    }

    /**
     * Writes the contents to a file
     * @param content the file's contents
     * @param file the file to be written
     */
    private void saveFile(String content, File file) {
        try {
            FileWriter fileWriter = new FileWriter(file);
            fileWriter.write(content);
            fileWriter.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * The main method is the entry point of the application. It is responsible for launching
     * the JavaFX application by calling the `launch` method, passing in the command-line arguments.
     *
     * @param args An array of command-line arguments passed to the application.
     */
    public static void main(String[] args) {
        // Launch the JavaFX application with the provided command-line arguments
        launch(args);
    }

}

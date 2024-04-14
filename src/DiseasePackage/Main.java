package DiseasePackage;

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
import javafx.stage.Stage;


public class Main extends Application {
    private long startTime;
    private Population population;
    private boolean isPaused = false;

    /**
     * Starts the application and initializes the primary stage.
     *
     * @param primaryStage The primary stage for this application.
     * @throws InterruptedException If the thread is interrupted.
     */
    @Override
    public void start(Stage primaryStage) throws InterruptedException {
        ProgressIndicator progress = new ProgressIndicator();
        progress.setMaxSize(100, 100);
        Scene loading = new Scene(new StackPane(progress), 200, 200);
        primaryStage.setScene(loading);

        primaryStage.setTitle("loading...");
        primaryStage.show();

        Task<Void> initProgram = new Task<>() {
            @Override
            protected Void call() throws Exception {
                initPopulation(primaryStage);
                return null;
            }
        };

        initProgram.setOnFailed(event -> {
            // Handle initialization failure
            System.err.println("Initialization failed: " + initProgram.getException().getMessage());
        });

        Thread initializationThread = new Thread(initProgram);
        initializationThread.setDaemon(true);
        initializationThread.start();

    }

    private void initPopulation(Stage primaryStage) {
        // Check if command-line parameters are provided
        if (getParameters().getRaw().isEmpty()) {
            // If no parameters are provided, print an error message
            System.out.println("Please input a file name");
            // Exit the method since the file name is required
            return;
        } else {
            // Retrieve the first command-line argument (the file name)
            String file = getParameters().getRaw().get(0);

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
    private void initScene(Stage primaryStage) throws InterruptedException {
        // Define the screen width and height for the application
        int SCREEN_SIZE_WIDTH = 500;
        int SCREEN_SIZE_HEIGHT = 500;

        // Create a new pane to hold the UI components
        Pane pane = new Pane();
        // Create a new scene using the pane with specified width and height
        Scene scene = new Scene(pane, SCREEN_SIZE_WIDTH + 500, SCREEN_SIZE_HEIGHT);

        // Create a new GridPane layout with specified number of rows and columns
        GridPane display = new GridPane(10, 10);

        // Create a NumberAxis for the x-axis (time) and set its label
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

        // Create a button for pausing the simulation
        Button pause = new Button("pause");

        // Create a button for restarting the simulation
        Button restart = new Button("restart");

        // Set an event handler for the pause button to handle pausing the simulation
        pause.setOnMouseClicked(event -> {
            handlePause(population, pause);
        });

        // Set an event handler for the restart button to handle restarting the simulation
        restart.setOnMouseClicked(event -> {
            try {
                handleRestart(sick, healthy, population);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        // Add pause button, a region for spacing, and restart button to the VBox buttons layout
        buttons.getChildren().addAll(pause, new Region(), restart);

        // Add the chart to the display grid in the first cell (0, 0)
        display.add(chart, 0, 0);

        // Add the DisplayGUI (the graphical interface for the population) to the display grid in the second cell (1, 0)
        display.add(population.getDisplayGUI(), 1, 0);

        // Add the buttons VBox layout to the display grid in the third cell (0, 1)
        display.add(buttons, 0, 1);

        // Add the agent history visualization to the display grid in the fourth cell (1, 1)
        display.add(population.getAgentHistory(), 1, 1);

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
            primaryStage.close();
        });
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
        if (!isPaused) {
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
     * Handles the pause and play functionality for the simulation.
     * This method toggles the paused state of the simulation based on the current state,
     * updating the button text to reflect the new state and calling the appropriate method
     * in the `Population` class to pause or resume the simulation.
     *
     * @param population The `Population` instance that represents the current state of the simulation.
     * @param pause The `Button` instance representing the pause/play button in the user interface.
     */
    private void handlePause(Population population, Button pause) {
        // Check if the simulation is currently paused
        if (isPaused) {
            // If paused, change the button text to "pause" and resume the simulation
            pause.setText("pause");
            isPaused = false;
            population.resume();
        } else {
            // If not paused, change the button text to "play" and pause the simulation
            pause.setText("play");
            isPaused = true;
            population.pause();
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

        // Set the paused state to false to resume the simulation
        isPaused = false;

        // Reset the population to its initial state
        population.reset();

        // Update the start time for the simulation
        startTime = System.currentTimeMillis();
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

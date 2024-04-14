package DiseasePackage;

import javafx.application.Platform;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * A class representing an agent history log in a simulation.
 * This class logs events and changes in the state of an agent over time
 * and displays them in a scrollable text area.
 */
public class AgentHistory extends VBox {

    private final TextArea log;
    private long startTime;

    /**
     * Constructs a new AgentHistory instance.
     * Initializes the log text area, setting it to non-editable, and adds an initial entry indicating the program start.
     * Sets the start time of the log as the current system time.
     * Configures the log text area within a scroll pane and adds it to the VBox.
     */
    public AgentHistory() {
        log = new TextArea();
        log.setEditable(false);

        log.setText("program start \n");
        startTime = System.currentTimeMillis();

        ScrollPane scrollPane = new ScrollPane(log);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        scrollPane.pannableProperty().set(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        getChildren().add(scrollPane);
    }

    /**
     * Adds a new log entry to the agent history.
     * The entry includes a timestamp indicating the time elapsed since the start of the program.
     *
     * @param entry The log entry to be added.
     */
    public void addLogEntry(String entry) {
        long elapsedTime = System.currentTimeMillis() - startTime;

        long secs = elapsedTime / 1000;
        long min = secs / 60;
        long sec = secs % 60;

        String timeSet = String.format("%02d:%02d", min, sec);

        // Runs the code on the JavaFX application thread
        Platform.runLater(() -> {
            log.appendText("Time: " + timeSet + " | " + entry + "\n");
        });
    }

    /**
     * Clears the log and resets the starting time to the current system time.
     * Also logs a new entry indicating the program start.
     */
    public void clearLog() {
        log.clear();
        startTime = System.currentTimeMillis();
        addLogEntry("program start");
    }

}

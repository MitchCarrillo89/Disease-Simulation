package DiseasePackage;

import javafx.application.Platform;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AgentHistory extends VBox {

    private final TextArea log;
    private long startTime;

    public AgentHistory() {
        log = new TextArea();
        log.setEditable(false);

        log.setText("simulation start \n");
        startTime = System.currentTimeMillis();

        ScrollPane scrollPane = new ScrollPane(log);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        scrollPane.pannableProperty().set(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        getChildren().add(scrollPane);
    }

    public void addLogEntry(String entry) {
        long elapsedTime = System.currentTimeMillis() - startTime;

        long mins = (elapsedTime/1000)/60;
        long secs = (elapsedTime/1000) % 60;
        long millis = elapsedTime % 1000;

        String timeSet = String.format("%02d:%02d:%03d", mins, secs, millis);

        Platform.runLater(() -> {
            log.appendText("Time: " + timeSet + " | " + entry + "\n");
        });
    }

    public void clearLog() {
        log.clear();
        startTime = System.currentTimeMillis();
        addLogEntry("simulation start");
    }

}

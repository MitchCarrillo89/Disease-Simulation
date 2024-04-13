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

    public void addLogEntry(String entry) {
        long elapsedTime = System.currentTimeMillis() - startTime;

        long secs = elapsedTime / 1000;
        long min = secs/60;
        long sec = secs & 60;

        String timeSet = String.format("%02d:%02d", min, sec);

        Platform.runLater(() -> {
            log.appendText("Time: " + timeSet + " | " + entry + "\n");
        });
    }

    public void clearLog() {
        log.clear();
        startTime = System.currentTimeMillis();
        addLogEntry("program start");
    }

}

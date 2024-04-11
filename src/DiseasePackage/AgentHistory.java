package DiseasePackage;

import javafx.application.Platform;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public class AgentHistory extends VBox {

    private TextArea log;

    public AgentHistory() {
        log = new TextArea();
        log.setEditable(false);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);

        getChildren().add(scrollPane);
    }

    public void addLogEntry(String entry) {
        Platform.runLater(() -> {
            log.appendText(entry + "\n");
        });
    }

}

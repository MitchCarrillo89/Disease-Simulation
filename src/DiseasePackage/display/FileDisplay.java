package DiseasePackage.display;

import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

/**
 * Class to display the config file on to the gui with a VBox.
 * Allows the user to customize the config file parameters
 */

public class FileDisplay extends VBox {
    private final TextArea fileConfig;
    private final int width;
    private final int height;
    private final int exposureDist;
    private final int incubation;
    private final int sickTime;
    private final double recoveryProb;
    private final int numAgents;
    private final int sickAgents;
    private final int immuneAgents;

    /**
     * Constructs a new FileDisplay object with a textarea and scroll pane
     * Sets up the content of the textarea according to the following params
     * @param width width from config file
     * @param height height from config file
     * @param exposureDist exposure distance from config file
     * @param incubation incubation period from config file
     * @param sickTime sickness time from config file
     * @param recoveryProb recovery probability from config file
     * @param numAgents number of agents from config file
     * @param sick number of sick agents from config file
     * @param immune number of immune agents from config file
     */
    public FileDisplay(int width, int height, int exposureDist, int incubation, int sickTime,
                       double recoveryProb, int numAgents, int sick, int immune) {

        this.width = width;
        this.height = height;
        this.exposureDist = exposureDist;
        this.incubation = incubation;
        this.sickTime = sickTime;
        this.recoveryProb = recoveryProb;
        this.numAgents = numAgents;
        sickAgents = sick;
        immuneAgents = immune;

        fileConfig = new TextArea();
        fileConfig.setEditable(true);
        setInitialText();

        ScrollPane scrollPane = new ScrollPane(fileConfig);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        scrollPane.pannableProperty().set(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        getChildren().add(scrollPane);
    }

    /**
     * Sets the initial config file values on to the display
     */
    private void setInitialText() {
        fileConfig.appendText(width + " " + height + "\n");
        fileConfig.appendText(exposureDist + "\n");
        fileConfig.appendText(incubation + "\n");
        fileConfig.appendText(sickTime + "\n");
        fileConfig.appendText(recoveryProb + "\n");
        fileConfig.appendText(numAgents + "\n");
        fileConfig.appendText(sickAgents + "\n");
        fileConfig.appendText(immuneAgents + "\n");
    }

    /**
     * Get the text of the display
     * @return the display's contents as a string
     */
    public String getText() {
        return fileConfig.getText();
    }
}

package DiseasePackage;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws InterruptedException {
        Pane pane = new Pane();
        Scene scene = new Scene(pane, 500, 500);

        Population population = new Population(5, 1, 20, 5, 0.95, 10, 4, 4);

        pane.getChildren().add(population.getDisplayGUI());
        primaryStage.setScene(scene);
        primaryStage.setTitle("disease simulation");
        primaryStage.show();

        population.start();
    }
    public static void main(String[] args) {
        if (args[0] == null) {
            System.out.println("Please input a file name");
            return;
        }

        String file = args[0];
        Parser parser = new Parser();
        parser.readConfigFile(file);

        launch(args);
    }
}

package DiseasePackage;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;



public class Main extends Application {
    private final int SCREEN_SIZE_WIDTH = 550;
    private final int SCREEN_SIZE_HEIGHT = 550;
    @Override
    public void start(Stage primaryStage) throws InterruptedException {
        Pane pane = new Pane();
        Scene scene = new Scene(pane, SCREEN_SIZE_WIDTH, SCREEN_SIZE_HEIGHT);

        Population population = new Population(50, 5, 3, 5,
                0.35, 10, (SCREEN_SIZE_HEIGHT/27), (SCREEN_SIZE_WIDTH/27));

        pane.getChildren().add(population.getDisplayGUI());
        primaryStage.setScene(scene);
        primaryStage.setTitle("disease simulation");
        primaryStage.show();

        population.start();
    }
    public static void main(String[] args) {
//        if (args[0] == null) {
//            System.out.println("Please input a file name");
//            return;
//        }

        //String file = args[0];
        //Parser parser = new Parser();
        //parser.readConfigFile(file);

        launch(args);
    }
}

package DiseasePackage;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


public class Main extends Application {
    private long startTime;
    private Population population;
    private boolean isPaused = false;

    @Override
    public void start(Stage primaryStage) throws InterruptedException {
        int SCREEN_SIZE_WIDTH = 500;
        int SCREEN_SIZE_HEIGHT = 500;

        Pane pane = new Pane();
        Scene scene = new Scene(pane, SCREEN_SIZE_WIDTH, SCREEN_SIZE_HEIGHT);

        if (getParameters().getRaw().isEmpty()) {
            System.out.println("Please input a file name");
            return;
        } else {
            String file = getParameters().getRaw().get(0);
            Parser parser = new Parser();
            population = parser.readConfigFile(file);
        }

        if (population == null) {
            System.out.println("Could not run program");
            return;
        }

        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("time (sec)");
        yAxis.setLabel("agents");
        yAxis.setTickUnit(2);

        AreaChart<Number, Number> chart = new AreaChart<>(xAxis, yAxis);
        chart.setCreateSymbols(false);

        XYChart.Series<Number, Number> sick = new XYChart.Series<>();
        sick.setName("sick agents");
        XYChart.Series<Number, Number> healthy = new XYChart.Series<>();
        healthy.setName("healthy agents");

        chart.getData().addAll(sick, healthy);
        pane.getChildren().add(chart);

        pane.getChildren().add(population.getDisplayGUI());

        VBox buttons = new VBox();
        Button pause = new Button("pause");
        Button restart = new Button("restart");

        pause.setOnMouseClicked(event -> {
            handlePause(population);

        });

        restart.setOnMouseClicked(event -> {
            try {
                handleRestart(sick, healthy, population);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        buttons.getChildren().addAll(pause, restart);
        pane.getChildren().addAll(buttons);

        primaryStage.setScene(scene);
        primaryStage.setTitle("disease simulation");
        primaryStage.show();

        population.start();
        startTime = System.currentTimeMillis();

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                population.updatePopulation();
                updateData(sick, healthy, population);
            }
        };
        timer.start();

        primaryStage.setOnCloseRequest(e -> {
            population.stop();
            primaryStage.close();
        });
    }

    private void updateData(XYChart.Series<Number, Number> sick, XYChart.Series<Number, Number> healthy, Population population) {
        if (!isPaused) {
            int numSick = population.getSick();
            int numHealthy = population.getHealthy();

            long currentTime = System.currentTimeMillis();
            double elapsed = (currentTime - startTime) / 2000.0;

            sick.getData().add(new XYChart.Data<>(elapsed, numSick));
            healthy.getData().add(new XYChart.Data<>(elapsed, numHealthy));
        }
    }

    private void handlePause(Population population) {
        if (isPaused) {
            isPaused = false;
            population.resume();
        } else {
            isPaused = true;
            population.pause();
        }
    }

    private void handleRestart(XYChart.Series<Number, Number> sick, XYChart.Series<Number, Number> healthy, Population population) throws InterruptedException {
        sick.getData().clear();
        healthy.getData().clear();

        population.reset();
        startTime = System.currentTimeMillis();
    }
    public static void main(String[] args) {
        launch(args);
    }

}

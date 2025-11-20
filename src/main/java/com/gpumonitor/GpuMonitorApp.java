package com.gpumonitor;

import com.gpumonitor.controller.MainController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GpuMonitorApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(GpuMonitorApp.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Starting GPU Monitor Application");
            
            MainController mainController = new MainController();
            Scene scene = new Scene(mainController.getView(), 1200, 800);
            
            primaryStage.setTitle("GPU Monitor - System Resource Monitor");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.setOnCloseRequest(e -> {
                logger.info("Shutting down application");
                mainController.shutdown();
            });
            
            primaryStage.show();
        } catch (Exception e) {
            logger.error("Error starting application", e);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}


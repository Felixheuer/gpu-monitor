package com.gpumonitor.controller;

import com.gpumonitor.service.AlertService;
import com.gpumonitor.service.SystemMonitorService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    
    private final SystemMonitorService monitorService;
    private final AlertService alertService;
    private final ScheduledExecutorService executorService;
    
    private VBox root;
    private ChartController chartController;
    private InfoPanelController infoPanelController;

    public MainController() {
        monitorService = new SystemMonitorService();
        alertService = new AlertService(80.0, 85.0, 90.0);
        executorService = Executors.newScheduledThreadPool(2);
        
        initializeUI();
        startMonitoring();
    }

    private void initializeUI() {
        root = new VBox(20);
        root.setPadding(new Insets(25));
        
        // Modern gradient background
        root.setStyle("""
            -fx-background-color: linear-gradient(from 0% 0% to 100% 100%, 
                #0f0c29 0%, #302b63 50%, #24243e 100%);
        """);
        
        // Header with modern styling
        HBox header = createHeader();
        
        // Info Panel
        infoPanelController = new InfoPanelController(monitorService);
        
        // Charts
        chartController = new ChartController();
        
        // Control Panel
        HBox controlPanel = createControlPanel();
        
        // Layout
        root.getChildren().addAll(header, infoPanelController.getView(), chartController.getView(), controlPanel);
        VBox.setVgrow(chartController.getView(), Priority.ALWAYS);
    }

    private HBox createHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 10, 0));
        
        Label titleLabel = new Label("⚡ GPU Monitor");
        titleLabel.setStyle("""
            -fx-font-size: 32px;
            -fx-font-weight: 700;
            -fx-text-fill: white;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);
        """);
        
        Label subtitleLabel = new Label("Real-time System Resource Monitor");
        subtitleLabel.setStyle("""
            -fx-font-size: 14px;
            -fx-text-fill: rgba(255,255,255,0.7);
            -fx-font-weight: 300;
        """);
        
        VBox titleBox = new VBox(5);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.getChildren().addAll(titleLabel, subtitleLabel);
        
        header.getChildren().add(titleBox);
        return header;
    }

    private HBox createControlPanel() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(15, 0, 0, 0));
        
        Button settingsButton = createModernButton("⚙️ Einstellungen", "#8b5cf6");
        settingsButton.setOnAction(e -> showSettings());
        
        panel.getChildren().add(settingsButton);
        return panel;
    }

    private Button createModernButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(String.format("""
            -fx-background-color: %s;
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-weight: 600;
            -fx-padding: 12 24;
            -fx-background-radius: 12;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2);
        """, color));
        
        button.setOnMouseEntered(e -> button.setStyle(String.format("""
            -fx-background-color: derive(%s, 20%%);
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-weight: 600;
            -fx-padding: 12 24;
            -fx-background-radius: 12;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3);
            -fx-scale-x: 1.05;
            -fx-scale-y: 1.05;
        """, color)));
        
        button.setOnMouseExited(e -> button.setStyle(String.format("""
            -fx-background-color: %s;
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-weight: 600;
            -fx-padding: 12 24;
            -fx-background-radius: 12;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2);
            -fx-scale-x: 1.0;
            -fx-scale-y: 1.0;
        """, color)));
        
        return button;
    }

    private void startMonitoring() {
        executorService.scheduleAtFixedRate(() -> {
            try {
                SystemMonitorService.SystemMetrics metrics = monitorService.getCurrentMetrics();
                
                Platform.runLater(() -> {
                    chartController.updateMetrics(metrics);
                    infoPanelController.updateMetrics(metrics);
                    alertService.checkMetrics(metrics);
                });
            } catch (Exception e) {
                logger.error("Error updating metrics", e);
            }
        }, 0, 1, TimeUnit.SECONDS);
        
        logger.info("Monitoring started");
    }

    private void showSettings() {
        Stage settingsStage = new Stage();
        settingsStage.setTitle("⚙️ Einstellungen");
        settingsStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        settingsStage.initOwner(root.getScene().getWindow());
        settingsStage.setResizable(false);
        settingsStage.setWidth(450);
        settingsStage.setHeight(450);
        
        VBox rootContent = new VBox(20);
        rootContent.setPadding(new Insets(30));
        rootContent.setStyle("""
            -fx-background-color: linear-gradient(from 0% 0% to 100% 100%, 
                #0f0c29 0%, #302b63 50%, #24243e 100%);
        """);
        
        // Header with close button
        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setSpacing(10);
        
        Label titleLabel = new Label("⚙️ Alert-Schwellwerte");
        titleLabel.setStyle("""
            -fx-font-size: 22px;
            -fx-font-weight: 700;
            -fx-text-fill: white;
        """);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button closeButton = new Button("✕");
        closeButton.setStyle("""
            -fx-background-color: transparent;
            -fx-text-fill: rgba(255,255,255,0.8);
            -fx-font-size: 20px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-padding: 5 10;
        """);
        closeButton.setOnMouseEntered(e -> closeButton.setStyle("""
            -fx-background-color: rgba(255,0,0,0.3);
            -fx-text-fill: white;
            -fx-font-size: 20px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-padding: 5 10;
            -fx-background-radius: 5;
        """));
        closeButton.setOnMouseExited(e -> closeButton.setStyle("""
            -fx-background-color: transparent;
            -fx-text-fill: rgba(255,255,255,0.8);
            -fx-font-size: 20px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-padding: 5 10;
        """));
        closeButton.setOnAction(e -> settingsStage.close());
        
        headerBox.getChildren().addAll(titleLabel, spacer, closeButton);
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20, 0, 20, 0));
        
        // CPU Threshold
        VBox cpuBox = new VBox(8);
        Label cpuLabel = new Label("CPU-Schwellwert (%):");
        cpuLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 14px;");
        TextField cpuField = new TextField(String.valueOf((int)alertService.getCpuThreshold()));
        cpuField.setStyle("""
            -fx-background-color: rgba(30, 30, 46, 0.8);
            -fx-text-fill: white;
            -fx-border-color: #6366f1;
            -fx-border-width: 2;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 10;
            -fx-font-size: 14px;
        """);
        cpuBox.getChildren().addAll(cpuLabel, cpuField);
        
        // Memory Threshold
        VBox memoryBox = new VBox(8);
        Label memoryLabel = new Label("RAM-Schwellwert (%):");
        memoryLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 14px;");
        TextField memoryField = new TextField(String.valueOf((int)alertService.getMemoryThreshold()));
        memoryField.setStyle("""
            -fx-background-color: rgba(30, 30, 46, 0.8);
            -fx-text-fill: white;
            -fx-border-color: #6366f1;
            -fx-border-width: 2;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 10;
            -fx-font-size: 14px;
        """);
        memoryBox.getChildren().addAll(memoryLabel, memoryField);
        
        // GPU Threshold
        VBox gpuBox = new VBox(8);
        Label gpuLabel = new Label("GPU-Schwellwert (%):");
        gpuLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 14px;");
        TextField gpuField = new TextField(String.valueOf((int)alertService.getGpuThreshold()));
        gpuField.setStyle("""
            -fx-background-color: rgba(30, 30, 46, 0.8);
            -fx-text-fill: white;
            -fx-border-color: #6366f1;
            -fx-border-width: 2;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 10;
            -fx-font-size: 14px;
        """);
        gpuBox.getChildren().addAll(gpuLabel, gpuField);
        
        content.getChildren().addAll(cpuBox, memoryBox, gpuBox);
        
        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));
        
        Button cancelButton = new Button("Abbrechen");
        cancelButton.setStyle("""
            -fx-background-color: rgba(100, 100, 100, 0.5);
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-weight: 600;
            -fx-padding: 10 20;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        """);
        cancelButton.setOnAction(e -> settingsStage.close());
        
        Button saveButton = new Button("Speichern");
        saveButton.setStyle("""
            -fx-background-color: #8b5cf6;
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-weight: 600;
            -fx-padding: 10 20;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        """);
        saveButton.setOnAction(e -> {
            try {
                double cpu = Double.parseDouble(cpuField.getText());
                double memory = Double.parseDouble(memoryField.getText());
                double gpu = Double.parseDouble(gpuField.getText());
                
                if (cpu >= 0 && cpu <= 100 && memory >= 0 && memory <= 100 && gpu >= 0 && gpu <= 100) {
                    alertService.updateThresholds(cpu, memory, gpu);
                    settingsStage.close();
                } else {
                    alertService.showError("Fehler", "Werte müssen zwischen 0 und 100 liegen!");
                }
            } catch (NumberFormatException ex) {
                alertService.showError("Fehler", "Bitte geben Sie gültige Zahlen ein!");
            }
        });
        
        buttonBox.getChildren().addAll(cancelButton, saveButton);
        
        rootContent.getChildren().addAll(headerBox, content, buttonBox);
        
        Scene scene = new Scene(rootContent);
        settingsStage.setScene(scene);
        settingsStage.show();
    }

    public VBox getView() {
        return root;
    }

    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(2, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        logger.info("Application shutdown complete");
    }
}

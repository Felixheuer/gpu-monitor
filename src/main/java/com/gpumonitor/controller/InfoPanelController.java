package com.gpumonitor.controller;

import com.gpumonitor.service.SystemMonitorService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class InfoPanelController {
    private HBox root;
    
    private Label cpuLabel;
    private ProgressBar cpuProgress;
    private Label memoryLabel;
    private ProgressBar memoryProgress;
    private Label gpuLabel;
    private ProgressBar gpuProgress;
    
    private Label memoryInfoLabel;
    private Label gpuInfoLabel;

    public InfoPanelController(SystemMonitorService monitorService) {
        initializeUI(monitorService);
    }

    private void initializeUI(SystemMonitorService monitorService) {
        root = new HBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        
        // CPU Panel
        VBox cpuPanel = createModernMetricPanel("💻 CPU", monitorService.getCpuName(), 
            monitorService.getCpuCores() + " Kerne", "#6366f1");
        cpuLabel = (Label) ((VBox) cpuPanel.getChildren().get(1)).getChildren().get(0);
        cpuProgress = (ProgressBar) ((VBox) cpuPanel.getChildren().get(1)).getChildren().get(1);
        
        // Memory Panel
        VBox memoryPanel = createModernMetricPanel("🧠 RAM", 
            String.format("%.1f GB Gesamt", (double) monitorService.getTotalMemoryGB()),
            "", "#10b981");
        memoryLabel = (Label) ((VBox) memoryPanel.getChildren().get(1)).getChildren().get(0);
        memoryProgress = (ProgressBar) ((VBox) memoryPanel.getChildren().get(1)).getChildren().get(1);
        memoryInfoLabel = (Label) memoryPanel.getChildren().get(2);
        
        // GPU Panel
        String gpuInfo = monitorService.getGpuNames().isEmpty() 
            ? "Keine GPU erkannt" 
            : String.join(", ", monitorService.getGpuNames());
        VBox gpuPanel = createModernMetricPanel("🎮 GPU", gpuInfo, "", "#f59e0b");
        gpuLabel = (Label) ((VBox) gpuPanel.getChildren().get(1)).getChildren().get(0);
        gpuProgress = (ProgressBar) ((VBox) gpuPanel.getChildren().get(1)).getChildren().get(1);
        gpuInfoLabel = (Label) gpuPanel.getChildren().get(2);
        
        root.getChildren().addAll(cpuPanel, memoryPanel, gpuPanel);
    }

    private VBox createModernMetricPanel(String title, String info, String details, String accentColor) {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(25));
        panel.setAlignment(Pos.CENTER);
        panel.setMinWidth(280);
        panel.setMaxWidth(320);
        
        // Glassmorphism effect
        panel.setStyle(String.format("""
            -fx-background-color: rgba(30, 30, 46, 0.7);
            -fx-background-radius: 20;
            -fx-border-color: %s;
            -fx-border-width: 2;
            -fx-border-radius: 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);
        """, accentColor));
        
        // Title with icon
        Label titleLabel = new Label(title);
        titleLabel.setStyle(String.format("""
            -fx-font-size: 20px;
            -fx-font-weight: 700;
            -fx-text-fill: white;
        """));
        
        // Metric value box
        VBox metricBox = new VBox(10);
        metricBox.setAlignment(Pos.CENTER);
        metricBox.setPadding(new Insets(10, 0, 10, 0));
        
        Label valueLabel = new Label("0.0%");
        valueLabel.setStyle("""
            -fx-font-size: 36px;
            -fx-font-weight: 800;
            -fx-text-fill: white;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 2);
        """);
        
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(240);
        progressBar.setPrefHeight(12);
        progressBar.setStyle("""
            -fx-background-color: rgba(255,255,255,0.1);
            -fx-background-radius: 6;
            -fx-accent: #4CAF50;
            -fx-border-radius: 6;
        """);
        
        metricBox.getChildren().addAll(valueLabel, progressBar);
        
        // Info label
        Label infoLabel = new Label(info);
        infoLabel.setStyle("""
            -fx-font-size: 13px;
            -fx-text-fill: rgba(255,255,255,0.8);
            -fx-font-weight: 400;
        """);
        infoLabel.setWrapText(true);
        infoLabel.setAlignment(Pos.CENTER);
        
        if (!details.isEmpty()) {
            Label detailsLabel = new Label(details);
            detailsLabel.setStyle("""
                -fx-font-size: 11px;
                -fx-text-fill: rgba(255,255,255,0.6);
                -fx-font-weight: 300;
            """);
            panel.getChildren().addAll(titleLabel, metricBox, infoLabel, detailsLabel);
        } else {
            panel.getChildren().addAll(titleLabel, metricBox, infoLabel);
        }
        
        // Hover effect
        panel.setOnMouseEntered(e -> {
            panel.setStyle(String.format("""
                -fx-background-color: rgba(40, 40, 60, 0.8);
                -fx-background-radius: 20;
                -fx-border-color: %s;
                -fx-border-width: 2;
                -fx-border-radius: 20;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 8);
            """, accentColor));
        });
        
        panel.setOnMouseExited(e -> {
            panel.setStyle(String.format("""
                -fx-background-color: rgba(30, 30, 46, 0.7);
                -fx-background-radius: 20;
                -fx-border-color: %s;
                -fx-border-width: 2;
                -fx-border-radius: 20;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);
            """, accentColor));
        });
        
        return panel;
    }

    public void updateMetrics(SystemMonitorService.SystemMetrics metrics) {
        // Update CPU with animation
        double cpuUsage = metrics.getCpuUsage();
        cpuLabel.setText(String.format("%.1f%%", cpuUsage));
        animateProgressBar(cpuProgress, cpuUsage / 100.0);
        updateProgressBarColor(cpuProgress, cpuUsage);
        
        // Update Memory
        double memoryUsage = metrics.getMemoryUsage();
        memoryLabel.setText(String.format("%.1f%%", memoryUsage));
        animateProgressBar(memoryProgress, memoryUsage / 100.0);
        updateProgressBarColor(memoryProgress, memoryUsage);
        memoryInfoLabel.setText(String.format("%.1f GB / %.1f GB verwendet", 
            metrics.getUsedMemoryGB(), metrics.getTotalMemoryGB()));
        
        // Update GPU
        if (!metrics.getGpuMetrics().isEmpty()) {
            SystemMonitorService.GpuMetrics gpu = metrics.getGpuMetrics().get(0);
            double gpuUsage = gpu.getUsage();
            gpuLabel.setText(String.format("%.1f%%", gpuUsage));
            animateProgressBar(gpuProgress, gpuUsage / 100.0);
            updateProgressBarColor(gpuProgress, gpuUsage);
            gpuInfoLabel.setText(gpu.getName());
        } else {
            gpuLabel.setText("N/A");
            animateProgressBar(gpuProgress, 0);
            gpuInfoLabel.setText("Keine GPU erkannt");
        }
    }

    private void animateProgressBar(ProgressBar progressBar, double targetValue) {
        javafx.animation.Timeline timeline = new javafx.animation.Timeline();
        javafx.animation.KeyValue keyValue = new javafx.animation.KeyValue(
            progressBar.progressProperty(), targetValue, 
            javafx.animation.Interpolator.EASE_OUT
        );
        javafx.animation.KeyFrame keyFrame = new javafx.animation.KeyFrame(
            Duration.millis(300), keyValue
        );
        timeline.getKeyFrames().add(keyFrame);
        timeline.play();
    }

    private void updateProgressBarColor(ProgressBar progressBar, double value) {
        String color;
        if (value < 50) {
            color = "#10b981"; // Green
        } else if (value < 80) {
            color = "#f59e0b"; // Amber
        } else {
            color = "#ef4444"; // Red
        }
        progressBar.setStyle(String.format("""
            -fx-background-color: rgba(255,255,255,0.1);
            -fx-background-radius: 6;
            -fx-accent: %s;
            -fx-border-radius: 6;
        """, color));
    }

    public HBox getView() {
        return root;
    }
}

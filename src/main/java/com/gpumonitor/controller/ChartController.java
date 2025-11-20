package com.gpumonitor.controller;

import com.gpumonitor.service.SystemMonitorService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ChartController {
    private static final int MAX_DATA_POINTS = 60; // 60 seconds of data
    
    private VBox root;
    private LineChart<String, Number> cpuChart;
    private LineChart<String, Number> memoryChart;
    private LineChart<String, Number> gpuChart;
    
    private XYChart.Series<String, Number> cpuSeries;
    private XYChart.Series<String, Number> memorySeries;
    private XYChart.Series<String, Number> gpuSeries;

    public ChartController() {
        initializeCharts();
    }

    private void initializeCharts() {
        root = new VBox(20);
        root.setPadding(new Insets(20));
        
        // CPU Chart
        cpuChart = createModernChart("💻 CPU Auslastung", "#6366f1");
        cpuSeries = new XYChart.Series<>();
        cpuSeries.setName("CPU");
        cpuChart.getData().add(cpuSeries);
        
        // Memory Chart
        memoryChart = createModernChart("🧠 RAM Auslastung", "#10b981");
        memorySeries = new XYChart.Series<>();
        memorySeries.setName("RAM");
        memoryChart.getData().add(memorySeries);
        
        // GPU Chart
        gpuChart = createModernChart("🎮 GPU Auslastung", "#f59e0b");
        gpuSeries = new XYChart.Series<>();
        gpuSeries.setName("GPU");
        gpuChart.getData().add(gpuSeries);
        
        // Modern grid layout
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(10));
        
        grid.add(cpuChart, 0, 0);
        grid.add(memoryChart, 1, 0);
        grid.add(gpuChart, 0, 1, 2, 1);
        
        GridPane.setHgrow(cpuChart, Priority.ALWAYS);
        GridPane.setHgrow(memoryChart, Priority.ALWAYS);
        GridPane.setHgrow(gpuChart, Priority.ALWAYS);
        GridPane.setVgrow(cpuChart, Priority.ALWAYS);
        GridPane.setVgrow(memoryChart, Priority.ALWAYS);
        GridPane.setVgrow(gpuChart, Priority.ALWAYS);
        
        root.getChildren().add(grid);
    }

    private LineChart<String, Number> createModernChart(String title, String accentColor) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis(0, 100, 10);
        yAxis.setLabel("%");
        
        // Modern axis styling
        xAxis.setStyle("""
            -fx-tick-label-fill: rgba(255,255,255,0.7);
            -fx-tick-label-font-size: 11px;
            -fx-tick-label-font-weight: 400;
        """);
        
        yAxis.setStyle("""
            -fx-tick-label-fill: rgba(255,255,255,0.7);
            -fx-tick-label-font-size: 11px;
            -fx-tick-label-font-weight: 400;
        """);
        
        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setAnimated(true);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(true);
        chart.setHorizontalGridLinesVisible(true);
        chart.setVerticalGridLinesVisible(false);
        
        // Modern glassmorphism styling
        chart.setStyle(String.format("""
            -fx-background-color: rgba(30, 30, 46, 0.6);
            -fx-background-radius: 20;
            -fx-border-color: %s;
            -fx-border-width: 1.5;
            -fx-border-radius: 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);
        """, accentColor));
        
        // Style chart elements after scene is created
        Platform.runLater(() -> {
            // Title styling
            var titleNode = chart.lookup(".chart-title");
            if (titleNode != null) {
                titleNode.setStyle(String.format("""
                    -fx-text-fill: white;
                    -fx-font-size: 16px;
                    -fx-font-weight: 700;
                """));
            }
            
            // Legend styling
            var legendNode = chart.lookup(".chart-legend");
            if (legendNode != null) {
                legendNode.setStyle("""
                    -fx-background-color: transparent;
                """);
            }
            
            // Line series styling
            var seriesNode = chart.lookup(".chart-series-line");
            if (seriesNode != null) {
                seriesNode.setStyle(String.format("""
                    -fx-stroke: %s;
                    -fx-stroke-width: 3px;
                """, accentColor));
            }
            
            // Grid lines
            var gridLines = chart.lookupAll(".chart-horizontal-grid-lines");
            gridLines.forEach(node -> node.setStyle("""
                -fx-stroke: rgba(255,255,255,0.1);
                -fx-stroke-width: 1px;
            """));
        });
        
        return chart;
    }

    public void updateMetrics(SystemMonitorService.SystemMetrics metrics) {
        Platform.runLater(() -> {
            String timeLabel = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            
            // Add CPU data
            XYChart.Data<String, Number> cpuData = new XYChart.Data<>(timeLabel, metrics.getCpuUsage());
            cpuSeries.getData().add(cpuData);
            
            // Add Memory data
            XYChart.Data<String, Number> memoryData = new XYChart.Data<>(timeLabel, metrics.getMemoryUsage());
            memorySeries.getData().add(memoryData);
            
            // Add GPU data (use first GPU if available)
            double gpuUsage = 0.0;
            if (!metrics.getGpuMetrics().isEmpty()) {
                gpuUsage = metrics.getGpuMetrics().get(0).getUsage();
            }
            XYChart.Data<String, Number> gpuData = new XYChart.Data<>(timeLabel, gpuUsage);
            gpuSeries.getData().add(gpuData);
            
            // Limit data points and style new points
            if (cpuSeries.getData().size() > MAX_DATA_POINTS) {
                cpuSeries.getData().remove(0);
                memorySeries.getData().remove(0);
                gpuSeries.getData().remove(0);
            }
            
            // Style the latest data points
            styleDataPoint(cpuData, "#6366f1");
            styleDataPoint(memoryData, "#10b981");
            styleDataPoint(gpuData, "#f59e0b");
        });
    }
    
    private void styleDataPoint(XYChart.Data<String, Number> data, String color) {
        Platform.runLater(() -> {
            var node = data.getNode();
            if (node != null) {
                node.setStyle(String.format("""
                    -fx-background-color: %s;
                    -fx-background-radius: 4px;
                    -fx-padding: 4px;
                """, color));
            }
        });
    }

    public VBox getView() {
        return root;
    }
}

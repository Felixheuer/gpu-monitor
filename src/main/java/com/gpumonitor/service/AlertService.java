package com.gpumonitor.service;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public class AlertService {
    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);
    
    private final Set<String> activeAlerts = new HashSet<>();
    private double cpuThreshold;
    private double memoryThreshold;
    private double gpuThreshold;
    
    public AlertService(double cpuThreshold, double memoryThreshold, double gpuThreshold) {
        this.cpuThreshold = cpuThreshold;
        this.memoryThreshold = memoryThreshold;
        this.gpuThreshold = gpuThreshold;
    }
    
    public double getCpuThreshold() {
        return cpuThreshold;
    }
    
    public double getMemoryThreshold() {
        return memoryThreshold;
    }
    
    public double getGpuThreshold() {
        return gpuThreshold;
    }
    
    public void updateThresholds(double cpuThreshold, double memoryThreshold, double gpuThreshold) {
        this.cpuThreshold = cpuThreshold;
        this.memoryThreshold = memoryThreshold;
        this.gpuThreshold = gpuThreshold;
        logger.info("Alert thresholds updated: CPU={}, RAM={}, GPU={}", 
            cpuThreshold, memoryThreshold, gpuThreshold);
    }

    public void checkMetrics(SystemMonitorService.SystemMetrics metrics) {
        // CPU Alert
        if (metrics.getCpuUsage() > cpuThreshold) {
            showAlertIfNew("CPU_HIGH", 
                "CPU Überlastung!", 
                String.format("CPU-Auslastung: %.1f%% (Schwellwert: %.1f%%)", 
                    metrics.getCpuUsage(), cpuThreshold),
                AlertType.WARNING);
        } else {
            activeAlerts.remove("CPU_HIGH");
        }

        // Memory Alert
        if (metrics.getMemoryUsage() > memoryThreshold) {
            showAlertIfNew("MEMORY_HIGH",
                "RAM Überlastung!",
                String.format("RAM-Auslastung: %.1f%% (Schwellwert: %.1f%%)",
                    metrics.getMemoryUsage(), memoryThreshold),
                AlertType.WARNING);
        } else {
            activeAlerts.remove("MEMORY_HIGH");
        }

        // GPU Alert
        for (SystemMonitorService.GpuMetrics gpu : metrics.getGpuMetrics()) {
            String alertKey = "GPU_HIGH_" + gpu.getName();
            if (gpu.getUsage() > gpuThreshold) {
                showAlertIfNew(alertKey,
                    "GPU Überlastung!",
                    String.format("GPU %s: %.1f%% (Schwellwert: %.1f%%)",
                        gpu.getName(), gpu.getUsage(), gpuThreshold),
                    AlertType.WARNING);
            } else {
                activeAlerts.remove(alertKey);
            }
        }
    }

    private void showAlertIfNew(String alertKey, String title, String message, AlertType type) {
        if (!activeAlerts.contains(alertKey)) {
            activeAlerts.add(alertKey);
            showAlert(title, message, type);
            logger.warn("Alert triggered: {} - {}", title, message);
        }
    }

    public void showAlert(String title, String message, AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showInfo(String title, String message) {
        showAlert(title, message, AlertType.INFORMATION);
    }

    public void showError(String title, String message) {
        showAlert(title, message, AlertType.ERROR);
    }
}


package com.gpumonitor.service;

import oshi.SystemInfo;
import oshi.hardware.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class SystemMonitorService {
    private static final Logger logger = LoggerFactory.getLogger(SystemMonitorService.class);
    
    private final SystemInfo systemInfo;
    private final HardwareAbstractionLayer hal;
    private final CentralProcessor processor;
    private final GlobalMemory memory;
    private final List<GraphicsCard> graphicsCards;
    private final List<NetworkIF> networkInterfaces;
    
    private long[][] prevTicks;

    public SystemMonitorService() {
        systemInfo = new SystemInfo();
        hal = systemInfo.getHardware();
        processor = hal.getProcessor();
        memory = hal.getMemory();
        graphicsCards = hal.getGraphicsCards();
        networkInterfaces = hal.getNetworkIFs();
        
        prevTicks = processor.getProcessorCpuLoadTicks();
        
        logger.info("System Monitor Service initialized");
        logger.info("CPU: {}", processor.getProcessorIdentifier().getName());
        logger.info("RAM: {} GB", memory.getTotal() / (1024L * 1024L * 1024L));
        logger.info("Graphics Cards: {}", graphicsCards.size());
        
        // Log GPU details for debugging (especially important for Apple Silicon)
        for (int i = 0; i < graphicsCards.size(); i++) {
            GraphicsCard gpu = graphicsCards.get(i);
            logger.info("GPU {}: {} ({}) - VRAM: {} GB", i, gpu.getName(), gpu.getVendor(), 
                gpu.getVRam() / (1024L * 1024L * 1024L));
        }
        
        // Special handling for Apple Silicon Macs
        String osName = System.getProperty("os.name", "").toLowerCase();
        if (osName.contains("mac") && graphicsCards.isEmpty()) {
            logger.warn("No GPU detected on macOS. This is common on Apple Silicon Macs.");
            logger.warn("OSHI may not detect integrated GPUs on M1/M2/M3 Macs.");
        }
    }

    public SystemMetrics getCurrentMetrics() {
        try {
            // CPU Usage
            long[][] ticks = processor.getProcessorCpuLoadTicks();
            double[] cpuLoads = processor.getProcessorCpuLoadBetweenTicks(prevTicks);
            double cpuUsage = cpuLoads[0] * 100; // Overall CPU usage
            prevTicks = ticks;

            // Memory Usage
            long totalMemory = memory.getTotal();
            long availableMemory = memory.getAvailable();
            long usedMemory = totalMemory - availableMemory;
            double memoryUsagePercent = (usedMemory * 100.0) / totalMemory;

            // GPU Info
            List<GpuMetrics> gpuMetricsList = new ArrayList<>();
            
            // Special handling for Apple Silicon Macs if no GPU detected
            String osName = System.getProperty("os.name", "").toLowerCase();
            if (osName.contains("mac") && graphicsCards.isEmpty()) {
                // Create a placeholder for Apple Silicon integrated GPU
                GpuMetrics appleGpu = new GpuMetrics();
                appleGpu.setName("Apple Silicon GPU (M1/M2/M3)");
                appleGpu.setVendor("Apple");
                appleGpu.setUsage(0.0); // OSHI can't read Apple GPU usage
                // Try to estimate VRAM (usually shared with system RAM)
                long estimatedVRAM = memory.getTotal() / 4; // Rough estimate: 25% of RAM
                appleGpu.setMemoryTotal(estimatedVRAM / (1024L * 1024L * 1024L));
                appleGpu.setMemoryUsed(0.0);
                gpuMetricsList.add(appleGpu);
                logger.debug("Created placeholder GPU entry for Apple Silicon");
            } else {
                for (GraphicsCard gpu : graphicsCards) {
                    GpuMetrics gpuMetrics = new GpuMetrics();
                    gpuMetrics.setName(gpu.getName());
                    gpuMetrics.setVendor(gpu.getVendor());
                    // OSHI doesn't provide detailed GPU usage, so we'll use a placeholder
                    // For real GPU metrics, you'd need NVML (NVIDIA) or similar
                    gpuMetrics.setUsage(0.0); // Placeholder
                    long vram = gpu.getVRam();
                    if (vram > 0) {
                        gpuMetrics.setMemoryTotal(vram / (1024L * 1024L * 1024L)); // GB
                    } else {
                        // Fallback: estimate VRAM if not available
                        gpuMetrics.setMemoryTotal(memory.getTotal() / (1024L * 1024L * 1024L) / 4);
                    }
                    gpuMetrics.setMemoryUsed(0.0); // Placeholder
                    gpuMetricsList.add(gpuMetrics);
                }
            }

            // Network Stats
            double networkRx = 0;
            double networkTx = 0;
            for (NetworkIF netIf : networkInterfaces) {
                netIf.updateAttributes();
                networkRx += netIf.getBytesRecv();
                networkTx += netIf.getBytesSent();
            }

            return new SystemMetrics(
                cpuUsage,
                memoryUsagePercent,
                totalMemory / (1024L * 1024L * 1024L), // GB
                usedMemory / (1024L * 1024L * 1024L), // GB
                gpuMetricsList,
                networkRx,
                networkTx
            );
        } catch (Exception e) {
            logger.error("Error getting system metrics", e);
            return new SystemMetrics(0, 0, 0, 0, new ArrayList<>(), 0, 0);
        }
    }

    public String getCpuName() {
        return processor.getProcessorIdentifier().getName();
    }

    public int getCpuCores() {
        return processor.getLogicalProcessorCount();
    }

    public long getTotalMemoryGB() {
        return memory.getTotal() / (1024L * 1024L * 1024L);
    }

    public List<String> getGpuNames() {
        List<String> names = new ArrayList<>();
        for (GraphicsCard gpu : graphicsCards) {
            names.add(gpu.getName());
        }
        return names;
    }

    public static class SystemMetrics {
        private final double cpuUsage;
        private final double memoryUsage;
        private final double totalMemoryGB;
        private final double usedMemoryGB;
        private final List<GpuMetrics> gpuMetrics;
        private final double networkRx;
        private final double networkTx;

        public SystemMetrics(double cpuUsage, double memoryUsage, double totalMemoryGB, 
                           double usedMemoryGB, List<GpuMetrics> gpuMetrics, 
                           double networkRx, double networkTx) {
            this.cpuUsage = cpuUsage;
            this.memoryUsage = memoryUsage;
            this.totalMemoryGB = totalMemoryGB;
            this.usedMemoryGB = usedMemoryGB;
            this.gpuMetrics = gpuMetrics;
            this.networkRx = networkRx;
            this.networkTx = networkTx;
        }

        public double getCpuUsage() { return cpuUsage; }
        public double getMemoryUsage() { return memoryUsage; }
        public double getTotalMemoryGB() { return totalMemoryGB; }
        public double getUsedMemoryGB() { return usedMemoryGB; }
        public List<GpuMetrics> getGpuMetrics() { return gpuMetrics; }
        public double getNetworkRx() { return networkRx; }
        public double getNetworkTx() { return networkTx; }
    }

    public static class GpuMetrics {
        private String name;
        private String vendor;
        private double usage;
        private double memoryTotal;
        private double memoryUsed;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getVendor() { return vendor; }
        public void setVendor(String vendor) { this.vendor = vendor; }
        public double getUsage() { return usage; }
        public void setUsage(double usage) { this.usage = usage; }
        public double getMemoryTotal() { return memoryTotal; }
        public void setMemoryTotal(double memoryTotal) { this.memoryTotal = memoryTotal; }
        public double getMemoryUsed() { return memoryUsed; }
        public void setMemoryUsed(double memoryUsed) { this.memoryUsed = memoryUsed; }
    }
}


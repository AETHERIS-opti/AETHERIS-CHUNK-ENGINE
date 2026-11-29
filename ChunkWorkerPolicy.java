package com.aetheris.chunk.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Small, Java-8-only policy class. It deliberately has no Minecraft or Forge
 * references so the early coremod hook can safely load it.
 */
public final class ChunkWorkerPolicy {
    private static final String CONFIG_NAME = "aetheris_chunk_engine.properties";
    private static final AtomicLong PROCESSOR_DECISIONS = new AtomicLong();

    private static volatile boolean enabled = true;
    private static volatile boolean workerManagementEnabled = true;
    private static volatile boolean diagnosticsEnabled = true;
    private static volatile int workerCap = 2;
    private static volatile boolean transformerApplied;

    private static volatile int lastDetectedProcessors = -1;
    private static volatile int lastEffectiveProcessors = -1;
    private static volatile long lastMaxHeapBytes = -1L;

    private ChunkWorkerPolicy() {
    }

    public static void loadConfig(File gameDirectory) {
        if (gameDirectory == null) {
            return;
        }
        File configDirectory = new File(gameDirectory, "config");
        File configFile = new File(configDirectory, CONFIG_NAME);
        Properties properties = new Properties();

        if (configFile.isFile()) {
            InputStream input = null;
            try {
                input = new FileInputStream(configFile);
                properties.load(input);
            } catch (IOException ignored) {
                // Safe defaults remain active if the file is damaged/unreadable.
            } finally {
                closeQuietly(input);
            }
        }

        enabled = readBoolean(properties, "enabled", true);
        workerManagementEnabled = readBoolean(properties, "workerManagementEnabled", true);
        diagnosticsEnabled = readBoolean(properties, "diagnosticsEnabled", true);
        workerCap = clamp(readInt(properties, "workerCap", 2), 1, 4);

        if (!configFile.exists()) {
            writeDefaultConfig(configDirectory, configFile);
        }
    }

    private static boolean readBoolean(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value.trim());
    }

    private static int readInt(Properties properties, String key, int fallback) {
        String value = properties.getProperty(key);
        if (value == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static void writeDefaultConfig(File directory, File file) {
        if (!directory.exists() && !directory.mkdirs()) {
            return;
        }
        Properties defaults = new Properties();
        defaults.setProperty("enabled", "true");
        defaults.setProperty("workerManagementEnabled", "true");
        defaults.setProperty("workerCap", "2");
        defaults.setProperty("diagnosticsEnabled", "true");
        OutputStream output = null;
        try {
            output = new FileOutputStream(file);
            defaults.store(output, "AETHERIS CHUNK ENGINE - restart Minecraft after changing worker settings");
        } catch (IOException ignored) {
            // The mod remains usable with in-memory defaults.
        } finally {
            closeQuietly(output);
        }
    }

    private static void closeQuietly(java.io.Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException ignored) {
                // No action required.
            }
        }
    }

    /**
     * Replacement target for Runtime.availableProcessors() in the vanilla
     * ChunkRenderDispatcher constructor. The stack still contains Runtime,
     * so the transformed INVOKESTATIC receives the same object.
     */
    public static int availableProcessors(Runtime runtime) {
        int detected = Math.max(1, runtime.availableProcessors());
        int effective = detected;
        if (enabled && workerManagementEnabled) {
            effective = effectiveProcessorCount(detected, workerCap, true);
        }
        if (diagnosticsEnabled) {
            lastDetectedProcessors = detected;
            lastEffectiveProcessors = effective;
            lastMaxHeapBytes = runtime.maxMemory();
            PROCESSOR_DECISIONS.incrementAndGet();
        }
        return effective;
    }

    public static int effectiveProcessorCount(int detectedProcessors, int configuredWorkerCap, boolean active) {
        int detected = Math.max(1, detectedProcessors);
        if (!active) {
            return detected;
        }
        int cap = clamp(configuredWorkerCap, 1, 4);
        // Vanilla computes workers from (availableProcessors - 2).
        return Math.min(detected, cap + 2);
    }

    /** Mirrors the 1.8.9 dispatcher formula for diagnostics/tests. */
    public static int estimateWorkerCount(int effectiveProcessors, long maxHeapBytes) {
        int memorySlots = Math.max(1, (int) (((double) Math.max(1L, maxHeapBytes) * 0.3D)) / 10485760);
        int memoryWorkerLimit = Math.max(1, memorySlots / 5);
        int cpuWorkerLimit = Math.max(1, Math.max(1, effectiveProcessors) - 2);
        return Math.max(1, Math.min(cpuWorkerLimit, memoryWorkerLimit));
    }

    /** Mirrors the default builder count used by ChunkRenderDispatcher(int). */
    public static int estimateRenderBuilderCount(int effectiveProcessors, long maxHeapBytes) {
        int memorySlots = Math.max(1, (int) (((double) Math.max(1L, maxHeapBytes) * 0.3D)) / 10485760);
        int workers = estimateWorkerCount(effectiveProcessors, maxHeapBytes);
        return Math.max(1, Math.min(workers * 8, memorySlots));
    }

    public static void markTransformerApplied() {
        transformerApplied = true;
    }

    public static void resetDiagnostics() {
        PROCESSOR_DECISIONS.set(0L);
        lastDetectedProcessors = -1;
        lastEffectiveProcessors = -1;
        lastMaxHeapBytes = -1L;
    }

    public static String buildStatus() {
        StringBuilder out = new StringBuilder(256);
        out.append("AETHERIS CHUNK ENGINE 0.1.2");
        out.append(" | transformer=").append(transformerApplied ? "APPLIED" : "NOT CONFIRMED");
        out.append(" | enabled=").append(enabled);
        out.append(" | workerManagement=").append(workerManagementEnabled);
        out.append(" | workerCap=").append(workerCap);
        out.append(" | diagnostics=").append(diagnosticsEnabled);
        out.append(" | samples=").append(diagnosticsEnabled ? PROCESSOR_DECISIONS.get() : 0L);
        if (diagnosticsEnabled && lastDetectedProcessors > 0 && lastMaxHeapBytes > 0L) {
            out.append(" | cpuDetected=").append(lastDetectedProcessors);
            out.append(" | cpuEffective=").append(lastEffectiveProcessors);
            out.append(" | estimatedWorkers=").append(estimateWorkerCount(lastEffectiveProcessors, lastMaxHeapBytes));
            out.append(" | estimatedBuilders=").append(estimateRenderBuilderCount(lastEffectiveProcessors, lastMaxHeapBytes));
            out.append(" | maxHeapMiB=").append(lastMaxHeapBytes / (1024L * 1024L));
        } else {
            out.append(" | runtimeSample=not-yet-captured");
        }
        out.append(" | restartRequiredForConfigChanges=true");
        return out.toString();
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean isDiagnosticsEnabled() {
        return diagnosticsEnabled;
    }

    public static int getWorkerCap() {
        return workerCap;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}

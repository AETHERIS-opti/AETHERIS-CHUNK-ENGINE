package com.aetheris.chunk.core;

/** Standalone smoke-test entry point; run with assertions enabled. */
public final class PolicySmokeTest {
    public static void main(String[] args) {
        require(ChunkWorkerPolicy.effectiveProcessorCount(16, 2, true) == 4, "cap 2 maps to <= 2 vanilla workers");
        require(ChunkWorkerPolicy.effectiveProcessorCount(16, 1, true) == 3, "cap 1 maps to <= 1 vanilla worker");
        require(ChunkWorkerPolicy.effectiveProcessorCount(2, 1, true) == 2, "two-core machines remain at two detected CPUs");
        require(ChunkWorkerPolicy.effectiveProcessorCount(16, 3, true) == 5, "cap 3 maps to <= 3 vanilla workers");
        require(ChunkWorkerPolicy.effectiveProcessorCount(8, 1, false) == 8, "disabled policy preserves CPU count");
        require(ChunkWorkerPolicy.estimateWorkerCount(4, 1024L * 1024L * 1024L) == 2, "balanced estimate uses at most two workers");
        require(ChunkWorkerPolicy.estimateWorkerCount(3, 1024L * 1024L * 1024L) == 1, "one-worker profile remains available");
        int builders = ChunkWorkerPolicy.estimateRenderBuilderCount(3, 512L * 1024L * 1024L);
        require(builders >= 1 && builders <= 15, "builder estimate remains memory bounded");
        System.out.println("PASS: 8 chunk-worker policy assertions");
    }

    private static void require(boolean value, String label) {
        if (!value) {
            throw new AssertionError(label);
        }
    }
}

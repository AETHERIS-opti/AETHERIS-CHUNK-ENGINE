package com.aetheris.chunk.core;

import org.junit.Assert;
import org.junit.Test;

public class ChunkWorkerPolicyTest {
    @Test
    public void capTwoNeverRequestsMoreThanTwoVanillaWorkers() {
        Assert.assertEquals(4, ChunkWorkerPolicy.effectiveProcessorCount(16, 2, true));
        Assert.assertEquals(2, ChunkWorkerPolicy.estimateWorkerCount(4, 1024L * 1024L * 1024L));
    }

    @Test
    public void oneWorkerModeRemainsAvailableForVeryConstrainedSystems() {
        Assert.assertEquals(3, ChunkWorkerPolicy.effectiveProcessorCount(16, 1, true));
        Assert.assertEquals(1, ChunkWorkerPolicy.estimateWorkerCount(3, 1024L * 1024L * 1024L));
    }

    @Test
    public void configuredCapIsBoundedAndDoesNotInventProcessors() {
        Assert.assertEquals(4, ChunkWorkerPolicy.effectiveProcessorCount(4, 8, true));
        Assert.assertEquals(2, ChunkWorkerPolicy.effectiveProcessorCount(2, 1, true));
        Assert.assertEquals(1, ChunkWorkerPolicy.effectiveProcessorCount(0, 2, true));
        Assert.assertEquals(6, ChunkWorkerPolicy.effectiveProcessorCount(8, 99, true));
    }

    @Test
    public void disabledPolicyPreservesDetectedProcessorCount() {
        Assert.assertEquals(8, ChunkWorkerPolicy.effectiveProcessorCount(8, 1, false));
    }

    @Test
    public void renderBuilderEstimateIsAtLeastOneAndNoGreaterThanMemorySlots() {
        int builders = ChunkWorkerPolicy.estimateRenderBuilderCount(3, 512L * 1024L * 1024L);
        Assert.assertTrue(builders >= 1);
        Assert.assertTrue(builders <= 15);
    }
}

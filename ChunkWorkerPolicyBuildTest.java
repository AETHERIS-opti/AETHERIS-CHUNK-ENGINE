package com.aetheris.chunk.core;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ChunkWorkerPolicyBuildTest {
    @Test
    public void disabledPolicyPreservesDetectedProcessorCount() {
        assertEquals(8, ChunkWorkerPolicy.effectiveProcessorCount(8, 2, false));
    }

    @Test
    public void enabledPolicyCapsProcessorsToWorkerCapPlusVanillaOffset() {
        assertEquals(4, ChunkWorkerPolicy.effectiveProcessorCount(12, 2, true));
    }

    @Test
    public void processorCountNeverFallsBelowOne() {
        assertEquals(1, ChunkWorkerPolicy.effectiveProcessorCount(1, 4, true));
    }

    @Test
    public void configuredWorkerCapIsClampedToSupportedRange() {
        assertEquals(6, ChunkWorkerPolicy.effectiveProcessorCount(12, 99, true));
    }
}

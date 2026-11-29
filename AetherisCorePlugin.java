package com.aetheris.chunk.core;

import java.io.File;
import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.TransformerExclusions({"com.aetheris.chunk"})
@IFMLLoadingPlugin.Name("AetherisChunkEngine")
@IFMLLoadingPlugin.MCVersion("1.8.9")
@IFMLLoadingPlugin.SortingIndex(1001)
public final class AetherisCorePlugin implements IFMLLoadingPlugin {
    @Override
    public String[] getASMTransformerClass() {
        return new String[] { "com.aetheris.chunk.core.AetherisChunkTransformer" };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        Object location = data.get("mcLocation");
        if (location instanceof File) {
            ChunkWorkerPolicy.loadConfig((File) location);
        }
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}

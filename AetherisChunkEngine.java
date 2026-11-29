package com.aetheris.chunk;

import com.aetheris.chunk.client.ChunkEngineCommand;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod(
    modid = AetherisChunkEngine.MOD_ID,
    name = "AETHERIS Chunk Engine",
    version = "0.1.2",
    acceptedMinecraftVersions = "[1.8.9]",
    dependencies = "required-after:Forge@[11.15.1.1902]",
    clientSideOnly = true
)
public final class AetherisChunkEngine {
    public static final String MOD_ID = "aetherischunkengine";

    @Mod.EventHandler
    public void initialize(FMLInitializationEvent event) {
        if (event.getSide() == Side.CLIENT) {
            ClientCommandHandler.instance.registerCommand(new ChunkEngineCommand());
        }
    }
}

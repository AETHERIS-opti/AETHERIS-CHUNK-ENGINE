package com.aetheris.chunk.client;

import com.aetheris.chunk.core.ChunkWorkerPolicy;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;

public final class ChunkEngineCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "aetherischunk";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/aetherischunk stats | reset";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 1 && "reset".equalsIgnoreCase(args[0])) {
            ChunkWorkerPolicy.resetDiagnostics();
            sender.addChatMessage(new ChatComponentText("[AETHERIS] Diagnósticos reiniciados."));
            return;
        }
        if (args.length == 0 || (args.length == 1 && "stats".equalsIgnoreCase(args[0]))) {
            sender.addChatMessage(new ChatComponentText(ChunkWorkerPolicy.buildStatus()));
            return;
        }
        sender.addChatMessage(new ChatComponentText(getCommandUsage(sender)));
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }
}

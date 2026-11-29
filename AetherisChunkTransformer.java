package com.aetheris.chunk.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Narrow fail-open transformer: changes only the processor-count query inside
 * ChunkRenderDispatcher.<init>(I)V. It does not edit rebuild logic, geometry,
 * visibility, GL calls, world state, packets, or gameplay.
 */
public final class AetherisChunkTransformer implements IClassTransformer {
    private static final String TARGET_CLASS = "net.minecraft.client.renderer.chunk.ChunkRenderDispatcher";
    private static final String POLICY_CLASS = "com/aetheris/chunk/core/ChunkWorkerPolicy";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || !(TARGET_CLASS.equals(transformedName) || TARGET_CLASS.equals(name))) {
            return basicClass;
        }

        try {
            ClassReader reader = new ClassReader(basicClass);
            ClassNode classNode = new ClassNode();
            reader.accept(classNode, 0);

            MethodNode constructor = null;
            for (MethodNode method : classNode.methods) {
                if ("<init>".equals(method.name) && "(I)V".equals(method.desc)) {
                    constructor = method;
                    break;
                }
            }
            if (constructor == null) {
                System.err.println("[AETHERIS CHUNK ENGINE] Expected constructor <init>(I)V not found; retaining vanilla bytecode.");
                return basicClass;
            }

            int replacements = 0;
            for (AbstractInsnNode instruction = constructor.instructions.getFirst();
                 instruction != null; instruction = instruction.getNext()) {
                if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (call.getOpcode() == Opcodes.INVOKEVIRTUAL
                            && "java/lang/Runtime".equals(call.owner)
                            && "availableProcessors".equals(call.name)
                            && "()I".equals(call.desc)) {
                        call.setOpcode(Opcodes.INVOKESTATIC);
                        call.owner = POLICY_CLASS;
                        call.name = "availableProcessors";
                        call.desc = "(Ljava/lang/Runtime;)I";
                        call.itf = false;
                        replacements++;
                    }
                }
            }

            // Exact one-call contract: unknown Forge/Minecraft bytecode stays vanilla.
            if (replacements != 1) {
                System.err.println("[AETHERIS CHUNK ENGINE] Expected exactly one Runtime.availableProcessors() call in <init>(I)V, found "
                        + replacements + "; retaining vanilla bytecode.");
                return basicClass;
            }

            ClassWriter writer = new ClassWriter(reader, 0);
            classNode.accept(writer);
            byte[] transformed = writer.toByteArray();

            // Read the emitted bytes back and verify the exact replacement before
            // reporting success. This is a structural check, not a substitute for
            // JVM verification inside the actual LaunchWrapper runtime.
            ClassNode verificationNode = new ClassNode();
            new ClassReader(transformed).accept(verificationNode, 0);
            int verifiedStaticCalls = 0;
            int verifiedOriginalCalls = 0;
            boolean constructorVerified = false;
            for (MethodNode method : verificationNode.methods) {
                if ("<init>".equals(method.name) && "(I)V".equals(method.desc)) {
                    constructorVerified = true;
                    for (AbstractInsnNode instruction = method.instructions.getFirst();
                         instruction != null; instruction = instruction.getNext()) {
                        if (instruction instanceof MethodInsnNode) {
                            MethodInsnNode call = (MethodInsnNode) instruction;
                            if (call.getOpcode() == Opcodes.INVOKESTATIC
                                    && POLICY_CLASS.equals(call.owner)
                                    && "availableProcessors".equals(call.name)
                                    && "(Ljava/lang/Runtime;)I".equals(call.desc)) {
                                verifiedStaticCalls++;
                            }
                            if (call.getOpcode() == Opcodes.INVOKEVIRTUAL
                                    && "java/lang/Runtime".equals(call.owner)
                                    && "availableProcessors".equals(call.name)
                                    && "()I".equals(call.desc)) {
                                verifiedOriginalCalls++;
                            }
                        }
                    }
                }
            }
            if (!constructorVerified || verifiedStaticCalls != 1 || verifiedOriginalCalls != 0) {
                System.err.println("[AETHERIS CHUNK ENGINE] Transformed bytecode failed structural readback; retaining input bytecode.");
                return basicClass;
            }

            ChunkWorkerPolicy.markTransformerApplied();
            System.out.println("[AETHERIS CHUNK ENGINE] Applied and structurally verified worker-cap hook to " + TARGET_CLASS);
            return transformed;
        } catch (Throwable failure) {
            // Fail open. A transformer mismatch must not prevent Minecraft starting.
            System.err.println("[AETHERIS CHUNK ENGINE] Transformer skipped; vanilla chunk dispatcher retained: "
                    + failure.getClass().getSimpleName());
            return basicClass;
        }
    }
}

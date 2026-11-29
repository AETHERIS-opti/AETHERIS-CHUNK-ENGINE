package com.aetheris.chunk.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.junit.Assert;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class AetherisChunkTransformerTest {
    private static final String TARGET = "net/minecraft/client/renderer/chunk/ChunkRenderDispatcher";
    private static final String POLICY = "com/aetheris/chunk/core/ChunkWorkerPolicy";

    @Test
    public void replacesOnlyTheExpectedRuntimeCallAndKeepsStackContract() {
        byte[] original = fixture(true, 1, true);
        IClassTransformer transformer = new AetherisChunkTransformer();
        byte[] transformed = transformer.transform(TARGET.replace('/', '.'), TARGET.replace('/', '.'), original);

        Assert.assertNotSame(original, transformed);
        ClassNode node = read(transformed);
        MethodNode constructor = findConstructor(node);
        Assert.assertNotNull(constructor);
        Assert.assertEquals(1, count(constructor, POLICY, "availableProcessors", "(Ljava/lang/Runtime;)I", Opcodes.INVOKESTATIC));
        Assert.assertEquals(0, count(constructor, "java/lang/Runtime", "availableProcessors", "()I", Opcodes.INVOKEVIRTUAL));
        Assert.assertEquals(0, count(constructor, POLICY, "availableProcessors", "(Ljava/lang/Runtime;)I", Opcodes.INVOKEVIRTUAL));
    }

    @Test
    public void missingConstructorFailsOpenWithOriginalByteArray() {
        byte[] original = fixture(false, 0, false);
        byte[] result = new AetherisChunkTransformer().transform(TARGET.replace('/', '.'), TARGET.replace('/', '.'), original);
        Assert.assertSame(original, result);
    }

    @Test
    public void duplicateRuntimeCallsFailOpenWithOriginalByteArray() {
        byte[] original = fixture(true, 2, true);
        byte[] result = new AetherisChunkTransformer().transform(TARGET.replace('/', '.'), TARGET.replace('/', '.'), original);
        Assert.assertSame(original, result);
    }

    @Test
    public void unrelatedClassIsReturnedUnchanged() {
        byte[] original = fixture(true, 1, true);
        byte[] result = new AetherisChunkTransformer().transform("example.Other", "example.Other", original);
        Assert.assertSame(original, result);
    }

    private static byte[] fixture(boolean includeCalls, int callCount, boolean includeTargetConstructor) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
        writer.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, TARGET, null, "java/lang/Object", null);
        if (includeTargetConstructor) {
            MethodVisitor method = writer.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "(I)V", null, null);
            method.visitCode();
            method.visitVarInsn(Opcodes.ALOAD, 0);
            method.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
            if (includeCalls) {
                for (int index = 0; index < callCount; index++) {
                    method.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/Runtime", "getRuntime", "()Ljava/lang/Runtime;", false);
                    method.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/Runtime", "availableProcessors", "()I", false);
                    method.visitInsn(Opcodes.POP);
                }
            }
            method.visitInsn(Opcodes.RETURN);
            method.visitMaxs(0, 0);
            method.visitEnd();
        }
        writer.visitEnd();
        return writer.toByteArray();
    }

    private static ClassNode read(byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        return node;
    }

    private static MethodNode findConstructor(ClassNode node) {
        for (MethodNode method : node.methods) {
            if ("<init>".equals(method.name) && "(I)V".equals(method.desc)) {
                return method;
            }
        }
        return null;
    }

    private static int count(MethodNode method, String owner, String name, String descriptor, int opcode) {
        int matches = 0;
        for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
            if (instruction instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (call.getOpcode() == opcode && owner.equals(call.owner)
                        && name.equals(call.name) && descriptor.equals(call.desc)) {
                    matches++;
                }
            }
        }
        return matches;
    }
}

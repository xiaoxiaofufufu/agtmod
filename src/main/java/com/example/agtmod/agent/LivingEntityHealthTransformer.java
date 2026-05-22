package com.example.agtmod.agent;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;
import java.util.Set;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class LivingEntityHealthTransformer implements ClassFileTransformer {

    private static final Set<String> BLACKLIST_PREFIXES = Set.of(
            "java/", "javax/", "jdk/", "sun/", "com/sun/",
            "org/spongepowered/asm/", "org/objectweb/asm/",
            "org/apache/", "com/mojang/", "net/minecraftforge/",
            "cpw/mods/", "com/example/agtmod/agent/"
    );

    private static final String BRIDGE_CLASS = "com/example/agtmod/agent/AgentBridge";

    private static final Set<String> GET_HEALTH_NAMES = Set.of("getHealth", "m_21223_");
    private static final Set<String> SET_HEALTH_NAMES = Set.of("setHealth", "m_21153_");
    private static final String GET_HEALTH_DESC = "()F";
    private static final String SET_HEALTH_DESC = "(F)V";

    @Override
    public byte[] transform(ClassLoader loader, String className,
                            Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain,
                            byte[] classfileBuffer) throws IllegalClassFormatException {
        if (className == null || classfileBuffer == null || classfileBuffer.length == 0) {
            return null;
        }

        for (String prefix : BLACKLIST_PREFIXES) {
            if (className.startsWith(prefix)) {
                return null;
            }
        }

        try {
            ClassReader cr = new ClassReader(classfileBuffer);
            ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
            ClassVisitor cv = new HealthClassVisitor(Opcodes.ASM9, cw);
            cr.accept(cv, ClassReader.EXPAND_FRAMES);
            return cw.toByteArray();
        } catch (Exception e) {
            System.err.println("[HealthTransformer] Failed to transform: " + className);
            e.printStackTrace();
            return null;
        }
    }

    private static class HealthClassVisitor extends ClassVisitor {

        HealthClassVisitor(int api, ClassVisitor cv) {
            super(api, cv);
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor,
                                         String signature, String[] exceptions) {
            MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);

            if (GET_HEALTH_NAMES.contains(name) && GET_HEALTH_DESC.equals(descriptor)) {
                return new GetHealthMethodVisitor(Opcodes.ASM9, mv);
            }

            if (SET_HEALTH_NAMES.contains(name) && SET_HEALTH_DESC.equals(descriptor)) {
                return new SetHealthMethodVisitor(Opcodes.ASM9, mv);
            }

            return mv;
        }
    }

    private static class GetHealthMethodVisitor extends MethodVisitor {

        GetHealthMethodVisitor(int api, MethodVisitor mv) {
            super(api, mv);
        }

        @Override
        public void visitCode() {
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            mv.visitMethodInsn(
                    Opcodes.INVOKESTATIC,
                    BRIDGE_CLASS,
                    "getLivingEntityHealth",
                    "(Ljava/lang/Object;)F",
                    false
            );
            mv.visitInsn(Opcodes.FRETURN);
            mv.visitMaxs(1, 1);
            mv.visitEnd();
        }
    }

    private static class SetHealthMethodVisitor extends MethodVisitor {

        SetHealthMethodVisitor(int api, MethodVisitor mv) {
            super(api, mv);
        }

        @Override
        public void visitCode() {
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            mv.visitVarInsn(Opcodes.FLOAD, 1);
            mv.visitMethodInsn(
                    Opcodes.INVOKESTATIC,
                    BRIDGE_CLASS,
                    "setLivingEntityHealth",
                    "(Ljava/lang/Object;F)V",
                    false
            );
            mv.visitInsn(Opcodes.RETURN);
            mv.visitMaxs(2, 2);
            mv.visitEnd();
        }
    }
}
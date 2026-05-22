package com.example.agtmod.agent;

import java.lang.instrument.Instrumentation;

public class HealthRedirectAgent {

    public static volatile Instrumentation instrumentation;

    public static void premain(String agentArgs, Instrumentation inst) {
        instrumentation = inst;
        System.out.println("[HealthRedirectAgent] premain: registering transformer...");
        inst.addTransformer(new LivingEntityHealthTransformer(), true);
    }

    public static void agentmain(String agentArgs, Instrumentation inst) {
        instrumentation = inst;
        System.out.println("[HealthRedirectAgent] agentmain: registering transformer...");
        inst.addTransformer(new LivingEntityHealthTransformer(), true);

        retransformLivingEntities(inst);
    }

    private static void retransformLivingEntities(Instrumentation inst) {
        java.util.List<Class<?>> toRetransform = new java.util.ArrayList<>();
        for (Class<?> loaded : inst.getAllLoadedClasses()) {
            if (isLivingEntitySubclass(loaded)) {
                toRetransform.add(loaded);
            }
        }

        if (toRetransform.isEmpty()) {
            System.out.println("[HealthRedirectAgent] No LivingEntity subclasses found for retransform");
            return;
        }

        System.out.println("[HealthRedirectAgent] Retransforming " + toRetransform.size()
                + " LivingEntity subclasses...");

        try {
            inst.retransformClasses(toRetransform.toArray(new Class<?>[0]));
            System.out.println("[HealthRedirectAgent] Retransform complete");
        } catch (Exception e) {
            System.err.println("[HealthRedirectAgent] Retransform failed: " + e.getMessage());
        }
    }

    private static boolean isLivingEntitySubclass(Class<?> clazz) {
        if (clazz == null || clazz.isInterface() || clazz.isPrimitive() || clazz.isArray()) {
            return false;
        }
        if (clazz.getName().startsWith("java.") || clazz.getName().startsWith("javax.")) {
            return false;
        }
        Class<?> superClass = clazz.getSuperclass();
        while (superClass != null) {
            if (superClass.getName().equals("net.minecraft.world.entity.LivingEntity")) {
                return true;
            }
            superClass = superClass.getSuperclass();
        }
        return false;
    }
}
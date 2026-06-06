package com.example.agtmod.client.sphere;

import java.lang.reflect.Method;


public final class ShaderPackCompat {
    private static boolean irisApiAbsent;
    private static Method irisGetInstance;
    private static Method irisIsShaderPackInUse;

    private ShaderPackCompat() {}

    public static boolean isShaderPackInUse() {
        if (irisApiAbsent) {
            return false;
        }
        try {
            if (irisGetInstance == null) {
                Class<?> irisApi = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                irisGetInstance = irisApi.getMethod("getInstance");
                irisIsShaderPackInUse = irisApi.getMethod("isShaderPackInUse");
            }
            Object api = irisGetInstance.invoke(null);
            Object r = irisIsShaderPackInUse.invoke(api);
            return Boolean.TRUE.equals(r);
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            irisApiAbsent = true;
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }
}

package com.example.agtmod.client.sphere;

import java.lang.reflect.Method;

/**
 * Iris / Oculus（Forge）光影包检测，仅用反射，编译期不依赖 Iris。
 */
public final class ShaderPackCompat {
    private static boolean irisApiAbsent;
    private static Method irisGetInstance;
    private static Method irisIsShaderPackInUse;

    private ShaderPackCompat() {}

    /** 玩家已启用光影包时返回 true；未安装 Iris API 或未加载光影时为 false。 */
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

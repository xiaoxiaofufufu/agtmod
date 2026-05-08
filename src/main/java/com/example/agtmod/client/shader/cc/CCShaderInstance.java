package com.example.agtmod.client.shader.cc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ChainedJsonException;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public final class CCShaderInstance extends ShaderInstance {
    private final List<Runnable> applyCallbacks = new LinkedList<>();

    private CCShaderInstance(ResourceProvider resourceProvider, ResourceLocation loc, VertexFormat format) throws IOException {
        super(resourceProvider, loc, format);
    }

    public static CCShaderInstance create(ResourceProvider resourceProvider, ResourceLocation loc, VertexFormat format) {
        try {
            return new CCShaderInstance(resourceProvider, loc, format);
        } catch (IOException ex) {
            // #region agent log
            debugLog("run-8", "H8", "ccshader-create-ioexception",
                    "{\"type\":\"" + ex.getClass().getName() + "\",\"msg\":\"" + String.valueOf(ex.getMessage()).replace("\"", "\\\"")
                            + "\",\"causeType\":\"" + (ex.getCause() == null ? "" : ex.getCause().getClass().getName())
                            + "\",\"causeMsg\":\"" + (ex.getCause() == null ? "" : String.valueOf(ex.getCause().getMessage()).replace("\"", "\\\"")) + "\"}");
            // #endregion
            throw new RuntimeException("Failed to initialize shader.", ex);
        }
    }

    private static void debugLog(String runId, String hypothesisId, String message, String dataJson) {
        try {
            String line = "{\"sessionId\":\"e1e40a\",\"runId\":\"" + runId + "\",\"hypothesisId\":\"" + hypothesisId
                    + "\",\"location\":\"CCShaderInstance\",\"message\":\"" + message + "\",\"data\":" + dataJson
                    + ",\"timestamp\":" + System.currentTimeMillis() + "}\n";
            Files.writeString(Path.of("e:/mcforgeenv/agtmod/debug-e1e40a.log"), line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception ignored) {
        }
    }

    public void onApply(Runnable callback) {
        applyCallbacks.add(callback);
    }

    @Override
    public void apply() {
        for (Runnable callback : applyCallbacks) callback.run();
        super.apply();
    }

    @Nullable
    @Override
    public CCUniform getUniform(@NotNull String name) {
        return (CCUniform) super.getUniform(name);
    }

    @Override
    protected void parseUniformNode(@NotNull JsonElement json) throws ChainedJsonException {
        JsonObject obj = GsonHelper.convertToJsonObject(json, "uniform");
        String name = GsonHelper.getAsString(obj, "name");
        String typeStr = GsonHelper.getAsString(obj, "type");
        UniformType type = UniformType.parse(typeStr);
        if (type == null) throw new ChainedJsonException("Invalid type '%s'".formatted(typeStr));
        int count = GsonHelper.getAsInt(obj, "count");
        switch (type) {
            case FLOAT -> {
                switch (count) {
                    case 2 -> type = UniformType.VEC2;
                    case 3 -> type = UniformType.VEC3;
                    case 4 -> type = UniformType.VEC4;
                }
            }
            case INT -> {
                switch (count) {
                    case 2 -> type = UniformType.I_VEC2;
                    case 3 -> type = UniformType.I_VEC3;
                    case 4 -> type = UniformType.I_VEC4;
                }
            }
            case U_INT -> {
                switch (count) {
                    case 2 -> type = UniformType.U_VEC2;
                    case 3 -> type = UniformType.U_VEC3;
                    case 4 -> type = UniformType.U_VEC4;
                }
            }
        }
        CCUniform uniform = CCUniform.makeUniform(name, type, count, this);
        JsonArray jsonValues = GsonHelper.getAsJsonArray(obj, "values");
        if (jsonValues.size() != count && jsonValues.size() > 1) {
            throw new ChainedJsonException("Invalid amount of values specified (expected " + count + ", found " + jsonValues.size() + ")");
        }
        switch (type.getCarrier()) {
            case INT, U_INT -> uniform.glUniformI(parseInts(count, jsonValues));
            case FLOAT, MATRIX -> uniform.glUniformF(false, parseFloats(count, jsonValues));
            case DOUBLE, D_MATRIX -> uniform.glUniformD(false, parseDoubles(count, jsonValues));
        }
        uniforms.add(uniform);
    }

    private static float[] parseFloats(int count, JsonArray jsonValues) throws ChainedJsonException {
        int i = 0;
        float[] values = new float[Math.max(count, 16)];
        for (JsonElement jsonValue : jsonValues) {
            try {
                values[i++] = GsonHelper.convertToFloat(jsonValue, "value");
            } catch (Exception ex) {
                ChainedJsonException chained = ChainedJsonException.forException(ex);
                chained.prependJsonKey("values[" + i + "]");
                throw chained;
            }
        }
        if (count > 1 && jsonValues.size() == 1) Arrays.fill(values, 1, values.length, values[0]);
        return Arrays.copyOfRange(values, 0, count);
    }

    private static int[] parseInts(int count, JsonArray jsonValues) throws ChainedJsonException {
        int i = 0;
        int[] values = new int[Math.max(count, 16)];
        for (JsonElement jsonValue : jsonValues) {
            try {
                values[i++] = GsonHelper.convertToInt(jsonValue, "value");
            } catch (Exception ex) {
                ChainedJsonException chained = ChainedJsonException.forException(ex);
                chained.prependJsonKey("values[" + i + "]");
                throw chained;
            }
        }
        if (count > 1 && jsonValues.size() == 1) Arrays.fill(values, 1, values.length, values[0]);
        return Arrays.copyOfRange(values, 0, count);
    }

    private static double[] parseDoubles(int count, JsonArray jsonValues) throws ChainedJsonException {
        int i = 0;
        double[] values = new double[Math.max(count, 16)];
        for (JsonElement jsonValue : jsonValues) {
            try {
                values[i++] = GsonHelper.convertToDouble(jsonValue, "value");
            } catch (Exception ex) {
                ChainedJsonException chained = ChainedJsonException.forException(ex);
                chained.prependJsonKey("values[" + i + "]");
                throw chained;
            }
        }
        if (count > 1 && jsonValues.size() == 1) Arrays.fill(values, 1, values.length, values[0]);
        return Arrays.copyOfRange(values, 0, count);
    }
}

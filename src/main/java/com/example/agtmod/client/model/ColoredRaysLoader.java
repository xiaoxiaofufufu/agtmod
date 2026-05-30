package com.example.agtmod.client.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

import java.util.function.Function;

public final class ColoredRaysLoader implements IGeometryLoader<ColoredRaysLoader.RaysGeometry> {

    public static final ColoredRaysLoader INSTANCE = new ColoredRaysLoader();

    private ColoredRaysLoader() {}

    @Override
    public RaysGeometry read(JsonObject modelContents, JsonDeserializationContext deserializationContext) throws JsonParseException {
        int rayCount = GsonHelper.getAsInt(modelContents, "ray_count", 16);
        float rayLength = GsonHelper.getAsFloat(modelContents, "ray_length", 0.5f);
        float rotationSpeed = GsonHelper.getAsFloat(modelContents, "rotation_speed", 30.0f);

        JsonObject clean = modelContents.deepCopy();
        clean.remove("loader");
        clean.remove("ray_count");
        clean.remove("ray_length");
        clean.remove("rotation_speed");
        BlockModel baseModel = deserializationContext.deserialize(clean, BlockModel.class);
        return new RaysGeometry(baseModel, rayCount, rayLength, rotationSpeed);
    }

    public static class RaysGeometry implements IUnbakedGeometry<RaysGeometry> {
        private final BlockModel baseModel;
        private final int rayCount;
        private final float rayLength;
        private final float rotationSpeed;

        public RaysGeometry(BlockModel baseModel, int rayCount, float rayLength, float rotationSpeed) {
            this.baseModel = baseModel;
            this.rayCount = rayCount;
            this.rayLength = rayLength;
            this.rotationSpeed = rotationSpeed;
        }

        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
                               Function<Material, TextureAtlasSprite> spriteGetter,
                               ModelState modelState, ItemOverrides overrides,
                               ResourceLocation modelLocation) {
            BakedModel baseBaked = baseModel.bake(baker, baseModel, spriteGetter, modelState, modelLocation, true);
            return new ColoredRaysBakedModel(baseBaked, rayCount, rayLength, rotationSpeed);
        }

        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, IGeometryBakingContext context) {
            baseModel.resolveParents(modelGetter);
        }
    }
}

package com.example.agtmod.client.model;

import com.example.agtmod.util.TransformUtils;
import com.example.agtmod.ExampleMod;
import com.example.agtmod.client.shader.CosmicShaders;
import com.example.agtmod.util.PerspectiveModelState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Transformation;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Name: Avaritia-forge / CosmicbakeModel
 * Author: cnlimiter
 * CreateTime: 2023/9/24 4:41
 * Description:
 */

public final class CosmicBakeModel implements BakedModel {
    private static final ItemModelGenerator ITEM_MODEL_GENERATOR = new ItemModelGenerator();
    private static final FaceBakery FACE_BAKERY = new FaceBakery();

    private final List<ResourceLocation> maskSprite;
    private final BakedModel wrapped;
    private final ItemOverrides overrideList;
    private ModelState parentState;
    @Nullable
    private LivingEntity entity;
    @Nullable
    private ClientLevel world;
    public CosmicBakeModel(final BakedModel wrapped, final List<ResourceLocation> maskSprite) {
        this.overrideList = new ItemOverrides() {
            @Override
            public BakedModel resolve(@NotNull BakedModel originalModel, @NotNull ItemStack stack, ClientLevel world, LivingEntity entity, int seed) {
                CosmicBakeModel.this.entity = entity;
                CosmicBakeModel.this.world = world == null ? (entity == null ? null : (ClientLevel) entity.level()) : world;
                return CosmicBakeModel.this.wrapped.getOverrides().resolve(originalModel, stack, world, entity, seed);
            }
        };
        this.wrapped = wrapped;
        this.parentState = TransformUtils.stateFromItemTransforms(wrapped.getTransforms());
        this.maskSprite = maskSprite;
    }

    public void renderItem(ItemStack stack, ItemDisplayContext transformType, PoseStack pStack, MultiBufferSource source, int light, int overlay) {
        BakedModel model = this.wrapped.getOverrides().resolve(this.wrapped, stack, this.world, this.entity, 0);
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        for (BakedModel bakedModel : model.getRenderPasses(stack, true)) {
            for (RenderType rendertype : bakedModel.getRenderTypes(stack, true)) {
                itemRenderer.renderModelLists(bakedModel, stack, light, overlay, pStack, source.getBuffer(rendertype));
            }
        }
        if (source instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch();
        }

        final Minecraft mc = Minecraft.getInstance();
        float yaw = 0.0f;
        float pitch = 0.0f;
        float scale = 1f;
        if (CosmicShaders.inventoryRender || transformType == ItemDisplayContext.GUI) {
            scale = 100.0F;
        } else {
            Camera camera = mc.gameRenderer != null ? mc.gameRenderer.getMainCamera() : null;
            if (camera != null) {
                yaw = (float) (camera.getYRot() * 2.0f * Math.PI / 360.0);
                pitch = -(float) (camera.getXRot() * 2.0f * Math.PI / 360.0);
            }
        }

        if (CosmicShaders.cosmicTime == null || CosmicShaders.cosmicYaw == null || CosmicShaders.cosmicPitch == null
                || CosmicShaders.cosmicExternalScale == null || CosmicShaders.cosmicOpacity == null || CosmicShaders.cosmicUVs == null) {
            return;
        }
        CosmicShaders.cosmicTime.set((System.currentTimeMillis() - CosmicShaders.renderTime) / 2000.0F);
        CosmicShaders.cosmicYaw.set(yaw);
        CosmicShaders.cosmicPitch.set(pitch);
        CosmicShaders.cosmicExternalScale.set(scale);
        CosmicShaders.cosmicOpacity.set(1.0F);

        for (int i = 0; i < 10; ++i) {
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "item/misc/cosmic_" + i));
            CosmicShaders.COSMIC_UVS[i * 4] = sprite.getU0();
            CosmicShaders.COSMIC_UVS[i * 4 + 1] = sprite.getV0();
            CosmicShaders.COSMIC_UVS[i * 4 + 2] = sprite.getU1();
            CosmicShaders.COSMIC_UVS[i * 4 + 3] = sprite.getV1();
        }
        CosmicShaders.cosmicUVs.set(CosmicShaders.COSMIC_UVS);

        final VertexConsumer cons = source.getBuffer(CosmicShaders.COSMIC_RENDER_TYPE);
        if (this.maskSprite.isEmpty()) {
            return;
        }
        List<TextureAtlasSprite> atlasSprites = new ArrayList<>();
        for (ResourceLocation res : this.maskSprite) {
            atlasSprites.add(mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(res));
        }
        LinkedList<BakedQuad> quads = new LinkedList<>();
        for (int i = 0; i < atlasSprites.size(); i++) {
            TextureAtlasSprite sprite = atlasSprites.get(i);
            List<BlockElement> unbaked = ITEM_MODEL_GENERATOR.processFrames(i, "layer" + i, sprite.contents());
            for (BlockElement element : unbaked) {
                for (Map.Entry<Direction, BlockElementFace> entry : element.faces.entrySet()) {
                    quads.add(FACE_BAKERY.bakeQuad(
                            element.from,
                            element.to,
                            entry.getValue(),
                            sprite,
                            entry.getKey(),
                            new PerspectiveModelState(Map.of()),
                            element.rotation,
                            element.shade,
                            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "dynamic")
                    ));
                }
            }
        }
        if (!quads.isEmpty()) {
            mc.getItemRenderer().renderQuadList(pStack, cons, quads, stack, light, overlay);
        }
    }

    public @Nullable PerspectiveModelState getModelState() {
        return (PerspectiveModelState) this.parentState;
    }

    @Override
    public @NotNull BakedModel applyTransform(@NotNull ItemDisplayContext context, @NotNull PoseStack pStack, boolean leftFlip) {
        PerspectiveModelState modelState = (PerspectiveModelState) this.parentState;
        if (modelState != null) {
            Transformation transform = modelState.getTransform(context);
            Vector3f trans = transform.getTranslation();
            Vector3f scale = transform.getScale();
            pStack.translate(trans.x(), trans.y(), trans.z());
            pStack.mulPose(transform.getLeftRotation());
            pStack.scale(scale.x(), scale.y(), scale.z());
            pStack.mulPose(transform.getRightRotation());
//            if (leftFlip) pStack.mulPose(Axis.YN.rotationDegrees(180.0f));
            return this;
        }
        return BakedModel.super.applyTransform(context, pStack, leftFlip);
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand) {
        return Collections.emptyList();
    }

    @Override
    public @NotNull TextureAtlasSprite getParticleIcon() {
        return this.wrapped.getParticleIcon();
    }

    @Override
    public @NotNull TextureAtlasSprite getParticleIcon(@NotNull ModelData data) {
        return this.wrapped.getParticleIcon(data);
    }

    @Override
    public @NotNull ItemOverrides getOverrides() {
        return this.overrideList;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.wrapped.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return this.wrapped.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return this.wrapped.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return true;
    }
}

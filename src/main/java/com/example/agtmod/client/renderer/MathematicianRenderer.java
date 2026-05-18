package com.example.agtmod.client.renderer;

import com.example.agtmod.entity.MathematicianMob;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** 玩家骨架（Steve 粗手臂）+ 按档位专用皮肤 {@link MathematicianSkins}。 */
public class MathematicianRenderer extends MobRenderer<MathematicianMob, PlayerModel<MathematicianMob>> {

    public MathematicianRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull MathematicianMob entity) {
        if(entity.getMathematicianTier().getIndex() != 0)return DefaultPlayerSkin.getDefaultSkin(entity.getUUID());
        return MathematicianSkins.textureFor(entity.getMathematicianTier());
    }

    @Override
    protected void scale(MathematicianMob entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public void render(MathematicianMob entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.attackTime = entity.getAttackAnim(partialTicks);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}

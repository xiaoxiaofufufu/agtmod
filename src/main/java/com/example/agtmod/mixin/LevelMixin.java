package com.example.agtmod.mixin;

import com.example.agtmod.world.dimension.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 星空平坦维度：拦截爆炸等导致的 destroyBlock（BreakEvent 未必覆盖全部路径）。
 */
@Mixin(Level.class)
public abstract class LevelMixin {

    @Inject(
            method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z",
            at = @At("HEAD"),
            cancellable = true)
    private void agtmod$starFlatNoDestroy(BlockPos pos, boolean drop, Entity entity, int recursion, CallbackInfoReturnable<Boolean> cir) {
        Level self = (Level) (Object) this;
        if (!ModDimensions.isStarFlat(self.dimension())) {
            return;
        }
        if (entity instanceof Player p && p.getAbilities().instabuild) {
            return;
        }
        cir.setReturnValue(false);
    }
}

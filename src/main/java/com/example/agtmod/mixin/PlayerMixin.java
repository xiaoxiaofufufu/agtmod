package com.example.agtmod.mixin;

import com.example.agtmod.event.MathAttackEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Player.class, priority = Integer.MAX_VALUE)
public abstract class PlayerMixin extends LivingEntity {


    protected PlayerMixin(EntityType<? extends LivingEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }



    @Inject(method = "attack", at = @At(value = "HEAD"))
    public void attackMixin(Entity pTarget, CallbackInfo ci) {
        if (pTarget instanceof LivingEntity living) {
            MinecraftForge.EVENT_BUS.post(new MathAttackEvent((Player) (Object) this, living));
            ((Player) (Object) this).sendSystemMessage(Component.literal("触发袭击事件"));
        }
    }

}

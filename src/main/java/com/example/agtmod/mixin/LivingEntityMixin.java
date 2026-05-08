package com.example.agtmod.mixin;

import com.example.agtmod.damage.MathDamageSources;
import com.example.agtmod.damage.TrueDamageService;
import com.example.agtmod.damage.TrueHealthManager;
import com.example.agtmod.entity.MathematicianMob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LivingEntity.class, priority = 12000)
public abstract class LivingEntityMixin extends Entity {

    public LivingEntityMixin(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Shadow
    protected abstract void playHurtSound(DamageSource damageSource);

    @Inject(method = {"<clinit>"}, at = @At("TAIL"))
    private static void clinit(CallbackInfo ci) {
        TrueHealthManager.MATH_REAL_HEALTH_DATA = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.FLOAT);
    }

    @Inject(method = "getHealth", at = @At("RETURN"), cancellable = true)
    public void getHealthMixin(CallbackInfoReturnable<Float> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        cir.setReturnValue(TrueHealthManager.getEffectiveHealth(entity));
    }

    @Inject(method = "setHealth", at = @At("HEAD"), cancellable = true)
    public void setHealthMixin(float health, CallbackInfo ci) {
        ci.cancel();
        LivingEntity entity = (LivingEntity) (Object) this;
        float cur = TrueHealthManager.getEffectiveHealth(entity);
        float delta = health - cur;
        if (delta < 0.0F && entity instanceof MathematicianMob mob) {
            float dmg = -delta;
            dmg = mob.applyNonRealDamageCap(dmg, null);
            health = cur - dmg;
        }
        TrueHealthManager.setTrueHealth(entity, health, null);
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    public void defineSynchedDataTail(CallbackInfo ci) {
        this.entityData.define(TrueHealthManager.MATH_REAL_HEALTH_DATA, TrueHealthManager.UNINITIALIZED);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void agtmod$tickBootstrapTrueHealth(CallbackInfo ci) {
        TrueHealthManager.ensureInitialized((LivingEntity) (Object) this);
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void agtmod$shortCircuitMathRealDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!source.is(MathDamageSources.MATH_REAL_DAMAGE)) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) {
            cir.setReturnValue(false);
            cir.cancel();
            return;
        }
        boolean applied = TrueDamageService.applyMathRealDamagePipeline(self, amount, source);
        if (applied) {
            this.playHurtSound(source != null ? source : self.damageSources().generic());
        }
        cir.setReturnValue(applied);
        cir.cancel();
    }

    /** 双保险：仅走 {@link LivingEntity#actuallyHurt} 时仍在此短路真实伤害，避免后续对伤害量的改写。 */
    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    private void agtmod$shortCircuitActuallyHurtMathReal(DamageSource source, float damageAmount, CallbackInfo ci) {
        if (!source.is(MathDamageSources.MATH_REAL_DAMAGE)) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) {
            ci.cancel();
            return;
        }
        boolean applied = TrueDamageService.applyMathRealDamagePipeline(self, damageAmount, source);
        if (applied) {
            this.playHurtSound(source != null ? source : self.damageSources().generic());
        }
        ci.cancel();
    }

    /** 权威池已为 0 但仍存活时的兜底（防止第三方改写 health 导致不同步）。 */
    @Inject(method = "tick", at = @At("TAIL"))
    private void agtmod$authorityDeathGate(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide() || !self.isAlive() || self.isDeadOrDying()) {
            return;
        }
        if (TrueHealthManager.getEffectiveHealth(self) <= 0.0F) {
            self.die(self.damageSources().generic());
        }
    }

    @Inject(method = {"addAdditionalSaveData"}, at = @At("TAIL"))
    private void addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        LivingEntity living = (LivingEntity) (Object) this;
        tag.putFloat("Math_Real_Health", TrueHealthManager.getEffectiveHealth(living));
    }

    @Inject(method = {"readAdditionalSaveData"}, at = @At("TAIL"))
    private void readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        LivingEntity living = (LivingEntity) (Object) this;
        TrueHealthManager.applyLoadedNbt(living, tag);
    }
}

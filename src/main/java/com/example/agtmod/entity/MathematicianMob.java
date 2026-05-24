package com.example.agtmod.entity;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.damage.MathDamageSources;
import com.example.agtmod.damage.TrueDamageService;
import com.example.agtmod.mathgame.MathGameSessionManager;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.particle.ModParticles;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 数学家：默认对玩家中立，被玩家攻击后追击并释放「数学」真实伤害（节奏见 {@link MathematicianTier}）。
 */
public class MathematicianMob extends PathfinderMob {

    private static final EntityDataAccessor<Byte> DATA_TIER =
            SynchedEntityData.defineId(MathematicianMob.class, EntityDataSerializers.BYTE);

    private int mathPulseCooldown = 25;
    private int sphereEchoCooldown;
    private int cyberPressureCooldown;

    private long damageCapWindowSerial = Long.MIN_VALUE;
    /** 当前窗口内已累计承受的「非 math_real」伤害 */
    private float nonRealDamageUsedInWindow;

    /**
     * 与玩家进行思维交易（准备界面 / 做题）时冻结位移，避免走远导致交互与结算失效。
     * 支持多场会话叠加计数（极少见），{@link #pushMathTradeSession()} / {@link #popMathTradeSession()} 成对调用。
     */
    private int mathTradeSessionDepth;

    public MathematicianMob(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!this.level().isClientSide()) {
            refreshName();
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_TIER, (byte) 0);
    }

    public MathematicianTier getMathematicianTier() {
        return MathematicianTier.fromIndex(this.entityData.get(DATA_TIER));
    }

    public void setMathematicianTier(MathematicianTier tier) {
        this.entityData.set(DATA_TIER, tier.getIndex());
        refreshName();
    }

    public void setMathematicianTier(byte index) {
        this.entityData.set(DATA_TIER, index);
        refreshName();
    }

    /** 玩家开启一场与本数学家关联的思维交易会话时调用。 */
    public void pushMathTradeSession() {
        if (!this.level().isClientSide()) {
            this.mathTradeSessionDepth++;
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    /** 会话结束（提交、超时、放弃或强制清理）时调用，与 {@link #pushMathTradeSession()} 配对。 */
    public void popMathTradeSession() {
        if (!this.level().isClientSide() && this.mathTradeSessionDepth > 0) {
            this.mathTradeSessionDepth--;
            if (this.mathTradeSessionDepth == 0) {
                this.getNavigation().stop();
            }
        }
    }

    /** 实体移除或清空所有与该数学家关联的会话时使用。 */
    public void clearMathTradeSessions() {
        if (!this.level().isClientSide()) {
            this.mathTradeSessionDepth = 0;
            this.getNavigation().stop();
        }
    }

    public boolean isMathTradeMovementFrozen() {
        return this.mathTradeSessionDepth > 0;
    }

    private void refreshName() {
        if (!this.level().isClientSide()) {
            this.setCustomName(getTierDisplayName());
            this.setCustomNameVisible(true);
        }
    }

    public Component getTierDisplayName() {
        MathematicianTier t = getMathematicianTier();
        return Component.translatable("entity." + ExampleMod.MODID + ".mathematician.tier." + t.getIndex());
    }

    @Override
    public Component getName() {
        if (this.hasCustomName()) {
            return super.getName();
        }
        return getTierDisplayName();
    }

    /**
     * 对「非权威真实伤害」施加频率上限：不影响 {@link MathDamageSources#MATH_REAL_DAMAGE}。
     * 由 {@link com.example.agtmod.event.listener.MathematicianDamageEvents} 与 {@link com.example.agtmod.damage.TrueHealthManager} 共用同一预算。
     */
    public float applyNonRealDamageCap(float amount, @Nullable DamageSource source) {
        if (amount <= 0.0F || this.level().isClientSide()) {
            return amount;
        }
        if (source != null && source.is(MathDamageSources.MATH_REAL_DAMAGE)) {
            return amount;
        }
        MathematicianTier tier = getMathematicianTier();
        int windowTicks = tier.incomingDamageCapWindowTicks();
        float cap = tier.incomingDamageCapPerWindow();
        long idx = this.level().getGameTime() / windowTicks;
        if (idx != damageCapWindowSerial) {
            damageCapWindowSerial = idx;
            nonRealDamageUsedInWindow = 0.0F;
        }
        float room = cap - nonRealDamageUsedInWindow;
        float applied = Math.min(amount, Math.max(0.0F, room));
        nonRealDamageUsedInWindow += applied;
        return applied;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (!this.level().isClientSide() && attacker instanceof Player player) {
            this.setTarget(player);
            this.setLastHurtByMob(player);
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && isMathTradeMovementFrozen()) {
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || !(target instanceof Player player)) {
            return;
        }
        if (this.distanceToSqr(target) > (double) this.getAttributeValue(Attributes.FOLLOW_RANGE) * this.getAttributeValue(Attributes.FOLLOW_RANGE)) {
            return;
        }

        MathematicianTier tier = getMathematicianTier();

        if (--mathPulseCooldown <= 0) {
            mathPulseCooldown = tier.pulseIntervalTicks();
            double dmg = tier.basePulseTrueDamage();
            TrueDamageService.applyDirectFromAttacker(player, dmg, this);
            Vec3 start = this.getEyePosition(1.0F);
            Vec3 end = player.getPosition(1.0F);

            ModNetwork.broadcastMathRay(this, new Vec3(start.x,start.y - 0.3,start.z),new Vec3(end.x,end.y + 0.5,end.z));
            serverLevel.playSound((Entity) null,this.blockPosition(), SoundRegistry.ELDRITCH_BLAST.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            spawnMathParticles(serverLevel, player);
        }

        int sphereEvery = tier.sphereEchoIntervalTicks();
        if (sphereEvery > 0) {
            if (--sphereEchoCooldown <= 0) {
                sphereEchoCooldown = sphereEvery;
                double cx = this.getX();
                double cz = this.getZ();
                double cy = this.getY() + this.getBbHeight() * 0.5;
                ModNetwork.broadcastExpandingStarSphere(this, cx, cy, cz,(float) tier.sphereEchoRadius() , 20, 20 * 15);

            }
        }
    }

    /** 仿 MathAbilityConfig#sphereProcess：按最大生命值比例施加真实伤害（略低于玩家技能以免过强）。 */
    private void applySphereEcho(ServerLevel level, MathematicianTier tier, LivingEntity focus) {
        double r = tier.sphereEchoRadius();
        Vec3 c = this.position();
        AABB box = new AABB(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r);
        List<Entity> entities = level.getEntities(this, box, e -> e instanceof LivingEntity living && living != this && living.isAlive());
        for (Entity e : entities) {
            if (!(e instanceof LivingEntity living)) {
                continue;
            }
            if (living.distanceToSqr(this) > r * r) {
                continue;
            }
            float maxHealth = living.getMaxHealth();
            double factor;
            if (maxHealth <= 20) {
                factor = 0.0010;
            } else if (maxHealth <= 100) {
                factor = 0.0014;
            } else if (maxHealth <= 1000) {
                factor = 0.0018;
            } else {
                factor = 0.0022;
            }
            TrueDamageService.applyDirectFromAttacker(living, maxHealth * factor, this);
            spawnMathParticles(level, living);
        }
        spawnMathParticles(level, focus);
    }

    private static void spawnMathParticles(ServerLevel level, LivingEntity at) {
        for (int i = 0; i < 5; i++) {
            double xs = (level.random.nextDouble() - 0.5) * 0.5;
            double ys = level.random.nextDouble() * 0.5;
            double zs = (level.random.nextDouble() - 0.5) * 0.5;
            level.sendParticles(
                    ModParticles.HURT_PARTICLE.get(),
                    at.getX(), at.getY() + at.getBbHeight() * 0.5, at.getZ(),
                    0, xs, ys, zs, 1.0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("MathematicianTier", this.entityData.get(DATA_TIER));
        tag.putLong("MathDamageCapWin", damageCapWindowSerial);
        tag.putFloat("MathDamageCapUsed", nonRealDamageUsedInWindow);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MathematicianTier")) {
            setMathematicianTier(tag.getByte("MathematicianTier"));
        }
        if (tag.contains("MathDamageCapWin")) {
            damageCapWindowSerial = tag.getLong("MathDamageCapWin");
        }
        if (tag.contains("MathDamageCapUsed")) {
            nonRealDamageUsedInWindow = tag.getFloat("MathDamageCapUsed");
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_TIER.equals(key) && this.level().isClientSide()) {
            refreshName();
        }
    }

    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dimensions) {
        return dimensions.height * 0.92F;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        return MathGameSessionManager.tryOpenMathematicianHub(player, this, hand);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!level().isClientSide() && level() instanceof ServerLevel serverLevel) {
            MathGameSessionManager.clearSessionsForMob(serverLevel, getUUID());
        }
        super.remove(reason);
    }
}

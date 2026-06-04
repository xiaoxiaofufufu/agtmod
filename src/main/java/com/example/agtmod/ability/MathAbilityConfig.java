package com.example.agtmod.ability;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.attribute.ModAttributes;
import com.example.agtmod.damage.MathDamageSources;
import com.example.agtmod.damage.TrueDamageService;
import com.example.agtmod.damage.damagesource.ModDamageSource;
import com.example.agtmod.event.listener.ForgeEventListener;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.item.curio.GeometryLocketItem;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.pedestal.PedestalRayHandler;
import com.example.agtmod.particle.ModParticles;
import com.kurome.ageofmythology.model.Ability;
import com.kurome.ageofmythology.model.MorphData;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.common.CuriosConfig;
import z1gned.goetyrevelation.event.LivingTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID,bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MathAbilityConfig {

    public static class SphereAbility {
        int startTimeTick;
        int remainTimeTick;
        int TotalTimeTick;
        Level level;

        public SphereAbility(int startTimeTick, int remainTimeTick, int TotalTimeTick,Level level) {
            this.startTimeTick = startTimeTick;
            this.remainTimeTick = remainTimeTick;
            this.TotalTimeTick = TotalTimeTick;
            this.level = level;
        }

        public Level getLevel() {
            return level;
        }

        void setLevel(Level level) {this.level = level;}

        int getStartTimeTick(){
            return startTimeTick;
        }
        public int getRemainTimeTick(){
            return remainTimeTick;
        }
        int getTotalTimeTick(){
            return TotalTimeTick;
        }

        void setStartTimeTick(int startTimeTick){
            this.startTimeTick = startTimeTick;
        }

        public void setRemainTimeTick(int remainTimeTick){
            this.remainTimeTick = remainTimeTick;
        }

        void setTotalTimeTick(int TotalTimeTick){
            this.TotalTimeTick = TotalTimeTick;
        }

    }

    public MathAbilityConfig() {}

    public static Map<String,SphereAbility> SphereAbilities = new HashMap<>();

    public static Ability activeBrainSpell(){
        return new Ability(new MorphData(Component.translatable("agtmod.skill.active_brain_spell"),Component.translatable("agtmod.skill.active_brain_spell_desc"), AgtModItems.MATHNOTE.get()),(Level level, LivingEntity livingEntity, Player player) ->{
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                ModNetwork.sendCyberGlitch(serverPlayer, 1.0F);
                ForgeEventListener.startActiveBrainSkillBoost(serverPlayer);
                level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        });
    }

    /** 沿视线射出黑白几何射线；动画在 {@link SkillCastPresentation#animationDelayTicks()} 后播放，射线在 {@link SkillCastPresentation#effectDelayTicks()} 后发射。 */
    public static Ability geometricRaySpell() {
        return new Ability(
                new MorphData(
                        Component.translatable("agtmod.skill.geometric_ray"),
                        Component.translatable("agtmod.skill.geometric_ray_desc"),
                        AgtModItems.MATHEMATICAL_LOGIC.get()
                ),
                (Level level, LivingEntity livingEntity, Player player) -> {
                    if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                        Vec3 start = serverPlayer.getEyePosition(1.0F);
                        MathRayTrace.BeamResult result = MathRayTrace.traceRefined(serverPlayer, 96.0D);
                        ModNetwork.broadcastMathRay(serverPlayer, start, result.end());
                        level.playSound((Entity) null,serverPlayer.blockPosition(), SoundRegistry.ELDRITCH_BLAST.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                        if (result.hitEntity() instanceof LivingEntity target && target.isAlive()) {
                            double math_damage = player.getAttributeValue(ModAttributes.MATH_DAMAGE.get());
                            target.hurt(new ModDamageSource(MathDamageSources.MATH_DAMAGE,player),(float) math_damage);
                            HashSet<UUID> mathHitSet = new HashSet<>();
                            mathHitSet.add(target.getUUID());
                            double math_real_damage = player.getAttributeValue(ModAttributes.MATH_REAL_DAMAGE.get());
                            double primaryRealDamage = math_real_damage * 0.5D;
                            TrueDamageService.applyDirectFromAttacker(target, primaryRealDamage, serverPlayer);
                            HashSet<UUID> hitSet = new HashSet<>();
                            hitSet.add(target.getUUID());
                            if(GeometryLocketItem.isPlayerWearingLocket(player)) {
                                fractalPropagationHurt(serverPlayer, target, math_damage, math_damage, level, mathHitSet);
                                fractalPropagation(serverPlayer, target, primaryRealDamage, primaryRealDamage, level, hitSet);
                            }
                            double kx = serverPlayer.getX() - target.getX();
                            double kz = serverPlayer.getZ() - target.getZ();
                            while (kx * kx + kz * kz < 1.0E-4) {
                                kx = (target.getRandom().nextDouble() - target.getRandom().nextDouble()) * 0.01;
                                kz = (target.getRandom().nextDouble() - target.getRandom().nextDouble()) * 0.01;
                            }
                            target.knockback(0.4D, kx, kz);
                            target.hurtMarked = true;
                        }
                        if (result.hitBlock() != null && result.hitEntity() == null) {
                            PedestalRayHandler.onRayHitBlock(serverPlayer, result.hitBlock());
                        }
                    }
                }
        );
    }

    /** 全服可见：1 秒内半径展开至 64，再维持 15 秒；球心跟随施法者 */
    public static Ability expandingStarSphereSpell() {
        return new Ability(new MorphData(
                Component.translatable("agtmod.skill.expanding_star_sphere"),
                Component.translatable("agtmod.skill.expanding_star_sphere_desc"),
                AgtModItems.DIFFERENTIAL_GEOMETRY.get()
        ), (Level level, LivingEntity livingEntity, Player player) -> {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                if(!SphereAbilities.containsKey(player.getUUID().toString())) {
                    double cx = player.getX();
                    double cy = player.getY() + player.getBbHeight() * 0.5D;
                    double cz = player.getZ();
                    int expand = 20;
                    int hold = 20 * 15;
                    ModNetwork.broadcastExpandingStarSphere(serverPlayer, cx, cy, cz, 64.0F, expand, hold);
                    SphereAbilities.put(player.getUUID().toString(), new SphereAbility(0, 320, 320,level));
                }
            }

        });
    }


    @SubscribeEvent
    public static void sphereProcess(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if(SphereAbilities.containsKey(player.getUUID().toString()) && player.level() instanceof ServerLevel level) {
            SphereAbility ability = SphereAbilities.get(player.getUUID().toString());
            if(ability.getRemainTimeTick() <= 0) {
                SphereAbilities.remove(player.getUUID().toString());
                return;
            } else if (ability.getRemainTimeTick() >= 1) {
                int remainTime = ability.getRemainTimeTick();
                ability.setRemainTimeTick(remainTime - 1);
                double multiplier = (320 - remainTime) / 20.0D > 1 ? 1.0D : (320 - remainTime) / 20.0D;
                AABB aabb = new AABB(player.getX() - 64 * multiplier,player.getY() - 64 * multiplier,player.getZ() - 64 * multiplier,player.getX() + 64 * multiplier,player.getY() + 64 * multiplier,player.getZ() + 64 * multiplier);
                List<Entity> listEntities = ability.getLevel().getEntities(player,aabb);
                for(Entity entity : listEntities) {
                    if (entity instanceof LivingEntity living) {
                        if(!living.isDeadOrDying() && living.isAlive()){
                            int geometryBonus = GeometryLocketItem.isPlayerWearingLocket(player) ? 2 : 1;
                            float maxHealth = living.getMaxHealth();
                            if(maxHealth <= 20){
                                TrueDamageService.applyDirectFromAttacker(living,maxHealth * 0.0015 * geometryBonus,player);
                                modSendParticles(level,living);
                            }else if(maxHealth > 20 && maxHealth<= 1000){
                                TrueDamageService.applyDirectFromAttacker(living,maxHealth * 0.0020 * geometryBonus,player);
                                modSendParticles(level,living);
                            }else if(maxHealth > 1000 && maxHealth <= 10000){
                                TrueDamageService.applyDirectFromAttacker(living,maxHealth * 0.0025 * geometryBonus,player);
                                modSendParticles(level,living);
                            }else if(maxHealth > 10000){
                                TrueDamageService.applyDirectFromAttacker(living,maxHealth * 0.0035 * geometryBonus,player);
                                modSendParticles(level,living);
                            }
                        }
                    }
                }
            }
        }

    }

//    @SubscribeEvent
//    public static void sphereLivingProcess() {}


    private static void fractalPropagation(ServerPlayer player, LivingEntity source, double currentDamage, double originalDamage, Level level, HashSet<UUID> hitSet) {
        if (currentDamage < originalDamage * 0.01) return;
        if (!(level instanceof ServerLevel serverLevel)) return;

        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                source.getBoundingBox().inflate(4),
                e -> e != player && e != source && e.isAlive() && !hitSet.contains(e.getUUID()));

        if (nearby.isEmpty()) return;

        LivingEntity nextTarget = nearby.get(level.random.nextInt(nearby.size()));
        hitSet.add(nextTarget.getUUID());
        double nextDamage = currentDamage * 0.5;
        TrueDamageService.applyDirectFromAttacker(nextTarget, nextDamage, player);
        modSendParticles(serverLevel, nextTarget);

        fractalPropagation(player, nextTarget, nextDamage, originalDamage, level, hitSet);
    }

    /** 普通数学伤害（MATH_DAMAGE）的分形传播，用 hurt() 保持一致 */
    private static void fractalPropagationHurt(ServerPlayer player, LivingEntity source, double currentDamage, double originalDamage, Level level, HashSet<UUID> hitSet) {
        if (currentDamage < originalDamage * 0.01) return;
        if (!(level instanceof ServerLevel serverLevel)) return;

        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                source.getBoundingBox().inflate(4),
                e -> e != player && e != source && e.isAlive() && !hitSet.contains(e.getUUID()));

        if (nearby.isEmpty()) return;

        LivingEntity nextTarget = nearby.get(level.random.nextInt(nearby.size()));
        hitSet.add(nextTarget.getUUID());
        double nextDamage = currentDamage * 0.5;
        nextTarget.hurt(new ModDamageSource(MathDamageSources.MATH_DAMAGE, player), (float) nextDamage);
        modSendParticles(serverLevel, nextTarget);

        fractalPropagationHurt(player, nextTarget, nextDamage, originalDamage, level, hitSet);
    }

    public static void modSendParticles(ServerLevel level,LivingEntity living){
        for (int i = 0; i < 4; i++) {
            double xSpeed = (level.random.nextDouble() - 0.5) * 0.5;
            double ySpeed = level.random.nextDouble() * 0.5;
            double zSpeed = (level.random.nextDouble() - 0.5) * 0.5;

            level.sendParticles(
                    ModParticles.HURT_PARTICLE.get(),
                    living.getX(), living.getY() + living.getBbHeight() / 2, living.getZ(),
                    0,
                    xSpeed, ySpeed, zSpeed,
                    1.0
            );
        }
    }

}

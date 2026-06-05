package com.example.agtmod.event.listener;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.attribute.ModAttributes;
import com.example.agtmod.damage.MathDamageSources;
import com.example.agtmod.damage.TrueDamageService;
import com.example.agtmod.damage.damagesource.ModDamageSource;
import com.example.agtmod.event.MathAttackEvent;
import com.example.agtmod.mathgame.MathGameSessionManager;
import com.example.agtmod.particle.ModParticles;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import org.checkerframework.checker.units.qual.A;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID,bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEventListener {

    private static final UUID ARMOR_BONUS_UUID = UUID.fromString("12345678-1234-1234-1234-1234567890ab");
    private static final UUID HEALTH_BONUS_UUID = UUID.fromString("87654321-4321-4321-4321-ba0987654321");
    private static final UUID ATTACK_BONUS_UUID = UUID.fromString("12345678-1234-1234-1234-1234567890b1");
    private static final UUID ATTACK_BONUS_UUID_MUL = UUID.fromString("12345678-1234-1234-1234-1234567890ac");
    private static final UUID MATH_REAL_DAMAGE_UUID = UUID.fromString("12345678-1234-1234-1234-1234567890ad");
    private static final UUID MATH_DAMAGE_UUID = UUID.fromString("12345678-1234-1234-1234-1234567890ae");
    private static final UUID MATH_DAMAGE_MULTIPLY_UUID = UUID.fromString("12345678-1234-1234-1234-1234567890af");
    private static final UUID DEDUCTION_OF_DAMAGE_UUID = UUID.fromString("12345678-1234-1234-1234-1234567890b0");


    private static final int ACTIVE_BRAIN_SKILL_TICKS = 15 * 20;
    private static final Map<UUID, Integer> ACTIVE_BRAIN_SKILL_REMAINING_TICKS = new HashMap<>();

    public static void startActiveBrainSkillBoost(ServerPlayer player) {
        ACTIVE_BRAIN_SKILL_REMAINING_TICKS.put(player.getUUID(), ACTIVE_BRAIN_SKILL_TICKS);
    }


    @SubscribeEvent
    public static void mathAttackEvent(MathAttackEvent event){
        LivingEntity attacker = event.getAttacker();
        LivingEntity hurtEntity = event.getHurtEntity();
        if (attacker.level().isClientSide()) {
            return;
        }
        AttributeMap map = attacker.getAttributes();
        AttributeInstance mathDmg = map.getInstance(ModAttributes.MATH_DAMAGE.get());
        AttributeInstance mathReal = map.getInstance(ModAttributes.MATH_REAL_DAMAGE.get());
        double a = mathDmg != null ? mathDmg.getValue() : 0.0D;
        if (a != 0.0D) {
            hurtEntity.hurt(new ModDamageSource(MathDamageSources.MATH_DAMAGE, attacker), (float) a);
        }
        double b = mathReal != null ? mathReal.getValue() : 0.0D;

        //添加粒子
        if(hurtEntity.level() instanceof ServerLevel serverLevel){
            int particleCount = Math.min((int)(b / 2),100);
            for (int i = 0; i < particleCount; i++) {
                double xSpeed = (serverLevel.random.nextDouble() - 0.5) * 0.5;
                double ySpeed = serverLevel.random.nextDouble() * 0.5;
                double zSpeed = (serverLevel.random.nextDouble() - 0.5) * 0.5;

                serverLevel.sendParticles(
                        ModParticles.HURT_PARTICLE.get(),
                        hurtEntity.getX(), hurtEntity.getY() + hurtEntity.getBbHeight() / 2, hurtEntity.getZ(),
                        0,
                        xSpeed, ySpeed, zSpeed,
                        1.0
                );
            }
        }

        if (b != 0.0D) {
            TrueDamageService.applyDirectFromAttacker(hurtEntity, b, attacker);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void livingTickEvent(TickEvent.PlayerTickEvent event){
        Player player = event.player;
        double point = player.getAttributeValue(ModAttributes.KNOWLEDGE_POINT.get());
        double comprehension = player.getAttributeValue(ModAttributes.KNOWLEDGE_COMPREHENSION.get());
        double construction = player.getAttributeValue(ModAttributes.CONSTRUCT_OF_GEOMETRY.get());


        AttributeInstance attack_damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance geometry_damage = player.getAttribute(ModAttributes.MATH_DAMAGE.get());
        AttributeInstance deduction_of_damage = player.getAttribute(ModAttributes.DEDUCTION_OF_DAMAGE.get());


        AttributeModifier attack_damage_modifier = new AttributeModifier(ATTACK_BONUS_UUID,"attack_modifier",point * 2, AttributeModifier.Operation.ADDITION);
        AttributeModifier attack_damage_modifier_mul = new AttributeModifier(ATTACK_BONUS_UUID_MUL,"attack_modifier_mul",(comprehension - 1) / 3.0D,AttributeModifier.Operation.MULTIPLY_BASE);
        AttributeModifier geometry_damage_modifier = new AttributeModifier(MATH_DAMAGE_UUID,"geometry_damage_modifier",point , AttributeModifier.Operation.ADDITION);
        AttributeModifier geometry_damage_modifier_multiply = new AttributeModifier(MATH_DAMAGE_MULTIPLY_UUID,"geometry_damage_multiply_modifier",comprehension - 1,AttributeModifier.Operation.MULTIPLY_TOTAL);
        AttributeModifier deduction_of_damage_modifier = new AttributeModifier(DEDUCTION_OF_DAMAGE_UUID,"deduction_of_damage_modifier",(comprehension - 1) / 3, AttributeModifier.Operation.ADDITION);

        if(deduction_of_damage != null){
            deduction_of_damage.removeModifier(deduction_of_damage_modifier);
            deduction_of_damage.addPermanentModifier(deduction_of_damage_modifier);
        }
        if(attack_damage != null){
            attack_damage.removeModifier(attack_damage_modifier);
            attack_damage.addPermanentModifier(attack_damage_modifier);
            attack_damage.removeModifier(attack_damage_modifier_mul);
            attack_damage.addPermanentModifier(attack_damage_modifier_mul);
        }
        if(geometry_damage != null){
            geometry_damage.removeModifier(geometry_damage_modifier);
            geometry_damage.addPermanentModifier(geometry_damage_modifier);
            geometry_damage.removeModifier(geometry_damage_modifier_multiply);
            geometry_damage.addPermanentModifier(geometry_damage_modifier_multiply);
        }

        if (event.phase != TickEvent.Phase.END || player.level().isClientSide()) {
            return;
        }

        AttributeInstance math_real_damage = player.getAttribute(ModAttributes.MATH_REAL_DAMAGE.get());
        if (math_real_damage == null) {
            return;
        }

        UUID playerId = player.getUUID();
        Integer remaining = ACTIVE_BRAIN_SKILL_REMAINING_TICKS.get(playerId);
        int ticks = remaining != null ? remaining : 0;

        double mathDamageBonus =
                geometry_damage != null ? geometry_damage.getValue() : 0.0D;

        if (ticks > 0) {
            AttributeModifier mathRealBoost =
                    new AttributeModifier(
                            MATH_REAL_DAMAGE_UUID,
                            "active_brain_math_real",
                            mathDamageBonus * (construction - 1),
                            AttributeModifier.Operation.ADDITION);
            math_real_damage.removeModifier(MATH_REAL_DAMAGE_UUID);
            math_real_damage.addPermanentModifier(mathRealBoost);
            if (ticks == 1) {
                ACTIVE_BRAIN_SKILL_REMAINING_TICKS.remove(playerId);
            } else {
                ACTIVE_BRAIN_SKILL_REMAINING_TICKS.put(playerId, ticks - 1);
            }
        } else {
            math_real_damage.removeModifier(MATH_REAL_DAMAGE_UUID);
        }


    }

    @SubscribeEvent
    public static void deductionOfDamageEvent(LivingDamageEvent event){
        LivingEntity entity = event.getEntity();
        if(entity instanceof Player player){
            float deduction = (float)player.getAttributeValue(ModAttributes.DEDUCTION_OF_DAMAGE.get());
            event.setAmount(event.getAmount() * (1 - deduction));
        }
    }

    /** 玩家在答题中死亡时强制清理 MathGame 会话，释放被冻结的数学家。 */
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MathGameSessionManager.clearSessionsForPlayer(player);
        }
    }


}

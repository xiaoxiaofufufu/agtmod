package com.example.examplemod.ability;

import com.example.examplemod.event.PlayerSkillEvent;
import com.kurome.ageofmythology.config.AOMUtil;
import com.kurome.ageofmythology.config.ability_config.AOMAbilityConfig;
import com.kurome.ageofmythology.model.Ability;
import com.kurome.ageofmythology.model.MorphData;
import com.mega.uom.common.attribute.ModAttributes;
import com.mega.uom.common.damagesource.ModDamageSources;
import com.mega.uom.common.entity.boss.uom.UomWither;
import com.mega.uom.common.network.PacketHandler;
import com.mega.uom.common.network.s2c.render.FantasyZeroFlashRendererPacket;
import com.mega.uom.common.register.ModMobEffects;
import com.mega.uom.common.spells.fantasy.self.TimeStopSpell;
import com.mega.uom.util.entity.EntityASMUtil;
import com.mega.uom.util.entity.EntityActuallyHurt;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.awt.*;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class UomAbilityConfig {
    public UomAbilityConfig() {

    }
    public static void FantasyZeroFlash(Player caster, Level level, int skillElapsedTime){
        if (skillElapsedTime >= 61) {

            // 计算技能作用范围的 AABB，以施法者玩家为中心
            AABB finalAttackAABB = new AABB(
                    caster.position().x - 128.0, caster.position().y - 128.0, caster.position().z - 128.0,
                    caster.position().x + 128.0, caster.position().y + 128.0, caster.position().z + 128.0
            );

            // 原始 Boss 技能中的时间缩放逻辑，这里直接沿用
            // 假设 1460 和 1400 是技能内部的固定参数，它们与 Boss 原始的 getFinallyDeathTime() 逻辑相关
            // 如果这些数字需要根据玩家技能的总持续时间进行调整，你需要根据你的设计来修改
            float hTime = Mth.clamp((float)(1460 - skillElapsedTime) / 1400.0F, 0.0F, 1.0F);

            float finalScale = hTime > 0.95F ? 1.0F - (hTime - 0.95F) / 0.050000012F : (hTime < 0.03F ? hTime / 0.03F : 1.0F);

            // 获取在范围内（并进一步膨胀）的实体
            List<Entity> inRadius = level.getEntities(caster, finalAttackAABB.inflate(256.0, 256.0, 256.0));

            // 过滤掉超出实际作用半径的实体
            inRadius.removeIf((entityx) -> entityx.distanceTo(caster) > 60 * finalScale * 2.0F);

            Iterator<Entity> entityIterator = inRadius.iterator();

            while(entityIterator.hasNext()) {
                Entity entity = entityIterator.next();

                if (entity.is(caster)) {
                    continue; // 排除施法者自身
                }

                // 玩家特殊处理：排除创造模式或观察者模式的玩家
                if (entity instanceof Player playerTarget) {
                    if (playerTarget.isCreative() || playerTarget.isSpectator()) {
                        continue;
                    }
                }

                // 只处理 LivingEntity (活着的实体)
                if (!(entity instanceof LivingEntity livingEntity)) {
                    continue;
                }

                // 确保目标还活着
                if (livingEntity.getHealth() > 0.0F) {
                    // 施加效果：这里使用 Minecraft 原生的失明效果作为示例
                    // 请替换为你的 ModMobEffects.BAN_HEALING
                    livingEntity.addEffect(new MobEffectInstance((MobEffect) ModMobEffects.BAN_HEALING.get(), 20, 6));

                    float initialHealth = livingEntity.getHealth();
                    // 区分特殊实体：玩家
                    boolean isSpecial = livingEntity instanceof Player; // 原始技能中可能有 UomWither，这里简化

                    // 自定义伤害源：这里使用 Minecraft 原生的魔法伤害作为示例
                    // 请替换为你的 ModDamageSources.causeDeathFeDamage(caster)
                    EntityActuallyHurt actuallyHurt = new EntityActuallyHurt(livingEntity);
                    if (Float.isNaN(livingEntity.getHealth())) {
                        EntityASMUtil.addDelta(livingEntity, Float.NaN);
                    } else {
                        EntityASMUtil.addDelta(livingEntity, -3.0F - livingEntity.getMaxHealth() * 0.002F);
                    }

                    if (livingEntity instanceof Player) {
                        EntityASMUtil.addDelta(livingEntity, -3.0F - livingEntity.getMaxHealth() * 0.002F);
                    }


                    DamageSource source = ModDamageSources.causeDeathFeDamage(caster);

                    for(int i = 0; i < 3; ++i) {
                        float amount = isSpecial ? 0.1F : 4.0F + (float)(Math.random() * 6.0 - 3.0);
                        // 原始技能中的 ModAttributes.dreamShadowResistance(amount, livingEntity)
                        // 如果你没有自定义属性系统，可以直接使用计算出的 amount
                        amount = ModAttributes.dreamShadowResistance(amount, livingEntity);

                        // 使用 LivingEntity 的原生 hurt 方法造成伤害
                        actuallyHurt.actuallyHurt(source, amount, true);
                        livingEntity.hurtTime = 10; // 设置受击动画时间
                    }

                    // 血量阈值伤害：根据目标最大生命值施加额外伤害
                    if (livingEntity.getMaxHealth() > 5000.0F && livingEntity.getMaxHealth() < 1000000.0F && livingEntity.getHealth() - 10.0F > 0.0F) {
                        livingEntity.hurt(source, 39.99F);
                    }

                    if (livingEntity.getMaxHealth() > 1000000.0F && livingEntity.getHealth() - 4936.0F > 0.0F) {
                        livingEntity.hurt(source, 4936.0F);
                    }

                    // 伤害广播：Minecraft 的 hurt 方法通常会自动处理，如果需要额外的广播，可以在这里添加
                     if (initialHealth > livingEntity.getHealth()) {
                         level.broadcastDamageEvent(entity, source);
                     }
                } else if (livingEntity.getHealth() <= 0.0F) {
                    // 如果目标血量已经为0或更低，确保其血量被设置为0
                    EntityASMUtil.setHealthDelta(livingEntity, -livingEntity.getMaxHealth());
                    livingEntity.setHealth(0.0F);
                }
            }
        }

    }


    public static Ability DreamZeroFlash(){
        return new Ability(new MorphData(Component.translatable("agt.skills.dreamzeroflash"),Component.translatable("agt.skills.dreamzeroflash.desc"), ResourceLocation.fromNamespaceAndPath("agtmod","textures/icon/dream.png")),(world, livingEntity, player) -> {
            if (PlayerSkillEvent.getActivePlayerSkill(player.getUUID()) != null) {
                PlayerSkillEvent.deactivateFinalSkill(player);
            } else {
                PlayerSkillEvent.activateFinalSkill(player, 1200);
            }


        });
    }

    public static Ability timeStop(){
        AbstractSpell spell = new TimeStopSpell();
        return new Ability(new MorphData(spell),(level,livingEntity,player) ->{
            spell.onCast(level, AOMUtil.getRealSpellLevel(player),player, CastSource.NONE, AOMAbilityConfig.getMagicData(player));
            AOMAbilityConfig.playSound(player,spell);
        });
    }




}

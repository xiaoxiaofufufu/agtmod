package com.example.agtmod.event.listener;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.damage.MathDamageSources;
import com.example.agtmod.damage.TrueDamageService;
import com.example.agtmod.entity.MathematicianMob;
import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.world.dimension.ModDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 星空平原：主/副手未持有虚数原核的 {@link LivingEntity} 每秒承受最大生命值 50% 的
 * {@link MathDamageSources#MATH_REAL_DAMAGE}（含创造模式，不经原版无敌判定）。
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StarFlatImaginaryCoreDrain {

    private static final int TICKS_PER_SECOND = 20;
    private static final float MAX_HEALTH_FRACTION_PER_SECOND = 0.5F;

    private StarFlatImaginaryCoreDrain() {}

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (!ModDimensions.isStarFlat(entity.level().dimension())) {
            return;
        }
        if(entity instanceof MathematicianMob mathematicianMob && mathematicianMob.getMathematicianTier() == MathematicianTier.PARAGON){
            return;
        }
        if (!entity.isAlive()) {
            return;
        }
        if (entity.tickCount % TICKS_PER_SECOND != 0) {
            return;
        }
        if (holdsImaginaryCore(entity)) {
            return;
        }

        float damage = entity.getMaxHealth() * MAX_HEALTH_FRACTION_PER_SECOND;
        if (damage <= 0.0F) {
            return;
        }
        TrueDamageService.applyDirectTrueDamage(
                entity, damage, MathDamageSources.mathRealDamage(entity.level()));
    }

    private static boolean holdsImaginaryCore(LivingEntity entity) {
        return entity.getMainHandItem().is(AgtModItems.IMAGINARY_CORE.get())
                || entity.getOffhandItem().is(AgtModItems.IMAGINARY_CORE.get());
    }
}

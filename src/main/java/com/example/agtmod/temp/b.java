package com.example.examplemod.temp;

//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.mega.uom.util.entity;

import com.mega.uom.compat.SafeClass;
import com.mega.uom.util.entity.EntityActuallyHurt;
import com.mega.uom.util.itf.LivingEntityEC;
import java.util.HashSet;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;

public class EntityASMUtil {
    /** @deprecated */
    @Deprecated
    public static HashSet<Class<?>> cantUseASMGetHealthAndHasSelfMethodClasses = new HashSet();
    public static String FE_GET_HEALTH = "feGetHealth";
    public static EntityDataAccessor<Float> FE_GET_HEALTH_DATA;

    public EntityASMUtil() {
    }

    public static float getHealthDelta(LivingEntity player) {
        return EntityActuallyHurt.getValue(player, FE_GET_HEALTH_DATA);
    }

    public static float special_getHealthDelta(Object o) {
        if (o instanceof LivingEntity entity) {
            return getHealthDelta(entity);
        } else {
            return 0.0F;
        }
    }

    public static float special_getHealth(float health, Object entity) {
        if (entity instanceof LivingEntity living) {
            if (((LivingEntityEC)living).uom$livingECData().isDead) {
                return 0.0F;
            } else if (living.m_21204_() == null) {
                return health;
            } else {
                float delta = getHealthDelta(living);
                return health != health ? 0.0F : Math.min(health, living.m_21233_() + delta);
            }
        } else {
            return health;
        }
    }

    public static boolean special_isAlive(boolean src, Object entity) {
        if (!(entity instanceof LivingEntity living)) {
            return src;
        } else if (((LivingEntityEC)living).uom$livingECData().isDead) {
            return false;
        } else if (!((double)Math.abs(getHealthDelta(living)) > 1.0E-6)) {
            return src;
        } else {
            return !living.m_213877_() && living.m_21223_() > 0.0F;
        }
    }

    public static boolean special_isDeadOrDying(boolean src, Object entity) {
        if (entity instanceof LivingEntity living) {
            if (((LivingEntityEC)living).uom$livingECData().isDead) {
                return true;
            } else if ((double)Math.abs(getHealthDelta(living)) > 1.0E-6) {
                return living.m_21223_() <= 0.0F;
            } else {
                return src;
            }
        } else {
            return src;
        }
    }

    public static void setHealthDelta(LivingEntity player, float value) {
        if (value <= 0.0F && !player.m_9236_().f_46443_) {
            if (SafeClass.isDummmmmmyLoaded() && player instanceof TargetDummyEntity) {
                TargetDummyEntity targetDummy = (TargetDummyEntity)player;
                if (value < -targetDummy.m_21233_()) {
                    value = -targetDummy.m_21233_();
                    targetDummy.m_21153_(0.0F);
                    targetDummy.m_6667_(targetDummy.m_269291_().m_269264_());
                }
            }

            player.m_20088_().m_135381_(FE_GET_HEALTH_DATA, value);
        }

    }

    public static void addDelta(LivingEntity player, float value) {
        setHealthDelta(player, getHealthDelta(player) + value);
    }
}


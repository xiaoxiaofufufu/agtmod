package com.example.examplemod.temp;

//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.mega.uom.util.entity;

import com.mega.uom.auto.AutoRegisterManager;
import com.mega.uom.auto.BlockAutoRegisterHandler;
import com.mega.uom.common.attribute.ModAttributes;
import com.mega.uom.common.blocks.flower.TwistedFlower1Block;
import com.mega.uom.common.blocks.flower.TwistedFlower2Block;
import com.mega.uom.common.blocks.flower.TwistedFlowerBlock;
import com.mega.uom.common.damagesource.ModDamageSources;
import com.mega.uom.common.entity.boss.uom.UomWither;
import com.mega.uom.compat.SafeClass;
import com.mega.uom.compat.Wrapped;
import com.mega.uom.coremod.FantasyEndingCore;
import com.mega.uom.event.entity.CatchActuallyHurt0Event;
import com.mega.uom.mixin.LivingEntityAccessor;
import com.mega.uom.mixin.SyncEntityDataAccessor;
import com.mega.uom.util.FeMapping;
import com.mega.uom.util.data.LivingEntityExpandedContext;
import com.mega.uom.util.entity.EntityDataInjector;
import com.mega.uom.util.itf.LivingEntityEC;
import com.mega.uom.util.java.ClassHandler;
import com.mega.uom.util.java.InstrumentationHelper;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import org.apache.commons.lang3.ObjectUtils;

public class EntityActuallyHurt {
    public static final Class<?> HEAD = LivingEntity.class;
    public static final HashMap<String, com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType> entityHealthDatas = new HashMap();
    public static final com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType NULL_DATA = new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(-1, false);
    public static final Method getMaxHealth;
    public static Predicate<Field> isHealthField;
    public LivingEntity entity;

    public EntityActuallyHurt(LivingEntity entity) {
        this.entity = entity;
    }

    public static boolean containsIgnoreCase(String str, String searchStr) {
        return str.toUpperCase().contains(searchStr.toUpperCase());
    }

    public static void checkAndSave(LivingEntity living) {
        try {
            checkAndSave0(living);
        } catch (Throwable var2) {
            Throwable e = var2;
            e.printStackTrace();
            e.printStackTrace(FantasyEndingCore.stream);
            System.exit(-1);
        }

    }

    private static void checkAndSave0(LivingEntity living) {
        SynchedEntityData eD = living.m_20088_();
        SyncEntityDataAccessor accessor = (SyncEntityDataAccessor)eD;
        Class<? extends LivingEntity> klass = living.getClass();
        synchronized(entityHealthDatas) {
            if (!entityHealthDatas.containsKey(klass.getName()) && (living instanceof Player || klass.getName().startsWith("net.minecraft."))) {
                entityHealthDatas.put(klass.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(LivingEntity.f_20961_.m_135015_(), true));
            }

            if (!entityHealthDatas.containsKey(klass.getName())) {
                accessor.itemsById().forEach((integer, dataItem) -> {
                    synchronized(living) {
                        List fields;
                        try {
                            fields = ClassHandler.bigFilter_allSuper(living.getClass(), HEAD, isHealthField, false, false);
                        } catch (Throwable var12) {
                            Throwable e = var12;
                            throw new RuntimeException(e);
                        }

                        VarHandle handle = fields.size() > 1 ? ((ClassHandler.FieldVarHandle)fields.get(fields.size() - 1)).varHandle() : (fields.size() == 1 ? ((ClassHandler.FieldVarHandle)fields.get(0)).varHandle() : null);
                        if (handle != null) {
                            EntityDataAccessor<?> data = handle.get();
                            if (getItem((SyncEntityDataAccessor)living.f_19804_, data).m_135403_() instanceof Float) {
                                accessor.itemsById().forEach((index, dataItem0) -> {
                                    if (dataItem0.m_135396_() == data) {
                                        entityHealthDatas.put(klass.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(index, true));
                                    }

                                });
                                return;
                            }

                            if (getItem((SyncEntityDataAccessor)living.f_19804_, data).m_135403_() instanceof Double) {
                                accessor.itemsById().forEach((index, dataItem0) -> {
                                    if (dataItem0.m_135396_() == data) {
                                        entityHealthDatas.put(klass.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(index, false));
                                    }

                                });
                                return;
                            }
                        } else {
                            try {
                                boolean flag1x;
                                if (dataItem.m_135403_() instanceof Float) {
                                    float dataHealth = getValue(living, LivingEntity.f_20961_);
                                    if (Objects.equals(dataHealth, living.m_21223_())) {
                                        float health = dataHealth;
                                        living.f_19804_.m_135381_(LivingEntity.f_20961_, health - 0.1F);
                                        dataHealth = getValue(living, LivingEntity.f_20961_);
                                        if (Objects.equals(dataHealth, living.m_21223_())) {
                                            entityHealthDatas.put(klass.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(LivingEntity.f_20961_.m_135015_(), true));
                                        }
                                    }

                                    if (!entityHealthDatas.containsKey(klass.getName())) {
                                        flag1x = Objects.equals(living.m_21223_(), getItem(accessor, dataItem.m_135396_()).m_135403_());
                                        living.m_21153_(living.m_21223_() + 0.001F);
                                        boolean flag2 = Objects.equals(living.m_21223_(), dataItem.m_135403_());
                                        living.m_21153_(living.m_21223_() - 0.001F);
                                        if (flag1x && flag2) {
                                            entityHealthDatas.put(klass.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(integer, dataItem.m_135403_() instanceof Float));
                                        }
                                    }
                                } else if (dataItem.m_135403_() instanceof Double) {
                                    boolean flag1 = Objects.equals((double)living.m_21223_(), dataItem.m_135403_());
                                    living.m_21153_(living.m_21223_() + 0.001F);
                                    flag1x = Objects.equals((double)living.m_21223_(), dataItem.m_135403_());
                                    living.m_21153_(living.m_21223_() - 0.001F);
                                    if (flag1 && flag1x) {
                                        entityHealthDatas.put(klass.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(integer, dataItem.m_135403_() instanceof Float));
                                    }
                                }
                            } catch (Throwable var13) {
                                if (!entityHealthDatas.containsKey(klass.getName())) {
                                    entityHealthDatas.put(klass.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(LivingEntity.f_20961_.m_135015_(), true));
                                    return;
                                }
                            }
                        }
                    }

                    if (!entityHealthDatas.containsKey(klass.getName())) {
                        accessor.itemsById().forEach((index, dataItem0) -> {
                            if (dataItem0.m_135396_() == LivingEntity.f_20961_) {
                                entityHealthDatas.put(klass.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(index, true));
                            }

                        });
                    }

                });
            }

        }
    }

    private static void checkAndSave0_class(Class<? extends LivingEntity> clazz) throws Throwable {
        if (!entityHealthDatas.containsKey(clazz.getName()) && (clazz.isAssignableFrom(Player.class) || clazz.getName().startsWith("net.minecraft."))) {
            entityHealthDatas.put(clazz.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(LivingEntity.f_20961_.m_135015_(), true));
        }

        if (!entityHealthDatas.containsKey(clazz.getName())) {
            List fields;
            try {
                fields = ClassHandler.bigFilter_allSuper(clazz, HEAD, isHealthField, false, false);
            } catch (Throwable var5) {
                Throwable e = var5;
                throw new RuntimeException(e);
            }

            VarHandle handle = fields.size() > 1 ? ((ClassHandler.FieldVarHandle)fields.get(fields.size() - 1)).varHandle() : (fields.size() == 1 ? ((ClassHandler.FieldVarHandle)fields.get(0)).varHandle() : null);
            if (handle != null) {
                EntityDataAccessor<?> data = handle.get();
                boolean typeFloat = ClassHandler.getActuallyType(data.getClass()).isAssignableFrom(Float.class);
                entityHealthDatas.put(clazz.getName(), new com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType(data.m_135015_(), typeFloat));
            }
        }

    }

    public static Float getValue(LivingEntity living, EntityDataAccessor<Float> data) {
        return (Float)getItem((SyncEntityDataAccessor)living.f_19804_, data).m_135403_();
    }

    public static <T> SynchedEntityData.DataItem<T> getItem(SyncEntityDataAccessor eD, EntityDataAccessor<T> p_135380_) {
        eD.lock().readLock().lock();

        SynchedEntityData.DataItem dataitem;
        try {
            dataitem = (SynchedEntityData.DataItem)eD.itemsById().get(p_135380_.m_135015_());
        } catch (Throwable var9) {
            Throwable throwable = var9;
            CrashReport crashreport = CrashReport.m_127521_(throwable, "Getting synched entity data");
            CrashReportCategory crashreportcategory = crashreport.m_127514_("Synched entity data");
            crashreportcategory.m_128159_("Data ID", p_135380_);
            throw new ReportedException(crashreport);
        } finally {
            eD.lock().readLock().unlock();
        }

        return dataitem;
    }

    public static <T> void set(SyncEntityDataAccessor eD, EntityDataAccessor<T> p_276368_, T p_276363_) {
        SynchedEntityData.DataItem<T> dataitem = getItem(eD, p_276368_);
        if (ObjectUtils.notEqual(p_276363_, dataitem.m_135403_())) {
            setDataItemValue(dataitem, p_276363_);
            eD.caller().m_7350_(p_276368_);
            dataitem.m_135401_(true);
            eD.setIsDirty(true);
        }

    }

    public static void catchSetTrueHealth(LivingEntity living, float value) {
        checkAndSave(living);
        com.mega.uom.util.entity.EntityActuallyHurt.IndexAndType indexAndType = LivingEntityExpandedContext.getIndexAndType(living);
        SynchedEntityData eD = living.m_20088_();
        SyncEntityDataAccessor accessor = (SyncEntityDataAccessor)eD;
        if (indexAndType != null) {
            if (indexAndType.isFloat()) {
                set(accessor, ((SynchedEntityData.DataItem)accessor.itemsById().get(indexAndType.index())).m_135396_(), value);
            } else {
                set(accessor, ((SynchedEntityData.DataItem)accessor.itemsById().get(indexAndType.index())).m_135396_(), (double)value);
            }
        }

    }

    private static void dropAllDeathLoot(LivingEntity entity, DamageSource source) {
        entity.m_6668_(source);
    }

    private static void createWitherRose(LivingEntity entity, LivingEntity living) {
        if (living instanceof UomWither) {
            if (!entity.m_9236_().f_46443_) {
                boolean flag = false;
                if (ForgeEventFactory.getMobGriefingEvent(entity.m_9236_(), living)) {
                    BlockPos blockpos = entity.m_20183_();
                    BlockAutoRegisterHandler barh = AutoRegisterManager.INSTANCE().block;
                    BlockState blockstate = barh.get(TwistedFlowerBlock.class).m_49966_();
                    int i = entity.f_19796_.m_216339_(1, 4);
                    if (i == 2) {
                        blockstate = barh.get(TwistedFlower1Block.class).m_49966_();
                    }

                    if (i == 3) {
                        blockstate = barh.get(TwistedFlower2Block.class).m_49966_();
                    }

                    if (entity.m_9236_().m_46859_(blockpos) && blockstate.m_60710_(entity.m_9236_(), blockpos)) {
                        entity.m_9236_().m_7731_(blockpos, blockstate, 3);
                        flag = true;
                    }
                }

                if (!flag) {
                    ItemEntity itementity = new ItemEntity(entity.m_9236_(), entity.m_20185_(), entity.m_20186_(), entity.m_20189_(), new ItemStack(Items.f_41951_));
                    entity.m_9236_().m_7967_(itementity);
                }
            }
        } else {
            entity.m_21268_(living);
        }

    }

    private static float getSoundVolume(LivingEntity living) {
        return living.m_6121_();
    }

    private static boolean checkTotemDeathProtection(LivingEntity living, DamageSource source) {
        return living.m_21262_(source);
    }

    private static SoundEvent getDeathSound(LivingEntity living) {
        return living.m_5592_();
    }

    private static void playHurtSound(LivingEntity living, DamageSource source) {
        living.m_6677_(source);
    }

    private static void markHurt(Entity entity) {
        try {
            InstrumentationHelper.IMPL_LOOKUP().findVirtual(Entity.class, FeMapping.Entity$METHOD$markHurt.get(), MethodType.methodType(Void.TYPE)).bindTo(entity).invoke();
        } catch (Throwable var2) {
            Throwable e = var2;
            throw new RuntimeException(e);
        }
    }

    private static void hurtHelmet(LivingEntity entity, DamageSource source, float amount) {
        entity.m_142642_(source, amount);
    }

    public static <T> void setDataItemValue(SynchedEntityData.DataItem<T> dataItem, T value) {
        try {
            VarHandle varHandle = InstrumentationHelper.IMPL_LOOKUP().findVarHandle(SynchedEntityData.DataItem.class, FeMapping.SynchedEntityData$DataItem$FIELD$value.get(), Object.class);
            varHandle.set(dataItem, value);
        } catch (Throwable var3) {
            Throwable e = var3;
            throw new RuntimeException(e);
        }
    }

    public static boolean hasVanillaGetHealth(Method[] methods) {
        return Arrays.stream(methods).anyMatch((method) -> {
            return !Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 0 && method.getName().equals(FeMapping.LivingEntity$METHOD$getHealth.get());
        });
    }

    public static List<Method> hasSelfGetMaxHealth(Method[] methods) {
        return Arrays.stream(methods).filter((method) -> {
            return !Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 0 && method.getReturnType().isAssignableFrom(Float.TYPE) && containsIgnoreCase(method.getName(), "HEALTH") && containsIgnoreCase(method.getName(), "GET") && containsIgnoreCase(method.getName(), "MAX");
        }).toList();
    }

    public static List<Method> hasSelfGetHealth(Method[] methods) {
        return Arrays.stream(methods).filter((method) -> {
            return !Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 0 && method.getReturnType().isAssignableFrom(Float.TYPE) && containsIgnoreCase(method.getName(), "HEALTH") && containsIgnoreCase(method.getName(), "GET") && !containsIgnoreCase(method.getName(), "MAX");
        }).toList();
    }

    public static boolean died(LivingEntity living) {
        return living.f_19841_.contains("deAddedKillsCount");
    }

    public void actuallyHurt(DamageSource source, float amount) {
        this.actuallyHurt(source, amount, false);
    }

    public void actuallyHurt(DamageSource source, float amount, boolean special) {
        try {
            if (this.entity.m_9236_().f_46443_) {
                return;
            }

            if (this.entity.m_21224_() && !EntityDataInjector.getAllowHurtMethod(this.entity)) {
                return;
            }

            CatchActuallyHurt0Event.PrePre event = new CatchActuallyHurt0Event.PrePre(this.entity, source, amount);
            amount = event.getAmount();
            if (MinecraftForge.EVENT_BUS.post(event)) {
                return;
            }

            if (this.entity.m_5803_() && !this.entity.m_9236_().f_46443_) {
                this.entity.m_5796_();
            }

            this.entity.f_20891_ = 0;
            float f = amount;
            boolean flag = false;
            if (amount > 0.0F && this.entity.m_21275_(source)) {
                ShieldBlockEvent ev = ForgeHooks.onShieldBlock(this.entity, source, amount);
                if (!ev.isCanceled() && ev.shieldTakesDamage()) {
                    this.entity.m_7909_(amount);
                }
            }

            if (source.m_269533_(DamageTypeTags.f_268419_) && this.entity.m_6095_().m_204039_(EntityTypeTags.f_144295_)) {
                amount *= 5.0F;
            }

            this.entity.f_267362_.m_267771_(1.5F);
            this.entity.f_20898_ = amount;
            this.entity.f_19802_ = 20;
            LivingEntityExpandedContext entityEC = ((LivingEntityEC)this.entity).uom$livingECData();
            if (entityEC.invulnerableTime > 10) {
                float lastFeHurt = entityEC.lastFEHurt;
                if (amount < lastFeHurt) {
                    return;
                }

                this.actuallyHurt0(source, amount - lastFeHurt, special);
            } else {
                entityEC.lastFEHurt = amount;
                this.actuallyHurt0(source, amount, special);
            }

            this.entity.f_20916_ = this.entity.f_20917_;
            if (source.m_269533_(DamageTypeTags.f_268627_) && !this.entity.m_6844_(EquipmentSlot.HEAD).m_41619_()) {
                this.entity.m_142642_(source, amount);
                amount *= 0.75F;
            }

            Entity entity1 = source.m_7639_();
            if (entity1 != null) {
                if (entity1 instanceof LivingEntity) {
                    LivingEntity livingentity1 = (LivingEntity)entity1;
                    if (!source.m_269533_(DamageTypeTags.f_268718_)) {
                        this.entity.m_6703_(livingentity1);
                    }
                }

                if (entity1 instanceof Player) {
                    Player player1 = (Player)entity1;
                    this.entity.f_20889_ = 100;
                    this.entity.f_20888_ = player1;
                } else if (entity1 instanceof TamableAnimal) {
                    TamableAnimal tamableEntity = (TamableAnimal)entity1;
                    if (tamableEntity.m_21824_()) {
                        this.entity.f_20889_ = 100;
                        LivingEntity livingentity2 = tamableEntity.m_269323_();
                        if (livingentity2 instanceof Player) {
                            Player player = (Player)livingentity2;
                            this.entity.f_20888_ = player;
                        } else {
                            this.entity.f_20888_ = null;
                        }
                    }
                }
            }

            if (!source.m_269533_(DamageTypeTags.f_268467_)) {
                markHurt(this.entity);
            }

            if (entity1 != null && !source.m_269533_(DamageTypeTags.f_268415_)) {
                double d0 = entity1.m_20185_() - this.entity.m_20185_();

                double d1;
                for(d1 = entity1.m_20189_() - this.entity.m_20189_(); d0 * d0 + d1 * d1 < 1.0E-4; d1 = (Math.random() - Math.random()) * 0.01) {
                    d0 = (Math.random() - Math.random()) * 0.01;
                }

                this.entity.m_147240_(0.4000000059604645, d0, d1);
                if (!flag) {
                    this.entity.m_269405_(d0, d1);
                }
            }

            this.entity.m_9236_().m_269196_(this.entity, source);
            if (this.entity.m_21224_()) {
                if (!checkTotemDeathProtection(this.entity, source)) {
                    SoundEvent soundevent = getDeathSound(this.entity);
                    if (soundevent != null && special) {
                        this.entity.m_5496_(soundevent, getSoundVolume(this.entity), this.entity.m_6100_());
                    }

                    this.die(this.entity, source);
                }
            } else if (special) {
                playHurtSound(this.entity, source);
            }

            this.entity.f_20958_ = source;
            this.entity.f_20930_ = this.entity.m_9236_().m_46467_();
            if (this.entity instanceof ServerPlayer) {
                CriteriaTriggers.f_10574_.m_35174_((ServerPlayer)this.entity, source, f, amount, flag);
            }

            if (entity1 instanceof ServerPlayer) {
                CriteriaTriggers.f_10573_.m_60112_((ServerPlayer)entity1, this.entity, source, f, amount, flag);
            }
        } catch (Throwable var13) {
            Throwable throwable = var13;
            throwable.printStackTrace();
        }

    }

    public void die(LivingEntity livingEntity, DamageSource p_21014_) {
        if (!livingEntity.f_19853_.f_46443_) {
            try {
                livingEntity.m_6667_(p_21014_);
            } catch (ClassCastException var8) {
                ClassCastException exception = var8;
                exception.printStackTrace();
            }

            LivingEntityAccessor accessor = (LivingEntityAccessor)livingEntity;
            if (!livingEntity.m_213877_() && !accessor.dead()) {
                Entity entity = p_21014_.m_7639_();
                LivingEntity livingentity = livingEntity.m_21232_();
                if (accessor.deathScore() >= 0 && livingentity != null) {
                    livingentity.m_5993_(livingEntity, accessor.deathScore(), p_21014_);
                }

                if (livingEntity.m_5803_()) {
                    livingEntity.m_5796_();
                }

                accessor.setDead(true);
                livingEntity.m_21231_().m_19296_();
                Level level = livingEntity.m_9236_();
                if (level instanceof ServerLevel) {
                    ServerLevel serverlevel = (ServerLevel)level;
                    if (entity == null || entity.m_214076_(serverlevel, livingEntity)) {
                        livingEntity.m_146850_(GameEvent.f_223707_);
                        dropAllDeathLoot(livingEntity, p_21014_);
                        createWitherRose(livingEntity, livingentity);
                    }

                    livingEntity.m_9236_().m_7605_(livingEntity, (byte)3);
                }

                livingEntity.m_20124_(Pose.DYING);
                if (livingEntity.m_21223_() > 0.0F) {
                    catchSetTrueHealth(livingEntity, 0.0F);
                }
            }

        }
    }

    public void actuallyHurt0(DamageSource source, float amount, boolean special) {
        if (!(amount <= 0.0F)) {
            CatchActuallyHurt0Event.Pre event = new CatchActuallyHurt0Event.Pre(this.entity, source, amount);
            amount = event.getAmount();
            if (!MinecraftForge.EVENT_BUS.post(event)) {
                if (!special && source.m_276093_(ModDamageSources.FE_SOURCE)) {
                    amount = (float)((double)amount * (2.0 - this.entity.m_21133_(ModAttributes.getFeDamageResistance())));
                }

                this.entity.m_21231_().m_289194_(source, amount);
                if (amount == Float.POSITIVE_INFINITY) {
                    this.entity.m_21153_(Float.NEGATIVE_INFINITY);
                    if (special) {
                        catchSetTrueHealth(this.entity, Float.NEGATIVE_INFINITY);
                    }
                } else {
                    this.entity.m_21153_(Math.min(this.entity.m_21223_() - amount, this.entity.m_21233_()));
                    if (special) {
                        catchSetTrueHealth(this.entity, Math.min(this.entity.m_21223_() - amount, this.entity.m_21233_()));
                    }
                }

                this.entity.m_146850_(GameEvent.f_223706_);
                if (!this.entity.m_21224_()) {
                    this.entity.f_20919_ = 0;
                }

            }
        }
    }

    public void playDeathSound() {
        SoundEvent soundEvent = getDeathSound(this.entity);
        if (soundEvent != null) {
            this.entity.m_5496_(soundEvent, getSoundVolume(this.entity), this.entity.m_6100_());
        }

    }

    public static boolean isApostleSecondPhase(Entity entity) {
        return !SafeClass.isGoetyLoaded() ? false : Wrapped.isApostleSecondPhase(entity);
    }

    public static boolean isSecondPhaseApostleOrNot(Entity entity) {
        return !SafeClass.isGoetyLoaded() ? false : Wrapped.isSecondPhaseApostleOrNot(entity);
    }

    public static boolean isApollyon(Entity entity) {
        return !SafeClass.isGoetyRevLoaded() ? false : Wrapped.isApollyon(entity);
    }

    public static boolean isApollyonSecondPhase(Entity entity) {
        return !isApollyon(entity) ? false : Wrapped.isApollyonSecondPhase(entity);
    }

    static {
        try {
            getMaxHealth = LivingEntity.class.getDeclaredMethod(FeMapping.LivingEntity$METHOD$getMaxHealth.get());
        } catch (NoSuchMethodException var1) {
            NoSuchMethodException e = var1;
            throw new RuntimeException(e);
        }

        isHealthField = (field) -> {
            String name = field.getName().toUpperCase().replace("_", "");
            return name.contains("HEALTH") && !name.contains("MAXHEALTH") && field.getType().isAssignableFrom(EntityDataAccessor.class) && Modifier.isStatic(field.getModifiers());
        };
    }

    public static record IndexAndType(int index, boolean isFloat) {
        public IndexAndType(int index, boolean isFloat) {
            this.index = index;
            this.isFloat = isFloat;
        }

        public int index() {
            return this.index;
        }

        public boolean isFloat() {
            return this.isFloat;
        }
    }
}

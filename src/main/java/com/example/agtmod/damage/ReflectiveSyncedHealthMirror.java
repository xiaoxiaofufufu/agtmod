package com.example.agtmod.damage;

import com.example.agtmod.mixin.LivingEntityAccessor;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * 扫描 {@link EntityDataAccessor} 静态字段后，经反射取 {@link SynchedEntityData.DataItem} 并直接写入数值，
 * 再触发与原版 {@link SynchedEntityData#set} 等价的脏标记与实体回调（尽量不走可被模组拦截的公开 set）。
 *
 * <p>候选字段：① 名称含 HEALTH 且不含 MAXHEALTH；② 序列化为 FLOAT 或 DOUBLE；③ 当前实体上该槽 {@link DataItem} 存的是
 * {@link Float} 或 {@link Double}。</p>
 */
//灵感来源于梦幻终焉
public final class ReflectiveSyncedHealthMirror {

    private static final ConcurrentHashMap<String, List<EntityDataAccessor<?>>> CACHE = new ConcurrentHashMap<>();

    private ReflectiveSyncedHealthMirror() {}

    /** 1.20.1 未必存在 DOUBLE 常量，启动时反射缓存。 */
    @Nullable
    private static final EntityDataSerializer<?> SERIALIZER_DOUBLE = resolveDoubleSerializer();

    private static SynchedDataReflection SYNC;

    private static SynchedDataReflection sync() {
        SynchedDataReflection s = SYNC;
        if (s != null) {
            return s;
        }
        synchronized (ReflectiveSyncedHealthMirror.class) {
            if (SYNC == null) {
                SYNC = SynchedDataReflection.tryCreate();
            }
            return SYNC;
        }
    }

    @Nullable
    private static EntityDataSerializer<?> resolveDoubleSerializer() {
        for (Field f : EntityDataSerializers.class.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            if (!EntityDataSerializer.class.isAssignableFrom(f.getType())) {
                continue;
            }
            String n = f.getName().toUpperCase(Locale.ROOT);
            if (!n.contains("DOUBLE")) {
                continue;
            }
            try {
                f.setAccessible(true);
                Object v = f.get(null);
                if (v instanceof EntityDataSerializer<?> ser) {
                    return ser;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }

    private static boolean isHealthName(Field field) {
        String name = field.getName().toUpperCase(Locale.ROOT).replace("_", "");
        return name.contains("HEALTH") && !name.contains("MAXHEALTH");
    }

    private static boolean isMaxHealthName(Field field) {
        String name = field.getName().toUpperCase(Locale.ROOT).replace("_", "");
        return name.contains("MAXHEALTH");
    }

    private static boolean isFloatOrDoubleSerializer(EntityDataAccessor<?> accessor) {
        EntityDataSerializer<?> ser = accessor.getSerializer();
        if (ser == EntityDataSerializers.FLOAT) {
            return true;
        }
        return SERIALIZER_DOUBLE != null && ser == SERIALIZER_DOUBLE;
    }

    private static boolean isStaticEntityDataAccessor(String fieldName, Field field) {
        return Modifier.isStatic(field.getModifiers())
                && EntityDataAccessor.class.isAssignableFrom(field.getType());
    }

    private static boolean shouldIncludeCandidate(
            Field field, EntityDataAccessor<?> accessor, LivingEntity entity, SynchedDataReflection refl) {
        if (isMaxHealthName(field)) {
            return false;
        }
        if (isHealthName(field)) {
            return true;
        }
        if (isFloatOrDoubleSerializer(accessor)) {
            return true;
        }
        Object cur = refl.readDataItemValue(entity.getEntityData(), accessor);
        return cur instanceof Float || cur instanceof Double;
    }

    /**
     * 子类优先遍历；同一 id 只保留一次。
     */
    private static List<EntityDataAccessor<?>> discoverMirroredAccessors(
            Class<? extends LivingEntity> klass, LivingEntity entity) {
        SynchedDataReflection refl = sync();
        if (!refl.isUsable()) {
            return List.of();
        }
        ArrayList<EntityDataAccessor<?>> ordered = new ArrayList<>();
        HashSet<Integer> seenIds = new HashSet<>();
        for (Class<?> c = klass;
                c != null && LivingEntity.class.isAssignableFrom(c);
                c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!isStaticEntityDataAccessor(f.getName(), f)) {
                    continue;
                }
                try {
                    f.setAccessible(true);
                    Object v = f.get(null);
                    if (!(v instanceof EntityDataAccessor<?> accessor)) {
                        continue;
                    }
                    if (!shouldIncludeCandidate(f, accessor, entity, refl)) {
                        continue;
                    }
                    int id = accessor.getId();
                    if (seenIds.add(id)) {
                        ordered.add(accessor);
                    }
                } catch (ReflectiveOperationException ignored) {
                }
            }
        }
        return List.copyOf(ordered);
    }

    static List<EntityDataAccessor<?>> resolveMirroredAccessors(Class<? extends LivingEntity> klass, LivingEntity entity) {
        return CACHE.computeIfAbsent(klass.getName(), k -> discoverMirroredAccessors(klass, entity));
    }

    /**
     * 将权威血量写入除原版 DATA_HEALTH / 本 mod 数学池以外的、扫描到的同步槽。
     */
    public static void applyMirrors(
            LivingEntity entity,
            float clampedHealth,
            EntityDataAccessor<Float> vanillaHealthKey,
            @Nullable EntityDataAccessor<Float> mathRealHealthKey) {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(vanillaHealthKey, "vanillaHealthKey");

        Class<? extends LivingEntity> klass = entity.getClass();
        if (klass.getName().startsWith("net.minecraft.") || Player.class.isAssignableFrom(klass)) {
            return;
        }

        SynchedDataReflection refl = sync();
        if (!refl.isUsable()) {
            fallbackSet(entity, resolveMirroredAccessors(klass, entity), clampedHealth, vanillaHealthKey, mathRealHealthKey);
            return;
        }

        int vanillaId = vanillaHealthKey.getId();
        int mathId = mathRealHealthKey != null ? mathRealHealthKey.getId() : Integer.MIN_VALUE;

        for (EntityDataAccessor<?> accessor : resolveMirroredAccessors(klass, entity)) {
            int id = accessor.getId();
            if (id == vanillaId || id == mathId) {
                continue;
            }
            refl.writeMirrorValue(entity, accessor, clampedHealth);
        }
    }

    /** 反射不可用时退回公开 API（可能更易被其它模组看见）。 */
    @SuppressWarnings("unchecked")
    private static void fallbackSet(
            LivingEntity entity,
            List<EntityDataAccessor<?>> accessors,
            float clamped,
            EntityDataAccessor<Float> vanillaKey,
            @Nullable EntityDataAccessor<Float> mathKey) {
        int vanillaId = vanillaKey.getId();
        int mathId = mathKey != null ? mathKey.getId() : Integer.MIN_VALUE;
        for (EntityDataAccessor<?> accessor : accessors) {
            int id = accessor.getId();
            if (id == vanillaId || id == mathId) {
                continue;
            }
            try {
                if (accessor.getSerializer() == EntityDataSerializers.FLOAT) {
                    entity.getEntityData().set((EntityDataAccessor<Float>) accessor, clamped);
                } else if (SERIALIZER_DOUBLE != null && accessor.getSerializer() == SERIALIZER_DOUBLE) {
                    entity.getEntityData().set((EntityDataAccessor<Double>) accessor, (double) clamped);
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    public static void applyMirrorsForInit(LivingEntity entity, float clampedHealth) {
        EntityDataAccessor<Float> vanilla = ((LivingEntityAccessor) entity).getHealthKey();
        applyMirrors(entity, clampedHealth, vanilla, TrueHealthManager.MATH_REAL_HEALTH_DATA);
    }

    /**
     * 反射 {@link SynchedEntityData} / {@code DataItem} / {@link Entity} 同步回调（名称按运行时解析，兼容映射）。
     */
    private static final class SynchedDataReflection {
        @Nullable
        private final MethodHandle getItemHandle;
        @Nullable
        private final Method dataItemGetValue;
        @Nullable
        private final Method dataItemSetValue;
        @Nullable
        private final Method dataItemSetDirty;
        @Nullable
        private final Method entityOnSyncedDataUpdated;
        @Nullable
        private final Field synchedIsDirtyField;

        private SynchedDataReflection(
                MethodHandle getItemHandle,
                Method dataItemGetValue,
                Method dataItemSetValue,
                Method dataItemSetDirty,
                Method entityOnSyncedDataUpdated,
                Field synchedIsDirtyField) {
            this.getItemHandle = getItemHandle;
            this.dataItemGetValue = dataItemGetValue;
            this.dataItemSetValue = dataItemSetValue;
            this.dataItemSetDirty = dataItemSetDirty;
            this.entityOnSyncedDataUpdated = entityOnSyncedDataUpdated;
            this.synchedIsDirtyField = synchedIsDirtyField;
        }

        static SynchedDataReflection tryCreate() {
            Method getItem = findGetItemMethod();
            Class<?> dataItemClass = getItem != null ? getItem.getReturnType() : null;
            Method getVal = dataItemClass != null ? findDataItemGetter(dataItemClass) : null;
            Method setVal = dataItemClass != null ? findDataItemSetter(dataItemClass) : null;
            Method setDirty = dataItemClass != null ? findBooleanSetter(dataItemClass, "setDirty", "m_135401_") : null;
            Method entityCb = findEntitySyncedCallback();
            Field isDirtyField = findSynchedBooleanField(SynchedEntityData.class, "isDirty", "f_135047_");

            MethodHandle getItemHandle = null;
            if (getItem != null) {
                try {
                    MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(SynchedEntityData.class, MethodHandles.lookup());
                    getItem.setAccessible(true);
                    getItemHandle = lookup.unreflect(getItem);
                } catch (IllegalAccessException e) {
                    try {
                        getItem.setAccessible(true);
                        getItemHandle = MethodHandles.lookup().unreflect(getItem);
                    } catch (IllegalAccessException ignored) {
                    }
                }
            }

            return new SynchedDataReflection(
                    getItemHandle, getVal, setVal, setDirty, entityCb, isDirtyField);
        }

        private static Method findGetItemMethod() {
            for (Method m : SynchedEntityData.class.getDeclaredMethods()) {
                if (m.getParameterCount() != 1) {
                    continue;
                }
                if (m.getParameterTypes()[0] != EntityDataAccessor.class) {
                    continue;
                }
                if (!m.getReturnType().getSimpleName().equals("DataItem")) {
                    continue;
                }
                m.setAccessible(true);
                return m;
            }
            return null;
        }

        private static Method findDataItemGetter(Class<?> clazz) {
            for (String name : new String[] {"getValue", "m_135403_"}) {
                try {
                    Method m = clazz.getDeclaredMethod(name);
                    m.setAccessible(true);
                    if (m.getParameterCount() == 0 && m.getReturnType() != void.class) {
                        return m;
                    }
                } catch (NoSuchMethodException ignored) {
                }
            }
            return null;
        }

        private static Method findDataItemSetter(Class<?> clazz) {
            for (String name : new String[] {"setValue", "m_135398_"}) {
                for (Class<?> p : new Class<?>[] {Object.class, float.class, Float.class, double.class, Double.class}) {
                    try {
                        Method m = clazz.getDeclaredMethod(name, p);
                        m.setAccessible(true);
                        return m;
                    } catch (NoSuchMethodException ignored) {
                    }
                }
            }
            for (Method m : clazz.getDeclaredMethods()) {
                if (m.getParameterCount() != 1) {
                    continue;
                }
                if ("setValue".equals(m.getName()) || m.getName().startsWith("m_135398")) {
                    m.setAccessible(true);
                    return m;
                }
            }
            return null;
        }

        private static Method findBooleanSetter(Class<?> clazz, String... preferredNames) {
            for (String name : preferredNames) {
                try {
                    Method m = clazz.getDeclaredMethod(name, boolean.class);
                    m.setAccessible(true);
                    return m;
                } catch (NoSuchMethodException ignored) {
                }
            }
            for (Method m : clazz.getDeclaredMethods()) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == boolean.class) {
                    String n = m.getName();
                    if (n.contains("Dirty") || n.equals("setDirty") || n.startsWith("m_135401")) {
                        m.setAccessible(true);
                        return m;
                    }
                }
            }
            return null;
        }

        private static Method findEntitySyncedCallback() {
            String[] preferred = {"onSyncedDataUpdated", "m_7350_"};
            for (String name : preferred) {
                try {
                    Method m = Entity.class.getDeclaredMethod(name, EntityDataAccessor.class);
                    m.setAccessible(true);
                    return m;
                } catch (NoSuchMethodException ignored) {
                }
            }
            for (Method m : Entity.class.getDeclaredMethods()) {
                if (m.getParameterCount() != 1 || m.getParameterTypes()[0] != EntityDataAccessor.class) {
                    continue;
                }
                if (m.getReturnType() != void.class) {
                    continue;
                }
                String n = m.getName().toLowerCase(Locale.ROOT);
                if (n.contains("sync") && n.contains("data")) {
                    m.setAccessible(true);
                    return m;
                }
            }
            return null;
        }

        @Nullable
        private static Field findSynchedBooleanField(Class<?> clazz, String... preferredNames) {
            for (String name : preferredNames) {
                try {
                    Field f = clazz.getDeclaredField(name);
                    if (f.getType() == boolean.class) {
                        f.setAccessible(true);
                        return f;
                    }
                } catch (NoSuchFieldException ignored) {
                }
            }
            for (Field f : clazz.getDeclaredFields()) {
                if (f.getType() != boolean.class || Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                String n = f.getName().toLowerCase(Locale.ROOT);
                if (n.contains("dirty")) {
                    f.setAccessible(true);
                    return f;
                }
            }
            return null;
        }

        boolean isUsable() {
            return getItemHandle != null
                    && dataItemGetValue != null
                    && dataItemSetValue != null
                    && dataItemSetDirty != null;
        }

        @Nullable
        Object readDataItemValue(SynchedEntityData sed, EntityDataAccessor<?> accessor) {
            if (!isUsable()) {
                return null;
            }
            try {
                Object item = getItemHandle.invoke(sed, accessor);
                if (item == null) {
                    return null;
                }
                return dataItemGetValue.invoke(item);
            } catch (Throwable ignored) {
                return null;
            }
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        void writeMirrorValue(LivingEntity entity, EntityDataAccessor<?> accessor, float clamped) {
            if (!isUsable()) {
                return;
            }
            SynchedEntityData sed = entity.getEntityData();
            try {
                Object item = getItemHandle.invoke(sed, accessor);
                if (item == null) {
                    return;
                }
                Object cur = dataItemGetValue.invoke(item);
                Object next = coerceNext(clamped, cur, accessor);
                if (Objects.equals(cur, next)) {
                    return;
                }
                dataItemSetValue.invoke(item, next);
                dataItemSetDirty.invoke(item, true);
                if (entityOnSyncedDataUpdated != null) {
                    entityOnSyncedDataUpdated.invoke(entity, accessor);
                }
                if (synchedIsDirtyField != null) {
                    synchedIsDirtyField.setBoolean(sed, true);
                }
            } catch (Throwable t1) {
                try {
                    if (accessor.getSerializer() == EntityDataSerializers.FLOAT) {
                        sed.set((EntityDataAccessor<Float>) accessor, clamped);
                    } else if (SERIALIZER_DOUBLE != null && accessor.getSerializer() == SERIALIZER_DOUBLE) {
                        sed.set((EntityDataAccessor<Double>) accessor, (double) clamped);
                    }
                } catch (RuntimeException ignored) {
                }
            }
        }

        private static Object coerceNext(float clamped, @Nullable Object current, EntityDataAccessor<?> accessor) {
            if (current instanceof Double) {
                return (double) clamped;
            }
            if (current instanceof Float) {
                return clamped;
            }
            if (SERIALIZER_DOUBLE != null && accessor.getSerializer() == SERIALIZER_DOUBLE) {
                return (double) clamped;
            }
            if (accessor.getSerializer() == EntityDataSerializers.FLOAT) {
                return clamped;
            }
            if (current != null) {
                if (current instanceof Number) {
                    return current instanceof Double ? (double) clamped : clamped;
                }
            }
            return clamped;
        }
    }
}

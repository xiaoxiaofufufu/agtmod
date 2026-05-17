package com.example.agtmod.event.listener;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.entity.MathematicianMob;
import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.entity.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 每个原版村庄结构实例（一次 {@link StructureStart}）至多判定一次：50% 在附近额外生成一名 0 级数学家，村民全部保留。
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MathematicianVillageSpawn {

    private static final TagKey<Structure> VANILLA_VILLAGES = TagKey.create(
            Registries.STRUCTURE,
            ResourceLocation.withDefaultNamespace("village"));

    /** 已做过「是否生成数学家」判定的村庄结构（维度 + 结构实例 id） */
    private static final Set<StructureRollKey> STRUCTURES_ALREADY_ROLLED = ConcurrentHashMap.newKeySet();

    private MathematicianVillageSpawn() {}

    /** 用结构包围盒坐标标识一次村庄生成实例（同维度下唯一）。 */
    private record StructureRollKey(
            ResourceLocation dimension,
            int minX, int minY, int minZ,
            int maxX, int maxY, int maxZ) {

        static StructureRollKey of(ServerLevel level, BoundingBox box) {
            return new StructureRollKey(
                    level.dimension().location(),
                    box.minX(), box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ());
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        STRUCTURES_ALREADY_ROLLED.clear();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof Villager villager)) {
            return;
        }
        if (villager.getSpawnType() != MobSpawnType.STRUCTURE) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        StructureStart structureStart =
                level.structureManager().getStructureWithPieceAt(villager.blockPosition(), VANILLA_VILLAGES);
        if (!structureStart.isValid()) {
            return;
        }

        StructureRollKey key = StructureRollKey.of(level, structureStart.getBoundingBox());
        if (!STRUCTURES_ALREADY_ROLLED.add(key)) {
            return;
        }
        if (!level.getRandom().nextBoolean()) {
            return;
        }

        MathematicianMob mob = ModEntities.MATHEMATICIAN.get().create(level);
        if (mob == null) {
            return;
        }
        double offsetX = (level.getRandom().nextDouble() - 0.5) * 1.2;
        double offsetZ = (level.getRandom().nextDouble() - 0.5) * 1.2;
        mob.moveTo(villager.getX() + offsetX, villager.getY(), villager.getZ() + offsetZ, villager.getYRot(), 0.0F);
        mob.setMathematicianTier(MathematicianTier.HOBBYIST);
        mob.finalizeSpawn(
                level,
                level.getCurrentDifficultyAt(mob.blockPosition()),
                MobSpawnType.STRUCTURE,
                null,
                null);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }
}

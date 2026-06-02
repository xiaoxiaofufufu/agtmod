package com.example.agtmod.event.listener;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.entity.MathematicianMob;
import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.entity.ModEntities;
import com.example.agtmod.world.dimension.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 高级数学家生成（基于区块加载检测结构，不依赖实体生成事件）：
 * <ul>
 *   <li>1 级（STUDENT）：暮色森林 终焉高原 · 终焉城堡</li>
 *   <li>2 级（SCHOLAR）：末地 · 末地城</li>
 *   <li>3 级（LAUREATE）：腐烂大教堂（putrid_cathedral）· 腐烂岛屿群系 · 教堂结构</li>
 *   <li>4 级（PARAGON）：自建星空平坦维度，平原生物群系，x/z 为 3141 整数倍（不含 0,0）</li>
 * </ul>
 * 0 级（HOBBYIST）村庄生成见 {@link MathematicianVillageSpawn}。
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MathematicianAdditionalSpawn {

    /* ───── 结构 ID ───── */
    private static final ResourceLocation END_CITY_ID =
            ResourceLocation.withDefaultNamespace("end_city");
    private static final ResourceLocation END_DIM =
            ResourceLocation.withDefaultNamespace("the_end");

    private static final ResourceLocation TF_FINAL_CASTLE_ID =
            ResourceLocation.parse("twilightforest:final_castle");
    private static final ResourceLocation TWILIGHT_FOREST_DIM =
            ResourceLocation.parse("twilightforest:twilight_forest");

    private static final ResourceLocation PUTRID_CATHEDRAL_DIM =
            ResourceLocation.parse("ageofmythology:putrid_cathedral");
    private static final ResourceLocation CHURCH_STRUCTURE_ID =
            ResourceLocation.parse("goety_revelation:church");
    private static final ResourceKey<Biome> PUTRID_ISLAND_BIOME =
            ResourceKey.create(Registries.BIOME, ResourceLocation.parse("ageofmythology:putrid_island"));

    /* ───── 去重容器 ───── */
    private static final Set<StructureKey> PROCESSED_STRUCTURES = ConcurrentHashMap.newKeySet();
    private static final Set<Long> SPAWNED_GRID = ConcurrentHashMap.newKeySet();
    private static final int GRID = 3141;

    private record StructureKey(
            ResourceLocation dimension,
            int minX, int minY, int minZ,
            int maxX, int maxY, int maxZ,
            String type) {

        static StructureKey of(ServerLevel level, BoundingBox box, String type) {
            return new StructureKey(
                    level.dimension().location(),
                    box.minX(), box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ(),
                    type);
        }
    }

    private MathematicianAdditionalSpawn() {}

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PROCESSED_STRUCTURES.clear();
        SPAWNED_GRID.clear();
    }

    /* ==================================================================
     * 所有生成统一走 ChunkEvent.Load 检测
     * ================================================================== */
    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;

        ResourceLocation dimId = level.dimension().location();

        /* ── 2 级：末地城 ── */
        if (dimId.equals(END_DIM)) {
            trySpawnInStructure(level, chunk, END_CITY_ID, "end_city", MathematicianTier.SCHOLAR, null);
        }

        /* ── 1 级：暮色森林终焉城堡 ── */
        if (dimId.equals(TWILIGHT_FOREST_DIM)) {
            trySpawnInStructure(level, chunk, TF_FINAL_CASTLE_ID, "final_castle", MathematicianTier.STUDENT, null);
        }

        /* ── 3 级：腐烂大教堂 · 腐烂岛屿群系 · 教堂结构 ── */
        if (dimId.equals(PUTRID_CATHEDRAL_DIM)) {
            trySpawnInStructure(level, chunk, CHURCH_STRUCTURE_ID, "putrid_church", MathematicianTier.LAUREATE, PUTRID_ISLAND_BIOME);
        }

        /* ── 4 级：星空平坦维度 · 3141 网格 ── */
        if (ModDimensions.isStarFlat(level.dimension())) {
            trySpawnGridInChunk(level, chunk);
        }
    }

    /* ==================================================================
     * 结构内生成（1/2/3 级共用）
     * ================================================================== */
    private static void trySpawnInStructure(ServerLevel level, LevelChunk chunk,
                                             ResourceLocation structId,
                                             String typeKey,
                                             MathematicianTier tier,
                                             @Nullable ResourceKey<Biome> requiredBiome) {
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure structure = registry.get(structId);
        if (structure == null) return;

        int cx = chunk.getPos().x;
        int cz = chunk.getPos().z;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int bx = (cx + dx) * 16 + 8;
                int bz = (cz + dz) * 16 + 8;
                int by = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz);
                if (by <= level.getMinBuildHeight()) by = level.getMinBuildHeight() + 1;

                StructureStart start = level.structureManager().getStructureWithPieceAt(
                        new BlockPos(bx, by, bz), structure);
                if (!start.isValid()) continue;

                StructureKey key = StructureKey.of(level, start.getBoundingBox(), typeKey);
                if (!PROCESSED_STRUCTURES.add(key)) continue;

                BlockPos spawnPos = findSpawnPos(level, start);
                if (spawnPos == null) continue;

                if (requiredBiome != null && !level.getBiome(spawnPos).is(requiredBiome)) continue;

                spawn(level, spawnPos.getX() + 0.5, spawnPos.getY() + 1.0, spawnPos.getZ() + 0.5, tier);
                return;
            }
        }
    }

    @Nullable
    private static BlockPos findSpawnPos(ServerLevel level, StructureStart start) {
        BoundingBox box = start.getBoundingBox();
        int xSpan = Math.max(1, box.getXSpan());
        int zSpan = Math.max(1, box.getZSpan());
        int ySpan = Math.max(1, box.getYSpan());

        for (int attempt = 0; attempt < 10; attempt++) {
            int x = box.minX() + level.random.nextInt(xSpan);
            int z = box.minZ() + level.random.nextInt(zSpan);
            int y = box.minY() + level.random.nextInt(ySpan);
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isSolidRender(level, pos.below())) {
                return pos;
            }
        }

        return new BlockPos(
                (box.minX() + box.maxX()) / 2,
                box.maxY(),
                (box.minZ() + box.maxZ()) / 2);
    }

    /* ==================================================================
     * 4 级：星空平坦维度 · 3141 网格
     * ================================================================== */
    private static void trySpawnGridInChunk(ServerLevel level, LevelChunk chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int maxX = chunk.getPos().getMaxBlockX();
        int maxZ = chunk.getPos().getMaxBlockZ();

        int startGX = (int) Math.floor((double) minX / GRID);
        int startGZ = (int) Math.floor((double) minZ / GRID);
        int endGX   = (int) Math.floor((double) maxX / GRID);
        int endGZ   = (int) Math.floor((double) maxZ / GRID);

        for (int gx = startGX; gx <= endGX; gx++) {
            for (int gz = startGZ; gz <= endGZ; gz++) {
                if (gx == 0 && gz == 0) continue;

                int x = gx * GRID;
                int z = gz * GRID;

                long gridKey = ((long) x << 32) | (z & 0xFFFFFFFFL);
                if (!SPAWNED_GRID.add(gridKey)) continue;

                int y = (int) ModDimensions.STAR_FLAT_SURFACE_Y;
                BlockPos surfacePos = new BlockPos(x, y, z);

                if (!level.getBiome(surfacePos).is(Biomes.PLAINS)) continue;

                spawn(level, x + 0.5, y + 1.0, z + 0.5, MathematicianTier.PARAGON);
            }
        }
    }

    /* ==================================================================
     * 通用生成
     * ================================================================== */
    private static void spawn(ServerLevel level, double x, double y, double z, MathematicianTier tier) {
        MathematicianMob mob = ModEntities.MATHEMATICIAN.get().create(level);
        if (mob == null) return;
        mob.moveTo(x, y, z, 0.0F, 0.0F);
        mob.setMathematicianTier(tier);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.STRUCTURE, null, null);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }
}

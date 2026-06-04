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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 高级数学家生成：
 * <ul>
 *   <li>1 级（STUDENT）：暮色森林 · 终焉高原地表最高处（无结构）</li>
 *   <li>2 级（SCHOLAR）：末地 · 末地城结构</li>
 *   <li>3 级（LAUREATE）：腐烂大教堂 · 腐烂岛屿群系 · 教堂结构</li>
 *   <li>4 级（PARAGON）：星空平坦维度，x/z 为 3141 整数倍（不含 0,0）</li>
 * </ul>
 * 0 级（HOBBYIST）村庄生成见 {@link MathematicianVillageSpawn}。
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MathematicianAdditionalSpawn {

    private static final ResourceLocation END_DIM =
            ResourceLocation.withDefaultNamespace("the_end");
    private static final ResourceLocation END_CITY_ID =
            ResourceLocation.withDefaultNamespace("end_city");

    private static final ResourceLocation TWILIGHT_FOREST_DIM =
            ResourceLocation.parse("twilightforest:twilight_forest");
    private static final ResourceKey<Biome> TF_FINAL_PLATEAU_BIOME =
            ResourceKey.create(Registries.BIOME, ResourceLocation.parse("twilightforest:final_plateau"));

    private static final ResourceLocation PUTRID_CATHEDRAL_DIM =
            ResourceLocation.parse("ageofmythology:putrid_cathedral");
    private static final ResourceLocation CHURCH_STRUCTURE_ID =
            ResourceLocation.parse("goety_revelation:church");
    private static final ResourceKey<Biome> PUTRID_ISLAND_BIOME =
            ResourceKey.create(Registries.BIOME, ResourceLocation.parse("ageofmythology:putrid_island"));

    private static final Set<StructureKey> PROCESSED_STRUCTURES = ConcurrentHashMap.newKeySet();
    private static final Set<Long> SPAWNED_GRID = ConcurrentHashMap.newKeySet();
    private static final Set<Long> SPAWNED_BIOME_GRID = ConcurrentHashMap.newKeySet();

    private static final int GRID = 3141;
    private static final int CHUNK_RADIUS = 4;
    private static final String FORCE_SPAWN_TAG = "agtmod_force_spawn";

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
        SPAWNED_BIOME_GRID.clear();
    }

    /* ==================================================================
     * 三种触发：进维度 / 进世界 / 每 5 秒
     * ================================================================== */
    @SubscribeEvent
    public static void onPlayerEnterDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        scanAroundPlayer((ServerPlayer) event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount != 0) return;
        scanAroundPlayer(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 100 != 0) return;
        scanAroundPlayer(player);
    }

    /* 绕开自定义维度的生物生成拦截 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityJoinLowest(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getEntity() instanceof MathematicianMob && event.getEntity().getTags().contains(FORCE_SPAWN_TAG)) {
            event.setCanceled(false);
        }
    }

    private static void scanAroundPlayer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ResourceLocation dimId = level.dimension().location();

        if (dimId.equals(END_DIM)) {
            scanStructures(level, player, END_CITY_ID, "end_city", MathematicianTier.SCHOLAR, null);
        } else if (dimId.equals(TWILIGHT_FOREST_DIM)) {
            scanBiomeSurface(level, player, TF_FINAL_PLATEAU_BIOME, MathematicianTier.STUDENT);
        } else if (dimId.equals(PUTRID_CATHEDRAL_DIM)) {
            scanStructures(level, player, CHURCH_STRUCTURE_ID, "putrid_church", MathematicianTier.LAUREATE, PUTRID_ISLAND_BIOME);
        } else if (ModDimensions.isStarFlat(level.dimension())) {
            scanGrid(level, player);
        }
    }

    /* ==================================================================
     * 1/2/3 级：结构内生成
     * ================================================================== */
    private static void scanStructures(ServerLevel level, ServerPlayer player,
                                        ResourceLocation structId,
                                        String typeKey, MathematicianTier tier,
                                        @Nullable ResourceKey<Biome> requiredBiome) {
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure structure = registry.get(structId);
        if (structure == null) return;

        int cx = player.chunkPosition().x;
        int cz = player.chunkPosition().z;

        for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
            for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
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
     * 1 级（暮色）：终焉高原 · 无结构 · 地表最高处
     * ================================================================== */
    private static void scanBiomeSurface(ServerLevel level, ServerPlayer player,
                                          ResourceKey<Biome> targetBiome,
                                          MathematicianTier tier) {
        int cx = player.chunkPosition().x;
        int cz = player.chunkPosition().z;

        for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
            for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
                int bx = (cx + dx) * 16 + 8;
                int bz = (cz + dz) * 16 + 8;

                // 检查最高处是否为目标群系
                int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz);
                BlockPos pos = new BlockPos(bx, topY + 150, bz);
                if (!level.getBiome(pos).is(targetBiome)) continue;

                // 1024 格（64 区块）间距去重，每个网格至多一只
                long gridKey = ((long) ((cx + dx) / 64) << 32) | ((long) ((cz + dz) / 64) & 0xFFFFFFFFL);
                if (!SPAWNED_BIOME_GRID.add(gridKey)) continue;

                spawn(level, bx + 0.5, topY + 150, bz + 0.5, tier);
                return;
            }
        }
    }

    /* ==================================================================
     * 4 级：星空平坦维度 · 3141 网格
     * ================================================================== */
    private static void scanGrid(ServerLevel level, ServerPlayer player) {
        int px = player.blockPosition().getX();
        int pz = player.blockPosition().getZ();

        int nearGX = (int) Math.round((double) px / GRID);
        int nearGZ = (int) Math.round((double) pz / GRID);

        for (int gx = nearGX - 1; gx <= nearGX + 1; gx++) {
            for (int gz = nearGZ - 1; gz <= nearGZ + 1; gz++) {
                if (gx == 0 && gz == 0) continue;

                int x = gx * GRID;
                int z = gz * GRID;

                long gridKey = ((long) x << 32) | (z & 0xFFFFFFFFL);
                if (!SPAWNED_GRID.add(gridKey)) continue;

                int y = (int) ModDimensions.STAR_FLAT_SURFACE_Y;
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
        mob.addTag(FORCE_SPAWN_TAG);
        level.addFreshEntity(mob);
    }
}

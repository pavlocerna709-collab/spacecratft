package com.jupiter2011;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/** Лунный рельеф: холмы (шум) + кратеры с валами. Одинаков во всех мирах. */
public class MoonGenerator extends ChunkGenerator {
    public static final Codec<MoonGenerator> CODEC = RecordCodecBuilder.create(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.getBiomeSource())
    ).apply(i, i.stable(MoonGenerator::new)));

    private static final int CELL = 64;

    public MoonGenerator(BiomeSource source) { super(source); }

    // ---------- рельеф ----------
    private static double hash(int x, int z, int salt) {
        int h = x * 374761393 + z * 668265263 + salt * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xffff) / 65535.0;
    }

    private static double smooth(double t) { return t * t * (3 - 2 * t); }

    private static double vnoise(double x, double z, int salt) {
        int x0 = (int) Math.floor(x), z0 = (int) Math.floor(z);
        double fx = smooth(x - x0), fz = smooth(z - z0);
        double a = hash(x0, z0, salt), b = hash(x0 + 1, z0, salt);
        double c = hash(x0, z0 + 1, salt), d = hash(x0 + 1, z0 + 1, salt);
        double top = a + (b - a) * fx, bot = c + (d - c) * fx;
        return (top + (bot - top) * fz) * 2 - 1; // [-1; 1]
    }

    /** Смещение высоты от кратеров. */
    private static double craters(int x, int z) {
        int gx = Math.floorDiv(x, CELL), gz = Math.floorDiv(z, CELL);
        double sum = 0;
        for (int cx = gx - 1; cx <= gx + 1; cx++) {
            for (int cz = gz - 1; cz <= gz + 1; cz++) {
                if (hash(cx, cz, 7) > 0.65) continue; // ~65% ячеек имеют кратер
                double r = 7 + hash(cx, cz, 11) * 18;
                double px = cx * CELL + 12 + hash(cx, cz, 13) * (CELL - 24);
                double pz = cz * CELL + 12 + hash(cx, cz, 17) * (CELL - 24);
                double d = Math.sqrt((x - px) * (x - px) + (z - pz) * (z - pz)) / r;
                if (d < 1.0) {
                    double depth = r * 0.45;
                    sum -= depth * (1 - d * d) * (1 - d * d * 0.3);
                }
                double rim = Math.exp(-((d - 1.05) * (d - 1.05)) / 0.05);
                sum += rim * r * 0.14;
            }
        }
        return sum;
    }

    static int height(int x, int z) {
        double h = 66
                + 14 * vnoise(x / 90.0, z / 90.0, 1)
                + 6 * vnoise(x / 28.0 + 50, z / 28.0 + 50, 2)
                + 1.5 * vnoise(x / 8.0, z / 8.0, 3);
        h += craters(x, z);
        return (int) Math.max(8, Math.min(150, Math.round(h)));
    }

    // ---------- ChunkGenerator ----------
    @Override protected Codec<? extends ChunkGenerator> codec() { return CODEC; }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor ex, Blender b, RandomState rs,
                                                        StructureManager sm, ChunkAccess chunk) {
        Heightmap oc = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap sf = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState dust = Blocks.ANDESITE.defaultBlockState();
        BlockState floor = Blocks.TUFF.defaultBlockState();
        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = minX + x, wz = minZ + z;
                int h = height(wx, wz);
                boolean inCrater = craters(wx, wz) < -3;
                for (int y = 0; y <= h; y++) {
                    BlockState s = y == 0 ? bedrock : (y > h - 4 ? (inCrater ? floor : dust) : stone);
                    chunk.setBlockState(pos.set(x, y, z), s, false);
                    oc.update(x, y, z, s);
                    sf.update(x, y, z, s);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyCarvers(WorldGenRegion r, long seed, RandomState rs, BiomeManager bm,
                             StructureManager sm, ChunkAccess c, GenerationStep.Carving step) { }

    @Override public void buildSurface(WorldGenRegion r, StructureManager sm, RandomState rs, ChunkAccess c) { }
    @Override public void spawnOriginalMobs(WorldGenRegion r) { }
    @Override public int getGenDepth() { return 256; }
    @Override public int getSeaLevel() { return 0; }
    @Override public int getMinY() { return 0; }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState rs) {
        return height(x, z) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState rs) {
        int h = height(x, z);
        BlockState[] col = new BlockState[level.getHeight()];
        for (int i = 0; i < col.length; i++) {
            int y = level.getMinBuildHeight() + i;
            col[i] = (y >= 0 && y <= h) ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(level.getMinBuildHeight(), col);
    }

    @Override public void addDebugScreenInfo(List<String> info, RandomState rs, BlockPos pos) { }
}

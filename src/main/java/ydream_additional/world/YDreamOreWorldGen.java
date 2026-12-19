/*
 * Overworld ore generation for Certus Quartz Ore and Charged Certus Quartz Ore.
 * 每区块尝试生成普通矿脉 18 次、充能矿脉 2 次，矿脉起点的高度为 1 到 72。
 */
package ydream_additional.world;

import ydream_additional.init.YDreamBlocks;
import net.minecraft.block.state.pattern.BlockMatcher;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

public class YDreamOreWorldGen implements IWorldGenerator {

    private static final int VEIN_SIZE = 4;
    private static final int CERTUS_VEINS_PER_CHUNK = 18;
    private static final int CHARGED_VEINS_PER_CHUNK = 2;
    private static final int MIN_Y = 1;
    private static final int MAX_Y = 72;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) return; // overworld only

        generateOre(world, random, chunkX, chunkZ, YDreamBlocks.CERTUS_QUARTZ_ORE.getDefaultState(),
            CERTUS_VEINS_PER_CHUNK);
        generateOre(world, random, chunkX, chunkZ, YDreamBlocks.CHARGED_CERTUS_QUARTZ_ORE.getDefaultState(),
            CHARGED_VEINS_PER_CHUNK);
    }

    private static void generateOre(World world, Random random, int chunkX, int chunkZ,
                                    net.minecraft.block.state.IBlockState ore, int veinsPerChunk) {
        WorldGenMinable gen = new WorldGenMinable(ore, VEIN_SIZE,
            BlockMatcher.forBlock(Blocks.STONE));
        for (int i = 0; i < veinsPerChunk; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = MIN_Y + random.nextInt(MAX_Y - MIN_Y + 1);
            int z = chunkZ * 16 + random.nextInt(16);
            gen.generate(world, random, new BlockPos(x, y, z));
        }
    }
}

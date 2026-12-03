package top.nanianjinxiu.naturananianjinxiu.worldgen.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import top.nanianjinxiu.naturananianjinxiu.block.mushroom.GlowshroomBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.mushroom.GlowshroomGrowth;
import top.nanianjinxiu.naturananianjinxiu.block.terrain.TaintedSoilBlock;

public final class GiantGlowshroomFeature extends Feature<NoneFeatureConfiguration> {
    public GiantGlowshroomFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        RandomSource random = context.random();
        if (random.nextInt(35) != 0) {
            return false;
        }
        WorldGenLevel level = context.level();
        boolean placed = false;
        for (int i = 0; i < 5; i++) {
            int x = context.origin().getX() + 4 + random.nextInt(24);
            int z = context.origin().getZ() + 4 + random.nextInt(24);
            int y = 32 + random.nextInt(64);
            BlockPos origin = null;
            while (--y >= Math.max(0, level.getMinBuildHeight())) {
                BlockPos soilPos = new BlockPos(x, y, z);
                BlockState soil = level.getBlockState(soilPos);
                if (soil.is(Blocks.NETHERRACK) || soil.is(Blocks.SOUL_SAND)
                        || soil.getBlock() instanceof TaintedSoilBlock) {
                    origin = soilPos.above();
                    break;
                }
            }
            GlowshroomBlocks.Color color = random.nextInt(3) == 0 ? GlowshroomBlocks.Color.PURPLE
                    : random.nextBoolean() ? GlowshroomBlocks.Color.GREEN : GlowshroomBlocks.Color.BLUE;
            if (origin == null || !PlantFeatures.canWrite(level, origin) || !level.isEmptyBlock(origin)) {
                continue;
            }
            BlockState small = switch (color) {
                case GREEN -> GlowshroomBlocks.GREEN.get().defaultBlockState();
                case BLUE -> GlowshroomBlocks.BLUE.get().defaultBlockState();
                case PURPLE -> GlowshroomBlocks.PURPLE.get().defaultBlockState();
            };
            placed |= GlowshroomGrowth.grow(level, origin, small, color, random);
        }
        return placed;
    }
}

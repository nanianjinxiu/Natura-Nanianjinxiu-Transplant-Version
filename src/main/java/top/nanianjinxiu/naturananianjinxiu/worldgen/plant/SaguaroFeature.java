package top.nanianjinxiu.naturananianjinxiu.worldgen.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class SaguaroFeature extends Feature<NoneFeatureConfiguration> {
    public SaguaroFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        RandomSource random = context.random();
        if (random.nextInt(5) != 0) {
            return false;
        }
        WorldGenLevel level = context.level();
        int x = context.origin().getX() + 8 + random.nextInt(16);
        int z = context.origin().getZ() + 8 + random.nextInt(16);
        Heightmap.Types heightmap = level instanceof ServerLevel
                ? Heightmap.Types.WORLD_SURFACE : Heightmap.Types.WORLD_SURFACE_WG;
        int y = level.getHeight(heightmap, x, z);
        BlockPos origin = new BlockPos(x, y, z);
        // 使用新版地表高度，修正旧版找到沙地后仍检查旧坐标、导致自然生成失败的问题。
        var soil = level.getBlockState(origin.below());
        return (soil.is(Blocks.SAND) || soil.is(Blocks.RED_SAND)) && SaguaroGrowth.grow(level, origin, random);
    }
}

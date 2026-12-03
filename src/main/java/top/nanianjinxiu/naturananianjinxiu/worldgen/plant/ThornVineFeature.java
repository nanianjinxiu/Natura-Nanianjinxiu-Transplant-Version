package top.nanianjinxiu.naturananianjinxiu.worldgen.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import top.nanianjinxiu.naturananianjinxiu.block.plant.PlantBlocks;

public final class ThornVineFeature extends Feature<NoneFeatureConfiguration> {
    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    public ThornVineFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        RandomSource random = context.random();
        if (random.nextInt(40) != 0) {
            return false;
        }
        WorldGenLevel level = context.level();
        boolean placed = false;
        for (int i = 0; i < 20; i++) {
            var state = PlantBlocks.THORN_VINE.get().defaultBlockState();
            for (int sides = random.nextInt(3) + 1; sides > 0; sides--) {
                state = state.setValue(VineBlock.getPropertyForFace(SIDES[random.nextInt(4)]), true);
            }
            int x = context.origin().getX() + 8 + random.nextInt(16);
            int z = context.origin().getZ() + 8 + random.nextInt(16);
            int size = random.nextInt(25) + 1;
            int bottom = 108 - (random.nextInt(size) + random.nextInt(size) + random.nextInt(size));
            for (int y = 108; y > bottom; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (PlantFeatures.canWrite(level, pos) && level.isEmptyBlock(pos)) {
                    placed |= level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                }
            }
        }
        return placed;
    }
}

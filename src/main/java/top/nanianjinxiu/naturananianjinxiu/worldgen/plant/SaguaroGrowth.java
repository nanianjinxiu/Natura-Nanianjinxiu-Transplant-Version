package top.nanianjinxiu.naturananianjinxiu.worldgen.plant;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import top.nanianjinxiu.naturananianjinxiu.block.plant.PlantBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.plant.SaguaroBlock;

public final class SaguaroGrowth {
    private static final Direction[] SIDES = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};

    private SaguaroGrowth() {
    }

    public static boolean grow(WorldGenLevel level, BlockPos origin, RandomSource source) {
        SaguaroBlock cactus = PlantBlocks.SAGUARO.get();
        BlockState base = level.getBlockState(origin);
        if (!PlantFeatures.canWrite(level, origin)
                || !base.isAir() && !base.is(PlantBlocks.SAGUARO_BABY.get())
                || !level.getBlockState(origin.below()).canSustainPlant(level, origin.below(), Direction.UP, cactus)) {
            return false;
        }
        Random random = new Random(source.nextLong());
        Set<BlockPos> positions = new LinkedHashSet<>();
        if (random.nextInt(20) == 0) {
            for (int height = 0; height < 6; height++) {
                positions.add(origin.above(height));
            }
            for (Direction side : SIDES) {
                positions.add(origin.above(2).relative(side));
            }
            for (int height = 0; height < 2; height++) {
                for (Direction side : SIDES) {
                    positions.add(origin.above(height + 2).relative(side, 2));
                    positions.add(origin.above(height + 3).relative(side, 3));
                    positions.add(origin.above(height + 5).relative(side));
                }
            }
        } else {
            int height = random.nextInt(4) + 3;
            for (int y = 0; y < height; y++) {
                positions.add(origin.above(y));
            }
            int branchY = height >= 5 ? 2 : 1;
            for (Direction side : SIDES) {
                if (random.nextBoolean()) {
                    int size = random.nextInt(height - branchY) + branchY - random.nextInt(3);
                    for (int y = 0; y < size; y++) {
                        positions.add(origin.above(branchY + y).relative(side));
                    }
                }
            }
        }
        // 先检查生成边界，防止幼苗长成半棵或写入未加载区块。
        for (BlockPos pos : positions) {
            if (!PlantFeatures.canWrite(level, pos) || level instanceof ServerLevel server && !server.hasChunkAt(pos)) {
                return false;
            }
        }
        boolean placed = false;
        for (BlockPos pos : positions) {
            BlockState old = level.getBlockState(pos);
            if (old.isAir() || old.canBeReplaced() || old.is(PlantBlocks.SAGUARO_BABY.get())) {
                placed |= level.setBlock(pos, cactus.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        // 旧版在渲染时计算连接，新版将六向连接实际写入方块状态。
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.is(cactus)) {
                level.setBlock(pos, cactus.connections(state, level, pos), Block.UPDATE_CLIENTS);
            }
        }
        return placed;
    }
}

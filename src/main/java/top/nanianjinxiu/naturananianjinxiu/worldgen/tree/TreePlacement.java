package top.nanianjinxiu.naturananianjinxiu.worldgen.tree;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

final class TreePlacement {
    private final WorldGenLevel level;
    private final TreeSpecies species;
    private final Map<BlockPos, BlockState> logs = new LinkedHashMap<>();
    private final Map<BlockPos, BlockState> leaves = new LinkedHashMap<>();

    TreePlacement(WorldGenLevel level, TreeSpecies species) {
        this.level = level;
        this.species = species;
    }

    static boolean canWrite(WorldGenLevel level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && level.ensureCanWrite(pos)
                && (!(level instanceof ServerLevel server) || server.hasChunkAt(pos));
    }

    boolean empty(BlockPos pos) {
        return canWrite(level, pos) && level.isEmptyBlock(pos)
                && !logs.containsKey(pos) && !leaves.containsKey(pos);
    }

    boolean canReplace(BlockPos pos) {
        if (!canWrite(level, pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        return state.getFluidState().isEmpty() && (state.canBeReplaced() || state.is(BlockTags.LEAVES));
    }

    boolean trunk(BlockPos pos) {
        if (!canReplace(pos) && !(species == TreeSpecies.WILLOW && canWrite(level, pos)
                && level.getFluidState(pos).is(FluidTags.WATER))) {
            return false;
        }
        putLog(pos, Direction.Axis.Y);
        return true;
    }

    boolean branch(List<BlockPos> points, Direction.Axis axis) {
        if (points.stream().anyMatch(pos -> !logs.containsKey(pos) && !canReplace(pos))) {
            return false;
        }
        for (BlockPos pos : points) {
            putLog(pos, axis);
        }
        return true;
    }

    private void putLog(BlockPos pos, Direction.Axis axis) {
        BlockPos key = pos.immutable();
        logs.putIfAbsent(key, species.log().setValue(RotatedPillarBlock.AXIS, axis));
        leaves.remove(key);
    }

    void leaf(BlockPos pos, BlockState state) {
        if (!logs.containsKey(pos) && canReplace(pos)) {
            leaves.putIfAbsent(pos.immutable(), state);
        }
    }

    boolean commit() {
        if (logs.isEmpty()) {
            return false;
        }
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(logs.keySet());
        while (!queue.isEmpty()) {
            BlockPos pos = queue.remove();
            int distance = logs.containsKey(pos) ? 1 : leaves.get(pos).getValue(LeavesBlock.DISTANCE) + 1;
            if (distance >= 7) {
                continue;
            }
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                BlockState leaf = leaves.get(next);
                if (leaf != null && leaf.getValue(LeavesBlock.DISTANCE) > distance) {
                    leaves.put(next, leaf.setValue(LeavesBlock.DISTANCE, distance));
                    queue.add(next);
                }
            }
        }
        logs.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_CLIENTS));
        leaves.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_CLIENTS));
        return true;
    }
}

package top.nanianjinxiu.naturananianjinxiu.block.mushroom;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class GlowshroomGrowth {
    private GlowshroomGrowth() {
    }

    public static boolean grow(WorldGenLevel level, BlockPos pos, BlockState small, GlowshroomBlocks.Color color,
                     RandomSource random) {
        if (!level.getBlockState(pos.below()).is(GlowshroomBlock.GROW_BLOCKS)) {
            return false;
        }
        int height = color == GlowshroomBlocks.Color.PURPLE ? 1 + random.nextInt(4) : 4 + random.nextInt(3);
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        int firstLayer = switch (color) {
            case GREEN -> height;
            case BLUE -> height - 3;
            case PURPLE -> height - 1;
        };
        for (int y = firstLayer; y <= height; y++) {
            int radius = switch (color) {
                case GREEN -> 3;
                case BLUE -> y < height ? 2 : 1;
                case PURPLE -> y < height ? 3 : 2;
            };
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    GlowshroomPart part = GlowshroomPart.cap(x, z, radius);
                    if (y < height && part == GlowshroomPart.CENTER) {
                        if (height > 1) {
                            continue;
                        }
                        part = GlowshroomPart.ALL_INSIDE;
                    }
                    if (color == GlowshroomBlocks.Color.PURPLE && y < height) {
                        if (Math.abs(x) == radius && Math.abs(z) == radius) {
                            continue;
                        }
                        // 旧版紫色菌盖在下层边缘内收两格，四个斜角由下方单独补齐。
                        part = purpleEdge(x, z, radius, part);
                    }
                    blocks.put(pos.offset(x, y, z), GlowshroomBlocks.largeState(color, part));
                }
            }
        }
        if (color == GlowshroomBlocks.Color.PURPLE) {
            blocks.put(pos.offset(-2, height - 1, -2), GlowshroomBlocks.largeState(color, GlowshroomPart.NORTH_WEST));
            blocks.put(pos.offset(2, height - 1, -2), GlowshroomBlocks.largeState(color, GlowshroomPart.NORTH_EAST));
            blocks.put(pos.offset(-2, height - 1, 2), GlowshroomBlocks.largeState(color, GlowshroomPart.SOUTH_WEST));
            blocks.put(pos.offset(2, height - 1, 2), GlowshroomBlocks.largeState(color, GlowshroomPart.SOUTH_EAST));
        }
        for (int y = 0; y < height; y++) {
            blocks.put(pos.above(y), GlowshroomBlocks.largeState(color, GlowshroomPart.STEM));
        }

        // 先检查整个预留空间，空间不足时保留小蘑菇，避免生成一半。
        for (int y = 0; y <= height + 1; y++) {
            int radius = y <= 3 ? 0 : 3;
            for (BlockPos target : BlockPos.betweenClosed(pos.offset(-radius, y, -radius), pos.offset(radius, y, radius))) {
                if (!canReplace(level, target, pos, small)) {
                    return false;
                }
            }
        }
        for (BlockPos target : blocks.keySet()) {
            if (!canReplace(level, target, pos, small)) {
                return false;
            }
        }
        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            level.setBlock(entry.getKey(), entry.getValue(), level instanceof ServerLevel ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS);
        }
        return true;
    }

    private static boolean canReplace(WorldGenLevel level, BlockPos target, BlockPos origin, BlockState small) {
        if (level.isOutsideBuildHeight(target) || !level.ensureCanWrite(target)
                || level instanceof ServerLevel server && !server.hasChunkAt(target)) {
            return false;
        }
        BlockState state = level.getBlockState(target);
        return state.isAir() || state.is(BlockTags.LEAVES) || target.equals(origin) && state.equals(small);
    }

    private static GlowshroomPart purpleEdge(int x, int z, int radius, GlowshroomPart part) {
        if (x == -(radius - 2) && z == -radius || x == -radius && z == -(radius - 2)) {
            return GlowshroomPart.NORTH_WEST;
        }
        if (x == radius - 2 && z == -radius || x == radius && z == -(radius - 2)) {
            return GlowshroomPart.NORTH_EAST;
        }
        if (x == -(radius - 2) && z == radius || x == -radius && z == radius - 2) {
            return GlowshroomPart.SOUTH_WEST;
        }
        if (x == radius - 2 && z == radius || x == radius && z == radius - 2) {
            return GlowshroomPart.SOUTH_EAST;
        }
        return part;
    }
}

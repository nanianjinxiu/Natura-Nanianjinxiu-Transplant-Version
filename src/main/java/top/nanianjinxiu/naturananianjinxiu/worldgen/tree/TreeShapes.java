package top.nanianjinxiu.naturananianjinxiu.worldgen.tree;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import top.nanianjinxiu.naturananianjinxiu.block.wood.LeavesBlocks;

// Tree geometry adapted from Natura 1.12's CC0 tree generators.
final class TreeShapes {
    private static final int[][] DIAGONALS = {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
    private static final int[][] CARDINALS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    static boolean plan(TreePlacement tree, BlockPos base, TreeSpecies species, RandomSource random) {
        int height = species.minHeight + random.nextInt(species.heightRange);
        return switch (species) {
            case WILLOW -> willow(tree, base, height, random);
            case HOPSEED -> hopseed(tree, base, height, random);
            case EUCALYPTUS -> eucalyptus(tree, base, height, random);
            case SAKURA, GHOSTWOOD -> fancy(tree, base, height, species.leaves(), random);
            case BLOODWOOD -> bloodwood(tree, base, height, random);
            case FUSEWOOD, DARKWOOD -> small(tree, base, Math.max(4, height), species, random);
            default -> small(tree, base, height, species, random);
        };
    }

    private static boolean small(TreePlacement tree, BlockPos base, int height, TreeSpecies species, RandomSource random) {
        if (!column(tree, base, height, 1)) {
            return false;
        }
        canopy(tree, base.above(height), 1, species, random);
        return true;
    }

    private static void canopy(TreePlacement tree, BlockPos top, int topRadius, TreeSpecies species, RandomSource random) {
        BlockState normal = species.leaves();
        for (int layer = -3; layer <= 0; layer++) {
            int radius = topRadius - layer / 2;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    boolean corner = Math.abs(x) == radius && Math.abs(z) == radius;
                    if (corner && (random.nextInt(2) == 0 || layer == 0)) {
                        continue;
                    }
                    BlockState leaf = normal;
                    if (species == TreeSpecies.DARKWOOD) {
                        leaf = random.nextInt(25) == 0 ? LeavesBlocks.DARKWOOD_FRUIT.get().defaultBlockState()
                                : random.nextInt(15) == 0 ? LeavesBlocks.DARKWOOD_FLOWERING.get().defaultBlockState() : normal;
                    }
                    tree.leaf(top.offset(x, layer, z), leaf);
                }
            }
        }
    }

    private static boolean willow(TreePlacement tree, BlockPos base, int height, RandomSource random) {
        if (!column(tree, base, height, 1)) {
            return false;
        }
        BlockPos top = base.above(height);
        canopy(tree, top, 2, TreeSpecies.WILLOW, random);
        BlockState leaf = TreeSpecies.WILLOW.leaves();
        for (int layer = -3; layer <= 0; layer++) {
            int radius = 2 - layer / 2;
            for (int offset = -radius + 1; offset < radius; offset++) {
                for (int[] direction : CARDINALS) {
                    BlockPos start = top.offset(direction[0] * (radius + 1) + direction[1] * offset,
                            layer, direction[1] * (radius + 1) + direction[0] * offset);
                    if (random.nextInt(4) == 0) {
                        for (int length = 0; length < 5 && tree.empty(start.below(length)); length++) {
                            tree.leaf(start.below(length), leaf);
                        }
                    }
                }
            }
        }
        return true;
    }

    private static boolean hopseed(TreePlacement tree, BlockPos base, int height, RandomSource random) {
        if (!column(tree, base, height, 1)
                || !column(tree, base.east(), Math.max(2, height - 1), 1)
                || !column(tree, base.south(), Math.max(2, height - 1), 1)
                || !column(tree, base.south().east(), Math.max(2, height - 1), 1)) {
            return false;
        }
        BlockState leaf = TreeSpecies.HOPSEED.leaves();
        BlockPos top = base.above(height);
        for (int layer = -2; layer <= 0; layer++) {
            int radius = 3 - layer;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    int squared = x * x + z * z;
                    if ((x >= 0 || z >= 0 || squared <= radius * radius)
                            && (x <= 0 && z <= 0 || squared <= (radius + 1) * (radius + 1))
                            && (random.nextInt(4) != 0 || squared <= (radius - 1) * (radius - 1))) {
                        tree.leaf(top.offset(x, layer, z), leaf);
                    }
                }
            }
        }
        return true;
    }

    private static boolean eucalyptus(TreePlacement tree, BlockPos base, int height, RandomSource random) {
        if (!column(tree, base, height, 1)) {
            return false;
        }
        BlockState leaf = TreeSpecies.EUCALYPTUS.leaves();
        BlockPos branchBase = base.above(height - 3);
        for (int[] direction : DIAGONALS) {
            eucalyptusBranch(tree, branchBase, direction, true, leaf, random);
        }
        for (int[] direction : CARDINALS) {
            eucalyptusBranch(tree, branchBase, direction, false, leaf, random);
        }
        leafyCross(tree, base.above(height), 1, leaf);
        return true;
    }

    private static void eucalyptusBranch(TreePlacement tree, BlockPos start, int[] direction, boolean diagonal,
                                         BlockState leaf, RandomSource random) {
        List<BlockPos> branch = new ArrayList<>();
        BlockPos tip = start;
        for (int step = 0; step < 4; step++) {
            int rise = random.nextInt(6) % 3;
            tip = wander(tip, direction, diagonal, rise, rise, random);
            if (rise == 2) {
                branch.add(tip.below());
            }
            branch.add(tip);
        }
        // 旧版桉树枝干沿用主干的原木状态，不随枝条延伸方向旋转。
        if (tree.branch(branch, Direction.Axis.Y)) {
            leafyCross(tree, tip, 1, leaf);
        }
    }

    private static boolean bloodwood(TreePlacement tree, BlockPos base, int height, RandomSource random) {
        BlockPos[] corners = {base, base.east(), base.south(), base.south().east()};
        for (BlockPos corner : corners) {
            if (!column(tree, corner, height, -1)) {
                return false;
            }
        }
        BlockState leaf = TreeSpecies.BLOODWOOD.leaves();
        for (int i = 0; i < corners.length; i++) {
            BlockPos crown = corners[i].below(height);
            bloodwoodFoliage(tree, crown, DIAGONALS[i], true, leaf, random);
            bloodwoodFoliage(tree, crown, CARDINALS[i], false, leaf, random);
        }
        return true;
    }

    private static void bloodwoodFoliage(TreePlacement tree, BlockPos start, int[] direction, boolean diagonal,
                                          BlockState leaf, RandomSource random) {
        BlockPos tip = start;
        for (int step = 0; step < 4; step++) {
            int variation = random.nextInt(6) % 3;
            tip = wander(tip, direction, diagonal, variation, variation - 1, random);
            leafyCross(tree, tip, -1, leaf);
        }
    }

    private static BlockPos wander(BlockPos from, int[] direction, boolean diagonal, int variation, int dy,
                                   RandomSource random) {
        int dx = diagonal ? (variation == 0 ? 0 : direction[0])
                : direction[0] == 0 ? random.nextInt(3) - 1 : direction[0];
        int dz = diagonal ? (variation == 1 ? 0 : direction[1])
                : direction[1] == 0 ? random.nextInt(3) - 1 : direction[1];
        return from.offset(dx, dy, dz);
    }

    private static void leafyCross(TreePlacement tree, BlockPos center, int up, BlockState leaf) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) + Math.abs(z) <= 3) {
                    tree.leaf(center.offset(x, 0, z), leaf);
                }
                if (Math.abs(x) <= 1 && Math.abs(z) <= 1) {
                    tree.leaf(center.offset(x, up, z), leaf);
                }
            }
        }
    }

    private static boolean fancy(TreePlacement tree, BlockPos base, int height, BlockState leaf, RandomSource random) {
        int clearHeight = 0;
        while (clearHeight < height && tree.canReplace(base.above(clearHeight))) {
            clearHeight++;
        }
        if (clearHeight < height && clearHeight < 6) {
            return false;
        }
        height = clearHeight;
        int trunk = (int) (height * 0.618D);
        if (!column(tree, base, trunk + 1, 1)) {
            return false;
        }
        int leafHeight = 4;
        foliageNode(tree, base.above(height - leafHeight), leaf);
        int nodesPerLayer = (int) (1.382D + Math.pow(height / 13.0D, 2.0D));
        for (int y = height - leafHeight; y >= height * 0.3F; y--) {
            double radius = Math.sqrt(y * (height - y)) * 0.5D;
            for (int node = 0; node < nodesPerLayer; node++) {
                double distance = radius * (random.nextFloat() + 0.328D);
                double angle = random.nextFloat() * 2.0D * Math.PI;
                int x = (int) Math.floor(distance * Math.sin(angle) + 0.5D);
                int z = (int) Math.floor(distance * Math.cos(angle) + 0.5D);
                BlockPos center = base.offset(x, y - 1, z);
                if (!clearLine(tree, center, center.above(leafHeight))) {
                    continue;
                }
                int startHeight = Math.min(trunk, (int) (y - 1 - Math.hypot(x, z) * 0.381D));
                if (startHeight >= height * 0.2D) {
                    Direction.Axis axis = Math.abs(x) >= Math.abs(z) ? Direction.Axis.X : Direction.Axis.Z;
                    if (!tree.branch(line(base.above(startHeight), center), axis)) {
                        continue;
                    }
                }
                foliageNode(tree, center, leaf);
            }
        }
        return true;
    }

    private static void foliageNode(TreePlacement tree, BlockPos base, BlockState leaf) {
        for (int y = 0; y < 4; y++) {
            int radius = y == 0 || y == 3 ? 2 : 3;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (Math.hypot(Math.abs(x) + 0.5D, Math.abs(z) + 0.5D) <= radius) {
                        tree.leaf(base.offset(x, y, z), leaf);
                    }
                }
            }
        }
    }

    private static boolean clearLine(TreePlacement tree, BlockPos from, BlockPos to) {
        return line(from, to).stream().allMatch(tree::canReplace);
    }

    private static List<BlockPos> line(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        int dz = to.getZ() - from.getZ();
        int length = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
        if (length == 0) {
            return List.of(from);
        }
        List<BlockPos> points = new ArrayList<>(length + 1);
        for (int step = 0; step <= length; step++) {
            float fraction = (float) step / length;
            points.add(from.offset(Math.round(dx * fraction), Math.round(dy * fraction), Math.round(dz * fraction)));
        }
        return points;
    }

    private static boolean column(TreePlacement tree, BlockPos base, int height, int direction) {
        for (int y = 0; y < height; y++) {
            if (!tree.trunk(base.offset(0, y * direction, 0))) {
                return false;
            }
        }
        return true;
    }
}

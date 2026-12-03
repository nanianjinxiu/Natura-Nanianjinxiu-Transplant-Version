package top.nanianjinxiu.naturananianjinxiu.worldgen.plant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;
import top.nanianjinxiu.naturananianjinxiu.block.berry.BerryBushBlock;
import top.nanianjinxiu.naturananianjinxiu.block.terrain.TaintedSoilBlock;

public final class BerryPatchFeature extends Feature<BerryPatchFeature.Configuration> {
    public record Configuration(BlockState state, boolean nether, int rarity, int minY, int heightRange,
                                float minRain, float maxRain, float minTemperature, float maxTemperature)
            implements FeatureConfiguration {
        static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("state").forGetter(Configuration::state),
                Codec.BOOL.fieldOf("nether").forGetter(Configuration::nether),
                Codec.intRange(1, 4096).fieldOf("rarity").forGetter(Configuration::rarity),
                Codec.INT.fieldOf("min_y").forGetter(Configuration::minY),
                Codec.intRange(1, 4096).fieldOf("height_range").forGetter(Configuration::heightRange),
                Codec.FLOAT.optionalFieldOf("min_rain", -10.0F).forGetter(Configuration::minRain),
                Codec.FLOAT.optionalFieldOf("max_rain", 10.0F).forGetter(Configuration::maxRain),
                Codec.FLOAT.optionalFieldOf("min_temperature", -10.0F).forGetter(Configuration::minTemperature),
                Codec.FLOAT.optionalFieldOf("max_temperature", 10.0F).forGetter(Configuration::maxTemperature)
        ).apply(instance, Configuration::new));
    }

    public BerryPatchFeature() {
        super(Configuration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Configuration config = context.config();
        if (!(config.state().getBlock() instanceof BerryBushBlock)
                || config.nether() && !level.dimensionType().ultraWarm()
                || random.nextInt(config.rarity()) != 0) {
            return false;
        }
        Biome biome = level.getBiome(context.origin().offset(8, 0, 8)).value();
        float rain = biome.getModifiedClimateSettings().downfall();
        float temperature = biome.getBaseTemperature();
        if (rain < config.minRain() || rain > config.maxRain()
                || temperature < config.minTemperature() || temperature > config.maxTemperature()) {
            return false;
        }
        int x = context.origin().getX() + 8 + random.nextInt(16);
        int y = config.minY() + random.nextInt(config.heightRange());
        int z = context.origin().getZ() + 8 + random.nextInt(16);
        BlockPos origin = findGround(level, new BlockPos(x, y, z), config);
        if (origin == null) {
            return false;
        }
        int size = random.nextInt(10);
        if (size == 9) {
            boolean placed = false;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    for (int dy = -1; dy <= 0; dy++) {
                        placed |= put(level, origin.offset(dx, dy, dz), config.state(), fullAge(random));
                    }
                }
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    placed |= put(level, origin.offset(dx, 1, dz), config.state(), fullAge(random));
                    placed |= put(level, origin.offset(dx, -2, dz), config.state(), fullAge(random));
                }
            }
            return placed;
        }
        if (size >= 7) {
            BlockPos ground = origin;
            while (ground.getY() > level.getMinBuildHeight() + 1
                    && (level.isEmptyBlock(ground) || level.getBlockState(ground).is(BlockTags.LEAVES))) {
                ground = ground.below();
            }
            BlockState soil = level.getBlockState(ground);
            if (config.nether() ? !soil.is(Blocks.NETHERRACK) && !soil.is(Blocks.SOUL_SAND)
                    : !soil.is(Blocks.DIRT) && !soil.is(Blocks.GRASS_BLOCK)) {
                return false;
            }
            // 旧版 pos.up() 未赋值，灌木底层从地面层开始；实体土块由 put 保留。
            boolean placed = false;
            for (int dy = 0; dy <= 2; dy++) {
                int radius = 2 - dy;
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (Math.abs(dx) == radius && Math.abs(dz) == radius) {
                            continue;
                        }
                        placed |= put(level, ground.offset(dx, dy, dz), config.state(), fullAge(random));
                    }
                }
            }
            return placed;
        }
        boolean placed = put(level, origin, config.state(), size >= 3 ? fullAge(random) : random.nextInt(3));
        if (size >= 3) {
            for (Direction direction : new Direction[]{Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH}) {
                if (random.nextBoolean()) {
                    placed |= put(level, origin.relative(direction), config.state(), random.nextInt(3));
                }
            }
        }
        return placed;
    }

    private static BlockPos findGround(WorldGenLevel level, BlockPos start, Configuration config) {
        if (supported(level, start, config) && replaceable(level, start)) {
            return start;
        }
        // 旧版下界回退扫描误用 X 坐标作高度；改为从抽到的 Y 向下找，避免生成依赖东西坐标。
        int top = config.nether() ? start.getY() : config.minY() + config.heightRange();
        int bottom = config.nether() ? Math.max(1, level.getMinBuildHeight() + 1) : config.minY();
        for (int y = Math.min(top, level.getMaxBuildHeight() - 1); y >= bottom; y--) {
            BlockPos pos = new BlockPos(start.getX(), y, start.getZ());
            if (supported(level, pos, config) && replaceable(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean supported(WorldGenLevel level, BlockPos pos, Configuration config) {
        BlockState soil = level.getBlockState(pos.below());
        return config.nether() ? soil.is(Blocks.NETHERRACK) || soil.is(Blocks.SOUL_SAND)
                || soil.getBlock() instanceof TaintedSoilBlock
                || soil.canSustainPlant(level, pos.below(), Direction.UP, new NetherBerryPlant(config.state()))
                : soil.is(Blocks.DIRT) || soil.is(Blocks.GRASS_BLOCK);
    }

    private record NetherBerryPlant(BlockState state) implements IPlantable {
        @Override
        public PlantType getPlantType(BlockGetter level, BlockPos pos) {
            return PlantType.NETHER;
        }

        @Override
        public BlockState getPlant(BlockGetter level, BlockPos pos) {
            return state;
        }
    }

    private static boolean replaceable(WorldGenLevel level, BlockPos pos) {
        if (!PlantFeatures.canWrite(level, pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        return state.getFluidState().isEmpty()
                && (state.isAir() || state.canBeReplaced() || state.is(BlockTags.LEAVES));
    }

    private static boolean put(WorldGenLevel level, BlockPos pos, BlockState state, int age) {
        return replaceable(level, pos)
                && level.setBlock(pos, state.setValue(BerryBushBlock.AGE, age), Block.UPDATE_CLIENTS);
    }

    private static int fullAge(RandomSource random) {
        return random.nextInt(5) == 0 ? 3 : 2;
    }
}

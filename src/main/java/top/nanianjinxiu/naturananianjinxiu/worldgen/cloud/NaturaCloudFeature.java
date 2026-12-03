package top.nanianjinxiu.naturananianjinxiu.worldgen.cloud;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import top.nanianjinxiu.naturananianjinxiu.block.cloud.CloudBlocks;

public final class NaturaCloudFeature extends Feature<NaturaCloudFeature.Configuration> {
    public enum Kind implements StringRepresentable {
        WHITE, DARK, ASH, SULFUR;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        BlockState state() {
            return switch (this) {
                case WHITE -> CloudBlocks.WHITE.get().defaultBlockState();
                case DARK -> CloudBlocks.DARK.get().defaultBlockState();
                case ASH -> CloudBlocks.ASH.get().defaultBlockState();
                case SULFUR -> CloudBlocks.SULFUR.get().defaultBlockState();
            };
        }
    }

    public record Configuration(Kind kind, int rarity, int minY, int heightRange, int attempts)
            implements FeatureConfiguration {
        static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(Configuration::kind),
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("rarity").forGetter(Configuration::rarity),
                Codec.INT.fieldOf("min_y").forGetter(Configuration::minY),
                Codec.intRange(1, 4096).fieldOf("height_range").forGetter(Configuration::heightRange),
                Codec.intRange(1, 256).optionalFieldOf("attempts", 1).forGetter(Configuration::attempts)
        ).apply(instance, Configuration::new));
    }

    public NaturaCloudFeature() {
        super(Configuration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Configuration config = context.config();
        Kind kind = config.kind();
        BlockPos origin = context.origin();
        if (!canGenerate(level, origin, kind) || random.nextInt(config.rarity()) != 0) {
            return false;
        }
        // 旧版区块坐标 + 8 后再取 0～15；乌云同一列连续尝试十次。
        int x = origin.getX() + 8 + random.nextInt(16);
        int y = kind == Kind.DARK ? config.minY() : config.minY() + random.nextInt(config.heightRange());
        int z = origin.getZ() + 8 + random.nextInt(16);
        boolean placed = false;
        for (int attempt = 0; attempt < config.attempts(); attempt++) {
            if (kind == Kind.DARK) {
                y = config.minY() + random.nextInt(config.heightRange());
            }
            int size = cloudSize(kind, random);
            if (size != 0) {
                placed |= placeCloud(level, random, new BlockPos(x, y, z), kind.state(), size);
            }
        }
        return placed;
    }

    private static boolean canGenerate(WorldGenLevel level, BlockPos origin, Kind kind) {
        return switch (kind) {
            case WHITE -> !level.getLevel().dimension().equals(Level.END)
                    && level.getBiome(new BlockPos(origin.getX() + 8, 0, origin.getZ() + 8))
                    .value().getBaseTemperature() > 0.15F;
            case DARK -> level.getLevel().dimension().equals(Level.END);
            case ASH -> level.dimensionType().effectsLocation().equals(BuiltinDimensionTypes.NETHER_EFFECTS);
            // 旧版 generateNether 中硫磺云分支没有维度判断，不能一并限制到下界。
            case SULFUR -> true;
        };
    }

    private static int cloudSize(Kind kind, RandomSource random) {
        if (kind == Kind.DARK) {
            // 旧版四档乌云实际全是 size=10，且逐次抽签，可能本次不生成。
            return random.nextInt(5) == 0 || random.nextInt(7) == 0
                    || random.nextInt(9) == 0 || random.nextInt(12) == 0 ? 10 : 0;
        }
        int roll = random.nextInt(12);
        if (kind == Kind.WHITE) {
            return roll < 5 ? 10 : roll < 9 ? 20 : roll < 11 ? 30 : 40;
        }
        // 旧版灰烬云的中档误用了 smallAshCloudGen，保留实际的 size=10。
        return roll < 3 ? 3 : roll < 5 ? 10 : roll < 9 ? (kind == Kind.ASH ? 10 : 18)
                : roll < 11 ? 27 : 37;
    }

    private static boolean placeCloud(WorldGenLevel level, RandomSource random, BlockPos origin,
                                      BlockState cloud, int size) {
        int driftX = random.nextInt(3) - 1;
        int driftZ = random.nextInt(3) - 1;
        boolean placed = false;
        for (int i = 0; i < size; i++) {
            int startX = origin.getX() + random.nextInt(3) - 1 + driftX;
            int startY = origin.getY();
            int startZ = origin.getZ() + random.nextInt(3) - 1 + driftZ;
            if (random.nextBoolean()) {
                startY = origin.getY() + random.nextInt(3) - 1;
            }
            // 随机循环边界和曼哈顿距离判断均沿用旧版 CloudsGenerator 的非扁平云算法。
            for (int x = startX; x < startX + random.nextInt(4) + 3; x++) {
                for (int y = startY; y < startY + random.nextInt(1) + 2; y++) {
                    for (int z = startZ; z < startZ + random.nextInt(4) + 3; z++) {
                        if (Math.abs(startX - x) + Math.abs(startY - y) + Math.abs(startZ - z)
                                >= 4 + random.nextInt(2)) {
                            continue;
                        }
                        BlockPos pos = new BlockPos(x, y, z);
                        // 新版世界生成只写允许的区块范围；只替换空气，不覆盖地形。
                        if (!level.isOutsideBuildHeight(pos) && level.ensureCanWrite(pos) && level.isEmptyBlock(pos)) {
                            placed |= level.setBlock(pos, cloud, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
        return placed;
    }
}

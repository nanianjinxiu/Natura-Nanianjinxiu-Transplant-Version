package top.nanianjinxiu.naturananianjinxiu.worldgen.plant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public final class PlantPatchFeature extends Feature<PlantPatchFeature.Configuration> {
    public record Configuration(BlockState state, int rarity, int minY, int heightRange,
                                int attempts, boolean crop, int verticalSpread) implements FeatureConfiguration {
        static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("state").forGetter(Configuration::state),
                Codec.intRange(1, 4096).fieldOf("rarity").forGetter(Configuration::rarity),
                Codec.INT.fieldOf("min_y").forGetter(Configuration::minY),
                Codec.intRange(1, 4096).fieldOf("height_range").forGetter(Configuration::heightRange),
                Codec.intRange(1, 512).fieldOf("attempts").forGetter(Configuration::attempts),
                Codec.BOOL.optionalFieldOf("crop", false).forGetter(Configuration::crop),
                Codec.intRange(1, 32).optionalFieldOf("vertical_spread", 4).forGetter(Configuration::verticalSpread)
        ).apply(instance, Configuration::new));
    }

    public PlantPatchFeature() {
        super(Configuration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Configuration config = context.config();
        if (random.nextInt(config.rarity()) != 0) {
            return false;
        }
        if (config.crop()) {
            Biome biome = level.getBiome(context.origin().offset(8, 0, 8)).value();
            float temperature = biome.getBaseTemperature();
            float rain = biome.getModifiedClimateSettings().downfall();
            if (temperature < 0.11F || temperature > 1.0F || rain < 0.11F || rain > 2.0F) {
                return false;
            }
        }
        BlockPos origin = context.origin().offset(8 + random.nextInt(16), 0, 8 + random.nextInt(16));
        origin = new BlockPos(origin.getX(), config.minY() + random.nextInt(config.heightRange()), origin.getZ());
        boolean placed = false;
        for (int i = 0; i < config.attempts(); i++) {
            BlockPos pos = origin.offset(random.nextInt(8) - random.nextInt(8),
                    random.nextInt(config.verticalSpread()) - random.nextInt(config.verticalSpread()),
                    random.nextInt(8) - random.nextInt(8));
            if (PlantFeatures.canWrite(level, pos) && level.isEmptyBlock(pos) && config.state().canSurvive(level, pos)) {
                placed |= level.setBlock(pos, config.state(), Block.UPDATE_CLIENTS);
            }
        }
        return placed;
    }
}

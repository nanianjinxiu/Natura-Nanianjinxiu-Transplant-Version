package top.nanianjinxiu.naturananianjinxiu.worldgen.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import top.nanianjinxiu.naturananianjinxiu.block.wood.NaturaSaplingBlock;
import top.nanianjinxiu.naturananianjinxiu.block.wood.SaplingBlocks;

public final class NaturaTreeFeature extends Feature<NaturaTreeFeature.Configuration> {
    public record Configuration(TreeSpecies species, boolean natural) implements FeatureConfiguration {
        static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                StringRepresentable.fromEnum(TreeSpecies::values).fieldOf("species").forGetter(Configuration::species),
                Codec.BOOL.optionalFieldOf("natural", false).forGetter(Configuration::natural)
        ).apply(instance, Configuration::new));
    }

    public NaturaTreeFeature() {
        super(Configuration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        WorldGenLevel level = context.level();
        TreeSpecies species = context.config().species();
        NaturaSaplingBlock sapling = SaplingBlocks.get(species).get();
        BlockPos origin = context.origin();
        if (context.config().natural()) {
            origin = findSite(level, origin, species, sapling);
        }
        if (origin == null || !TreePlacement.canWrite(level, origin)
                || !sapling.canSurvive(sapling.defaultBlockState(), level, origin)) {
            return false;
        }
        TreePlacement placement = new TreePlacement(level, species);
        return TreeShapes.plan(placement, origin, species, context.random()) && placement.commit();
    }

    private static BlockPos findSite(WorldGenLevel level, BlockPos origin, TreeSpecies species, NaturaSaplingBlock sapling) {
        if (species.nether()) {
            int step = species == TreeSpecies.BLOODWOOD ? 1 : -1;
            int lower = Math.max(level.getMinBuildHeight() + 1, 1);
            int upper = Math.min(level.getMaxBuildHeight() - 2, 119);
            for (BlockPos pos = origin; pos.getY() >= lower && pos.getY() <= upper; pos = pos.offset(0, step, 0)) {
                if (level.isEmptyBlock(pos) && sapling.canSurvive(sapling.defaultBlockState(), level, pos)) {
                    return pos;
                }
            }
            return null;
        }
        if (species == TreeSpecies.WILLOW) {
            while (origin.getY() > level.getMinBuildHeight() + 1
                    && level.getFluidState(origin.below()).is(FluidTags.WATER)) {
                origin = origin.below();
            }
        }
        return origin;
    }
}

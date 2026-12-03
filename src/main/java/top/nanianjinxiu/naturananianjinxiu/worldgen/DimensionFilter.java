package top.nanianjinxiu.naturananianjinxiu.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import top.nanianjinxiu.naturananianjinxiu.config.WorldgenConfig;

public final class DimensionFilter extends PlacementFilter {
    public static final Codec<DimensionFilter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StringRepresentable.fromEnum(WorldgenConfig.Group::values).fieldOf("group").forGetter(DimensionFilter::group)
    ).apply(instance, DimensionFilter::new));
    private final WorldgenConfig.Group group;

    public DimensionFilter(WorldgenConfig.Group group) {
        this.group = group;
    }

    public WorldgenConfig.Group group() {
        return group;
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return WorldgenConfig.allows(context.getLevel().getLevel(), group);
    }

    @Override
    public PlacementModifierType<?> type() {
        return WorldgenPlacements.DIMENSION_FILTER.get();
    }
}

package top.nanianjinxiu.naturananianjinxiu.block.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.PlantType;
import top.nanianjinxiu.naturananianjinxiu.worldgen.tree.TreeSpecies;

public final class NaturaSaplingBlock extends SaplingBlock {
    private static final VoxelShape HANGING_SHAPE = box(2, 1, 2, 14, 16, 14);
    private final TreeSpecies species;

    public NaturaSaplingBlock(TreeSpecies species, Properties properties) {
        super(new AbstractTreeGrower() {
            @Override
            protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
                return species.featureKey();
            }
        }, properties);
        this.species = species;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos soil = species == TreeSpecies.BLOODWOOD ? pos.above() : pos.below();
        return species.supports(level.getBlockState(soil), level, soil, this);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (species != TreeSpecies.BLOODWOOD) {
            super.randomTick(state, level, pos, random);
        } else if (level.isAreaLoaded(pos, 1) && level.getMaxLocalRawBrightness(pos.below()) >= 9
                && random.nextInt(7) == 0) {
            advanceTree(level, pos, state, random);
        }
    }

    @Override
    public PlantType getPlantType(BlockGetter level, BlockPos pos) {
        return species.nether() ? PlantType.NETHER : super.getPlantType(level, pos);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return species == TreeSpecies.BLOODWOOD ? HANGING_SHAPE : super.getShape(state, level, pos, context);
    }
}

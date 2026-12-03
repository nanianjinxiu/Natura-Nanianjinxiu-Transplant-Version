package top.nanianjinxiu.naturananianjinxiu.block.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;
import top.nanianjinxiu.naturananianjinxiu.worldgen.plant.SaguaroGrowth;

public final class SaguaroBabyBlock extends Block implements IPlantable {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 1);
    private static final VoxelShape OUTLINE = box(5.2, 0, 5.2, 10.8, 8, 10.8);
    private static final VoxelShape COLLISION = box(5.2, 0, 5.2, 10.8, 10.8, 10.8);

    public SaguaroBabyBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return supported(context.getLevel(), context.getClickedPos()) ? defaultBlockState() : null;
    }

    private boolean supported(BlockGetter level, BlockPos pos) {
        BlockState soil = level.getBlockState(pos.below());
        return soil.is(this) || soil.is(Blocks.SAND) || soil.is(Blocks.RED_SAND);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (!supported(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof ItemEntity)) {
            entity.hurt(level.damageSources().cactus(), 1.0F);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt(200) == 0)) {
            if (state.getValue(AGE) == 0) {
                level.setBlock(pos, state.setValue(AGE, 1), UPDATE_ALL);
            } else {
                SaguaroGrowth.grow(level, pos, random);
            }
            ForgeHooks.onCropsGrowPost(level, pos, state);
        }
    }

    @Override
    public PlantType getPlantType(BlockGetter level, BlockPos pos) {
        return PlantType.DESERT;
    }

    @Override
    public BlockState getPlant(BlockGetter level, BlockPos pos) {
        return defaultBlockState();
    }
}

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
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;

public final class SaguaroBlock extends Block implements IPlantable {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    private static final VoxelShape BASE = box(2, 0, 2, 14, 14, 14);
    private static final VoxelShape TALL = box(2, 0, 2, 14, 16, 14);

    public SaguaroBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(NORTH, false).setValue(EAST, false)
                .setValue(SOUTH, false).setValue(WEST, false).setValue(UP, false).setValue(DOWN, false));
    }

    public static BooleanProperty property(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case UP -> UP;
            case DOWN -> DOWN;
        };
    }

    public BlockState connections(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos adjacentPos = pos.relative(direction);
            state = state.setValue(property(direction), connects(level.getBlockState(adjacentPos), level, adjacentPos));
        }
        return state;
    }

    private boolean connects(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(this) || !state.is(Blocks.BARRIER) && !state.is(Blocks.PUMPKIN)
                && !state.is(Blocks.CARVED_PUMPKIN) && !state.is(Blocks.JACK_O_LANTERN) && !state.is(Blocks.MELON)
                && state.isSolidRender(level, pos) && state.isCollisionShapeFullBlock(level, pos);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
        return below.is(this) || below.is(Blocks.SAND) || below.is(Blocks.RED_SAND)
                ? connections(defaultBlockState(), context.getLevel(), context.getClickedPos()) : null;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState adjacent, LevelAccessor level,
                                  BlockPos pos, BlockPos adjacentPos) {
        // 成株侧枝不能按“下方必须有沙子”判断，否则自然生成的枝条会掉落。
        return state.setValue(property(direction), connects(adjacent, level, adjacentPos));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // 光照线程也会查询形状，不能在这里读取世界并触发区块加载。
        return state.getValue(UP) ? TALL : BASE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BASE;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof ItemEntity)) {
            entity.hurt(level.damageSources().cactus(), 1.0F);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.isRaining() && level.isEmptyBlock(pos.above())
                && ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt(20) == 0)) {
            Direction direction = switch (random.nextInt(4)) {
                case 0 -> Direction.NORTH;
                case 1 -> Direction.EAST;
                case 2 -> Direction.SOUTH;
                default -> Direction.WEST;
            };
            BlockPos fruitPos = pos.relative(direction);
            if (level.isEmptyBlock(fruitPos)) {
                level.setBlock(fruitPos, PlantBlocks.SAGUARO_FRUIT.get().defaultBlockState()
                        .setValue(SaguaroFruitBlock.FACING, direction.getOpposite()), UPDATE_ALL);
            }
            ForgeHooks.onCropsGrowPost(level, pos, state);
        }
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState result = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            result = result.setValue(property(rotation.rotate(direction)), state.getValue(property(direction)));
        }
        return result;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState result = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            result = result.setValue(property(mirror.mirror(direction)), state.getValue(property(direction)));
        }
        return result;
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

package top.nanianjinxiu.naturananianjinxiu.block.berry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayer;

import java.util.function.Supplier;

public class BerryBushBlock extends Block implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    private static final VoxelShape SMALL_SHAPE = Block.box(4, 0, 4, 12, 8, 12);
    private static final VoxelShape MEDIUM_SHAPE = Block.box(2, 0, 2, 14, 12, 14);
    private static final int FULL_SIZE_AGE = 2;
    private static final int RIPE_AGE = 3;
    private static final int MAX_NATURAL_HEIGHT = 3;

    private final Supplier<? extends Item> fruit;
    private final boolean nether;

    public BerryBushBlock(Properties properties, Supplier<? extends Item> fruit, boolean nether) {
        super(properties);
        this.fruit = fruit;
        this.nether = nether;
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    public Item getFruit() {
        return fruit.get();
    }

    public boolean isNether() {
        return nether;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AGE)) {
            case 0 -> SMALL_SHAPE;
            case 1 -> MEDIUM_SHAPE;
            default -> Shapes.block();
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!nether && level.getRawBrightness(pos, 0) < 8) {
            return;
        }

        int growthChance = nether ? 75 : 20;
        if (!ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt(growthChance) == 0)) {
            return;
        }

        int age = state.getValue(AGE);
        boolean grew = age < RIPE_AGE && level.setBlock(pos, state.setValue(AGE, age + 1), UPDATE_ALL);
        if (age >= FULL_SIZE_AGE && random.nextInt(3) == 0 && canGrowUp(level, pos)) {
            grew |= level.setBlock(pos.above(), defaultBlockState(), UPDATE_ALL);
        }
        if (grew) {
            ForgeHooks.onCropsGrowPost(level, pos, state);
        }
    }

    private boolean canGrowUp(Level level, BlockPos pos) {
        BlockPos above = pos.above();
        if (level.isOutsideBuildHeight(above) || !level.isEmptyBlock(above)) {
            return false;
        }
        for (int depth = 1; depth < MAX_NATURAL_HEIGHT; depth++) {
            if (!level.getBlockState(pos.below(depth)).is(this)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return state.getValue(AGE) < RIPE_AGE;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int age = state.getValue(AGE);
        if (age < FULL_SIZE_AGE) {
            level.setBlock(pos, state.setValue(AGE, age + 1 + random.nextInt(2)), UPDATE_ALL);
        } else if (age < RIPE_AGE && random.nextInt(3) == 0 && level.isEmptyBlock(pos.above())) {
            level.setBlock(pos.above(), defaultBlockState(), UPDATE_ALL);
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(this);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        return harvest(state, level, pos, player)
                ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        harvest(state, level, pos, player);
    }

    private boolean harvest(BlockState state, Level level, BlockPos pos, Player player) {
        if (state.getValue(AGE) != RIPE_AGE) {
            return false;
        }
        if (!level.isClientSide && level.setBlock(pos, state.setValue(AGE, FULL_SIZE_AGE), UPDATE_ALL)) {
            ItemEntity drop = new ItemEntity(level, player.getX(), player.getY() - 1, player.getZ(),
                    new ItemStack(getFruit()));
            drop.setNoPickUpDelay();
            if (level.addFreshEntity(drop) && !(player instanceof FakePlayer)) {
                drop.playerTouch(player);
            }
        }
        return true;
    }
}


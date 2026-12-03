package top.nanianjinxiu.naturananianjinxiu.block.mushroom;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public class GlowshroomBlock extends BushBlock implements BonemealableBlock {
    public static final TagKey<Block> GROW_BLOCKS = TagKey.create(Registries.BLOCK,
            new ResourceLocation(NaturaNanianjinxiu.MODID, "glowshroom_grow_blocks"));
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 6, 11);
    private final GlowshroomBlocks.Color color;

    public GlowshroomBlock(Properties properties, GlowshroomBlocks.Color color) {
        super(properties);
        this.color = color;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return ground.isSolidRender(level, pos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState ground = level.getBlockState(below);
        return ground.is(GROW_BLOCKS) || ground.is(BlockTags.MUSHROOM_GROW_BLOCK)
                || level.getRawBrightness(pos, 0) < 13 && mayPlaceOn(ground, level, below);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(25) != 0) {
            return;
        }
        int remaining = 5;
        for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) {
            if (level.getBlockState(nearby).getBlock() instanceof GlowshroomBlock && --remaining == 0) {
                return;
            }
        }
        BlockPos origin = pos;
        BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2),
                random.nextInt(3) - 1);
        for (int attempt = 0; attempt < 4; attempt++) {
            if (level.isEmptyBlock(target) && state.canSurvive(level, target)) {
                origin = target;
            }
            target = origin.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2),
                    random.nextInt(3) - 1);
        }
        if (level.isEmptyBlock(target) && state.canSurvive(level, target)) {
            level.setBlock(target, state, UPDATE_ALL);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return random.nextFloat() < 0.4F;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        GlowshroomGrowth.grow(level, pos, state, color, random);
    }
}

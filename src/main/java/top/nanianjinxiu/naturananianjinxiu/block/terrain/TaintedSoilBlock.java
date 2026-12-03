package top.nanianjinxiu.naturananianjinxiu.block.terrain;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

public class TaintedSoilBlock extends Block {
    public enum Stage {
        SOIL, DRY, HEATED
    }

    private final Stage stage;

    public TaintedSoilBlock(Properties properties, Stage stage) {
        super(properties);
        this.stage = stage;
    }

    @Override
    public boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
        return stage == Stage.HEATED;
    }

    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction action, boolean simulate) {
        if (action != ToolActions.HOE_TILL || stage != Stage.SOIL) {
            return super.getToolModifiedState(state, context, action, simulate);
        }
        if (!context.getItemInHand().canPerformAction(action)
                || context.getClickedFace() == Direction.DOWN
                || !context.getLevel().isEmptyBlock(context.getClickedPos().above())) {
            return null;
        }
        return farmlandState(context.getLevel(), context.getClickedPos());
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (stage == Stage.SOIL) {
            return;
        }
        BlockState target = farmlandState(level, pos);
        if (!state.is(target.getBlock())) {
            level.setBlock(pos, target, UPDATE_ALL);
        }
    }

    private static BlockState farmlandState(LevelReader level, BlockPos pos) {
        if (hasLavaNearby(level, pos)) {
            return NetherTerrainBlocks.TAINTED_FARMLAND_HEATED.get().defaultBlockState();
        }
        return NetherTerrainBlocks.TAINTED_FARMLAND_DRY.get().defaultBlockState();
    }

    private static boolean hasLavaNearby(LevelReader level, BlockPos pos) {
        // 沿用原版耕地的水源检查范围，将流体条件替换为岩浆。
        for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (level.getFluidState(nearby).is(FluidTags.LAVA)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, IPlantable plant) {
        return plant.getPlantType(level, pos.above()) == PlantType.NETHER
                || super.canSustainPlant(state, level, pos, facing, plant);
    }

    @Override
    public boolean isFireSource(BlockState state, LevelReader level, BlockPos pos, Direction direction) {
        return true;
    }
}

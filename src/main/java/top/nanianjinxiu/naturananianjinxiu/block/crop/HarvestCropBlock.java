package top.nanianjinxiu.naturananianjinxiu.block.crop;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraftforge.common.PlantType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class HarvestCropBlock extends CropBlock {
    private final int matureAge;
    private final int regrowthAge;
    private final Supplier<? extends ItemLike> seed;
    private final Supplier<? extends ItemLike> produce;

    public HarvestCropBlock(Properties properties, int matureAge, int regrowthAge,
                            Supplier<? extends ItemLike> seed, Supplier<? extends ItemLike> produce) {
        super(properties);
        this.matureAge = matureAge;
        this.regrowthAge = regrowthAge;
        this.seed = seed;
        this.produce = produce;
    }

    @Override
    public int getMaxAge() {
        return matureAge;
    }

    @Override
    public PlantType getPlantType(BlockGetter level, BlockPos pos) {
        // 旧版继承 BlockBush，按 Plains 植物判定，可野生长在草方块和泥土上。
        return PlantType.PLAINS;
    }

    public boolean canPlantAt(LevelReader level, BlockPos pos) {
        // 手动播种需要耕地；种下后的存活和野生生成使用独立判定。
        return level.getBlockState(pos.below()).getBlock() instanceof FarmBlock;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return canPlantAt(context.getLevel(), context.getClickedPos())
                ? super.getStateForPlacement(context) : null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState soil = level.getBlockState(below);
        return (level.getRawBrightness(pos, 0) >= 8 || level.canSeeSky(pos))
                && (soil.getBlock() instanceof FarmBlock || soil.canSustainPlant(level, below, Direction.UP, this));
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seed.get();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!isMaxAge(state)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.setBlockAndUpdate(pos, getStateForAge(regrowthAge))) {
            popResource(level, pos, new ItemStack(produce.get()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

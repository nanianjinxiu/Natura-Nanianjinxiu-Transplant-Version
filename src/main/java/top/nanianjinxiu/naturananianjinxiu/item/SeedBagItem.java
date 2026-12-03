package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import top.nanianjinxiu.naturananianjinxiu.block.crop.HarvestCropBlock;

import java.util.function.Supplier;

public final class SeedBagItem extends Item {
    private final Supplier<? extends Block> crop;

    public SeedBagItem(Properties properties, Supplier<? extends Block> crop) {
        super(properties);
        this.crop = crop;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }

        Level level = context.getLevel();
        BlockPos center = context.getClickedPos().above();
        BlockState seedling = crop.get().defaultBlockState();
        boolean planted = false;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
            if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)
                    || !level.mayInteract(player, pos.below()) || !level.mayInteract(player, pos)
                    || !player.mayUseItemAt(pos, Direction.UP, context.getItemInHand())
                    || !level.isEmptyBlock(pos)
                    || seedling.getBlock() instanceof HarvestCropBlock harvestCrop && !harvestCrop.canPlantAt(level, pos)
                    || !seedling.canSurvive(level, pos)) {
                continue;
            }
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (level.setBlock(pos, seedling, Block.UPDATE_ALL)) {
                planted = true;
            }
        }

        if (!planted) {
            return InteractionResult.PASS;
        }
        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}

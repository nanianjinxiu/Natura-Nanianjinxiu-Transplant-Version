package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;
import top.nanianjinxiu.naturananianjinxiu.block.plant.PlantBlocks;

public final class SaguaroFruitItem extends Item implements IPlantable {
    public SaguaroFruitItem(Properties properties) {
        super(properties);
    }

    @Override
    public PlantType getPlantType(BlockGetter level, BlockPos pos) {
        // 旧版果实继承 ItemSeedFood，其种子接口返回 Crop；实际种植使用幼苗的 Desert 判定。
        return PlantType.CROP;
    }

    @Override
    public BlockState getPlant(BlockGetter level, BlockPos pos) {
        return PlantBlocks.SAGUARO_BABY.get().defaultBlockState();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos soilPos = context.getClickedPos();
        BlockPos plantPos = soilPos.above();
        ItemStack stack = context.getItemInHand();
        if (context.getClickedFace() != Direction.UP || player == null
                || !player.mayUseItemAt(soilPos, Direction.UP, stack)
                || !player.mayUseItemAt(plantPos, Direction.UP, stack)) {
            return InteractionResult.FAIL;
        }
        BlockState soil = level.getBlockState(soilPos);
        if (!soil.canSustainPlant(level, soilPos, Direction.UP, PlantBlocks.SAGUARO_BABY.get())
                || !level.isEmptyBlock(plantPos)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(plantPos, PlantBlocks.SAGUARO_BABY.get().defaultBlockState());
            // 旧版果实种植在创造模式下同样扣除一个。
            stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

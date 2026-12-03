package top.nanianjinxiu.naturananianjinxiu.block.nether;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class BlazeHopperBlockEntity extends HopperBlockEntity {
    public BlazeHopperBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        // Minecraft uses this accessor to save the entity ID and select its ticker.
        return NetherUtilityBlockEntities.BLAZE_HOPPER.get();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }
}

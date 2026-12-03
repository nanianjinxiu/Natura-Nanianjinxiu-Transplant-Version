package top.nanianjinxiu.naturananianjinxiu.block.terrain;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;

public final class TopiaryGrassBlock extends Block {
    public TopiaryGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos,
                                   Direction side, IPlantable plant) {
        return plant.getPlantType(level, pos.relative(side)) == PlantType.PLAINS
                || super.canSustainPlant(state, level, pos, side, plant);
    }
}

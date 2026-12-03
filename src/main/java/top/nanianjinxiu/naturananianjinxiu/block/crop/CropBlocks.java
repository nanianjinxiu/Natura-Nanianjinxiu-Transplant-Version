package top.nanianjinxiu.naturananianjinxiu.block.crop;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;
import top.nanianjinxiu.naturananianjinxiu.item.CropItems;

public final class CropBlocks {
    public static RegistryObject<HarvestCropBlock> COTTON;
    public static RegistryObject<HarvestCropBlock> BARLEY;

    public static void register() {
        COTTON = ModBlocks.BLOCKS.registerNoItem("cotton_crop",
                () -> new HarvestCropBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT),
                        4, 2, () -> CropItems.COTTON_SEEDS.get(), () -> CropItems.COTTON.get()));
        BARLEY = ModBlocks.BLOCKS.registerNoItem("barley_crop",
                () -> new HarvestCropBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT),
                        3, 1, () -> CropItems.BARLEY_SEEDS.get(), () -> CropItems.BARLEY.get()));
    }
}

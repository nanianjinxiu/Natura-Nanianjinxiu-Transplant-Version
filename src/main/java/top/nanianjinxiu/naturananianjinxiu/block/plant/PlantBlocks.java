package top.nanianjinxiu.naturananianjinxiu.block.plant;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import slimeknights.mantle.registration.object.ItemObject;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;

public final class PlantBlocks {
    public static ItemObject<SaguaroBlock> SAGUARO;
    public static ItemObject<SaguaroBabyBlock> SAGUARO_BABY;
    public static ItemObject<SaguaroFruitBlock> SAGUARO_FRUIT;
    public static ItemObject<BluebellsBlock> BLUEBELLS;
    public static ItemObject<ThornVineBlock> THORN_VINE;

    private PlantBlocks() {
    }

    public static void register() {
        SAGUARO = ModBlocks.BLOCKS.register("saguaro", () -> new SaguaroBlock(cactus().randomTicks()),
                block -> new BlockItem(block, new Item.Properties()));
        SAGUARO_BABY = ModBlocks.BLOCKS.register("saguaro_baby", () -> new SaguaroBabyBlock(cactus().randomTicks()),
                block -> new BlockItem(block, new Item.Properties()));
        SAGUARO_FRUIT = ModBlocks.BLOCKS.register("saguaro_fruit", () -> new SaguaroFruitBlock(cactus()),
                block -> new BlockItem(block, new Item.Properties()));
        BLUEBELLS = ModBlocks.BLOCKS.register("bluebells_flower",
                () -> new BluebellsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                        .noCollission().instabreak().sound(SoundType.GRASS)),
                block -> new BlockItem(block, new Item.Properties()));
        THORN_VINE = ModBlocks.BLOCKS.register("nether_thorn_vine",
                () -> new ThornVineBlock(BlockBehaviour.Properties.copy(Blocks.VINE).strength(1.0F)),
                block -> new BlockItem(block, new Item.Properties()));
    }

    private static BlockBehaviour.Properties cactus() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.3F).sound(SoundType.WOOL)
                .noOcclusion().isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false);
    }
}

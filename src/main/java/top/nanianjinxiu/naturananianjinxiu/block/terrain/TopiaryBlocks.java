package top.nanianjinxiu.naturananianjinxiu.block.terrain;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import slimeknights.mantle.registration.object.BuildingBlockObject;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;
import java.util.List;

public final class TopiaryBlocks {
    public static BuildingBlockObject GRASS;
    public static BuildingBlockObject BLUEGRASS;
    public static BuildingBlockObject AUTUMNAL;

    public static void register() {
        GRASS = grass("topiary_grass");
        BLUEGRASS = grass("bluegrass");
        AUTUMNAL = grass("autumnal_grass");
    }

    private static BuildingBlockObject grass(String name) {
        return ModBlocks.BLOCKS.registerBuilding(name,
                () -> new TopiaryGrassBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GRASS)
                        .strength(0.6F).sound(SoundType.GRASS)),
                block -> new BlockItem(block, new Item.Properties()));
    }

    public static List<BuildingBlockObject> all() {
        return List.of(GRASS, BLUEGRASS, AUTUMNAL);
    }
}

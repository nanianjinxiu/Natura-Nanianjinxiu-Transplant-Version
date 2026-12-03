package top.nanianjinxiu.naturananianjinxiu.block.terrain;

import java.util.List;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import slimeknights.mantle.registration.object.ItemObject;

import static top.nanianjinxiu.naturananianjinxiu.block.ModBlocks.BLOCKS;

public final class NetherTerrainBlocks {
    public static ItemObject<HeatSandBlock> HEAT_SAND;
    public static ItemObject<TaintedSoilBlock> TAINTED_SOIL;
    public static ItemObject<TaintedSoilBlock> TAINTED_FARMLAND_DRY;
    public static ItemObject<TaintedSoilBlock> TAINTED_FARMLAND_HEATED;
    public static ItemObject<NetherGlassBlock> SOUL_GLASS;
    public static ItemObject<NetherGlassBlock> HEAT_GLASS;

    private NetherTerrainBlocks() {
    }

    public static void register() {
        HEAT_SAND = BLOCKS.register("heat_sand",
                () -> new HeatSandBlock(BlockBehaviour.Properties.copy(Blocks.SAND).strength(3.0F)),
                block -> new BlockItem(block, new Item.Properties()));
        TAINTED_SOIL = soil("tainted_soil", TaintedSoilBlock.Stage.SOIL);
        TAINTED_FARMLAND_DRY = soil("tainted_farmland_dry", TaintedSoilBlock.Stage.DRY);
        TAINTED_FARMLAND_HEATED = soil("tainted_farmland_heated", TaintedSoilBlock.Stage.HEATED);
        SOUL_GLASS = glass("soul_glass", true);
        HEAT_GLASS = glass("heat_glass", false);
    }

    private static ItemObject<TaintedSoilBlock> soil(String name, TaintedSoilBlock.Stage stage) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.copy(Blocks.DIRT).strength(2.2F, 25.0F);
        if (stage != TaintedSoilBlock.Stage.SOIL) {
            properties.randomTicks();
        }
        return BLOCKS.register(name,
                () -> new TaintedSoilBlock(properties, stage),
                block -> new BlockItem(block, new Item.Properties()));
    }

    private static ItemObject<NetherGlassBlock> glass(String name, boolean soul) {
        return BLOCKS.register(name,
                () -> new NetherGlassBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).strength(1.0F, 3000.0F), soul),
                block -> new BlockItem(block, new Item.Properties()));
    }

    public static List<ItemObject<? extends Block>> all() {
        return List.of(HEAT_SAND, TAINTED_SOIL, TAINTED_FARMLAND_DRY, TAINTED_FARMLAND_HEATED, SOUL_GLASS, HEAT_GLASS);
    }
}

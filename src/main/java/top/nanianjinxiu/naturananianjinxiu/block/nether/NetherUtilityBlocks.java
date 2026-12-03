package top.nanianjinxiu.naturananianjinxiu.block.nether;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import slimeknights.mantle.registration.object.ItemObject;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;

public final class NetherUtilityBlocks {
    public static ItemObject<NetherrackFurnaceBlock> NETHERRACK_FURNACE;
    public static ItemObject<BlazeHopperBlock> BLAZE_HOPPER;
    public static ItemObject<ButtonBlock> NETHER_BUTTON;
    public static ItemObject<LeverBlock> NETHER_LEVER;
    public static ItemObject<PressurePlateBlock> NETHER_PRESSURE_PLATE;

    public static void register() {
        NETHERRACK_FURNACE = ModBlocks.BLOCKS.register("netherrack_furnace",
                () -> new NetherrackFurnaceBlock(BlockBehaviour.Properties.copy(Blocks.FURNACE)
                        .mapColor(Blocks.NETHERRACK.defaultMapColor())),
                block -> new BlockItem(block, new Item.Properties()));
        BLAZE_HOPPER = ModBlocks.BLOCKS.register("blaze_hopper",
                () -> new BlazeHopperBlock(BlockBehaviour.Properties.copy(Blocks.HOPPER)),
                block -> new BlockItem(block, new Item.Properties()));
        NETHER_BUTTON = ModBlocks.BLOCKS.register("nether_button",
                () -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BUTTON)
                        .strength(0.5F).sound(SoundType.WOOD), BlockSetType.STONE, 20, false),
                block -> new BlockItem(block, new Item.Properties()));
        NETHER_LEVER = ModBlocks.BLOCKS.register("nether_lever",
                () -> new LeverBlock(BlockBehaviour.Properties.copy(Blocks.LEVER)
                        .strength(0.5F).sound(SoundType.WOOD)),
                block -> new BlockItem(block, new Item.Properties()));
        NETHER_PRESSURE_PLATE = ModBlocks.BLOCKS.register("nether_pressure_plate",
                () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.MOBS,
                        BlockBehaviour.Properties.copy(Blocks.STONE_PRESSURE_PLATE).strength(0.5F), BlockSetType.STONE),
                block -> new BlockItem(block, new Item.Properties()));
    }
}

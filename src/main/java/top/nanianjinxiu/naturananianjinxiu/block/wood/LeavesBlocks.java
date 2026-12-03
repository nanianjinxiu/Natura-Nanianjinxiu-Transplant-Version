package top.nanianjinxiu.naturananianjinxiu.block.wood;

import java.util.List;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import slimeknights.mantle.registration.object.ItemObject;

import static top.nanianjinxiu.naturananianjinxiu.block.ModBlocks.BLOCKS;

public final class LeavesBlocks {
    public static ItemObject<LeavesBlock> MAPLE;
    public static ItemObject<LeavesBlock> SILVERBELL;
    public static ItemObject<LeavesBlock> AMARANTH;
    public static ItemObject<LeavesBlock> TIGER;
    public static ItemObject<LeavesBlock> WILLOW;
    public static ItemObject<LeavesBlock> EUCALYPTUS;
    public static ItemObject<LeavesBlock> HOPSEED;
    public static ItemObject<LeavesBlock> SAKURA;
    public static ItemObject<LeavesBlock> REDWOOD;
    public static ItemObject<LeavesBlock> GHOSTWOOD;
    public static ItemObject<LeavesBlock> BLOODWOOD;
    public static ItemObject<LeavesBlock> FUSEWOOD;
    public static ItemObject<LeavesBlock> DARKWOOD;
    public static ItemObject<LeavesBlock> DARKWOOD_FLOWERING;
    public static ItemObject<LeavesBlock> DARKWOOD_FRUIT;

    public static void register() {
        MAPLE = leaves("maple");
        SILVERBELL = leaves("silverbell");
        AMARANTH = leaves("amaranth");
        TIGER = leaves("tiger");
        WILLOW = leaves("willow");
        EUCALYPTUS = leaves("eucalyptus");
        HOPSEED = leaves("hopseed");
        SAKURA = leaves("sakura");
        REDWOOD = leaves("redwood");
        GHOSTWOOD = leaves("ghostwood");
        BLOODWOOD = leaves("bloodwood");
        FUSEWOOD = leaves("fusewood");
        DARKWOOD = leaves("darkwood");
        DARKWOOD_FLOWERING = leaves("darkwood_flowering");
        DARKWOOD_FRUIT = leaves("darkwood_fruit");
    }

    //注册用的工厂方法
    private static ItemObject<LeavesBlock> leaves(String name) {
        return BLOCKS.register(name + "_leaves",
                () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)),
                block -> new BlockItem(block, new Item.Properties()));
    }

    //一个返回所有树叶的列表的方法
    public static List<ItemObject<LeavesBlock>> all() {
        return List.of(MAPLE, SILVERBELL, AMARANTH, TIGER, WILLOW, EUCALYPTUS,
                HOPSEED, SAKURA, REDWOOD, GHOSTWOOD, BLOODWOOD, FUSEWOOD,
                DARKWOOD, DARKWOOD_FLOWERING, DARKWOOD_FRUIT);
    }
}

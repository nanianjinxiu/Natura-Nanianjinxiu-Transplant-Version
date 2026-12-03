package top.nanianjinxiu.naturananianjinxiu.block.berry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import slimeknights.mantle.registration.object.ItemObject;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;
import top.nanianjinxiu.naturananianjinxiu.item.BerryItems;

import java.util.List;
import java.util.function.Supplier;

public final class BerryBlocks {
    public static ItemObject<BerryBushBlock> RASPBERRY;
    public static ItemObject<BerryBushBlock> BLUEBERRY;
    public static ItemObject<BerryBushBlock> BLACKBERRY;
    public static ItemObject<BerryBushBlock> MALOBERRY;
    public static ItemObject<BerryBushBlock> BLIGHTBERRY;
    public static ItemObject<BerryBushBlock> DUSKBERRY;
    public static ItemObject<BerryBushBlock> SKYBERRY;
    public static ItemObject<BerryBushBlock> STINGBERRY;

    public static void register() {
        RASPBERRY = bush("raspberry", () -> BerryItems.RASPBERRY.get(), false);
        BLUEBERRY = bush("blueberry", () -> BerryItems.BLUEBERRY.get(), false);
        BLACKBERRY = bush("blackberry", () -> BerryItems.BLACKBERRY.get(), false);
        MALOBERRY = bush("maloberry", () -> BerryItems.MALOBERRY.get(), false);
        BLIGHTBERRY = bush("blightberry", () -> BerryItems.BLIGHTBERRY.get(), true);
        DUSKBERRY = bush("duskberry", () -> BerryItems.DUSKBERRY.get(), true);
        SKYBERRY = bush("skyberry", () -> BerryItems.SKYBERRY.get(), true);
        STINGBERRY = bush("stingberry", () -> BerryItems.STINGBERRY.get(), true);
    }

    public static List<ItemObject<BerryBushBlock>> all() {
        return List.of(RASPBERRY, BLUEBERRY, BLACKBERRY, MALOBERRY,
                BLIGHTBERRY, DUSKBERRY, SKYBERRY, STINGBERRY);
    }

    // nether 区分主世界和地狱灌木的生长规则。
    private static ItemObject<BerryBushBlock> bush(String fruitName, Supplier<? extends Item> fruit, boolean nether) {
        String name = (nether ? "nether_berrybush_" : "overworld_berrybush_") + fruitName;
        return ModBlocks.BLOCKS.register(name,
                () -> new BerryBushBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                        .strength(0.3F).sound(SoundType.GRASS).randomTicks().noOcclusion()
                        .isSuffocating((state, level, pos) -> false)
                        .isViewBlocking((state, level, pos) -> false), fruit, nether),
                block -> new BlockItem(block, new Item.Properties()));
    }
}

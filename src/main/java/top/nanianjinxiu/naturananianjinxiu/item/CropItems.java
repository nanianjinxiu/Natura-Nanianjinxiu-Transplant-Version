package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.block.crop.CropBlocks;

public final class CropItems {
    public static RegistryObject<Item> COTTON;
    public static RegistryObject<Item> BARLEY;
    public static RegistryObject<Item> COTTON_SEEDS;
    public static RegistryObject<Item> BARLEY_SEEDS;
    public static RegistryObject<Item> WHEAT_SEED_BAG;
    public static RegistryObject<Item> BARLEY_SEED_BAG;
    public static RegistryObject<Item> COTTON_SEED_BAG;
    public static RegistryObject<Item> POTATOES_SEED_BAG;
    public static RegistryObject<Item> CARROTS_SEED_BAG;
    public static RegistryObject<Item> NETHER_WART_SEED_BAG;
    public static RegistryObject<Item> BONEMEAL_BAG;

    public static void register() {
        COTTON = ModItems.ITEMS.register("cotton", () -> new Item(new Item.Properties()));
        BARLEY = ModItems.ITEMS.register("barley", () -> new Item(new Item.Properties()));
        COTTON_SEEDS = ModItems.ITEMS.register("cotton_seeds",
                () -> new ItemNameBlockItem(CropBlocks.COTTON.get(), new Item.Properties()));
        BARLEY_SEEDS = ModItems.ITEMS.register("barley_seeds",
                () -> new ItemNameBlockItem(CropBlocks.BARLEY.get(), new Item.Properties()));
        WHEAT_SEED_BAG = ModItems.ITEMS.register("wheat_seed_bag",
                () -> new SeedBagItem(new Item.Properties(), () -> Blocks.WHEAT));
        BARLEY_SEED_BAG = ModItems.ITEMS.register("barley_seed_bag",
                () -> new SeedBagItem(new Item.Properties(), CropBlocks.BARLEY));
        COTTON_SEED_BAG = ModItems.ITEMS.register("cotton_seed_bag",
                () -> new SeedBagItem(new Item.Properties(), CropBlocks.COTTON));
        POTATOES_SEED_BAG = ModItems.ITEMS.register("potatoes_seed_bag",
                () -> new SeedBagItem(new Item.Properties(), () -> Blocks.POTATOES));
        CARROTS_SEED_BAG = ModItems.ITEMS.register("carrots_seed_bag",
                () -> new SeedBagItem(new Item.Properties(), () -> Blocks.CARROTS));
        NETHER_WART_SEED_BAG = ModItems.ITEMS.register("nether_wart_seed_bag",
                () -> new SeedBagItem(new Item.Properties(), () -> Blocks.NETHER_WART));
        BONEMEAL_BAG = ModItems.ITEMS.register("bonemeal_bag",
                () -> new BoneMealBagItem(new Item.Properties()));
    }
}

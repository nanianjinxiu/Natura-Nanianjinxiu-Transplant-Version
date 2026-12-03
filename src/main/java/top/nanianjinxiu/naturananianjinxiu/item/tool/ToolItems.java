package top.nanianjinxiu.naturananianjinxiu.item.tool;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.block.wood.WoodBlocks;
import top.nanianjinxiu.naturananianjinxiu.item.ModItems;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ToolItems {
    private static final List<RegistryObject<Item>> TOOLS = new ArrayList<>();
    private static final List<RegistryObject<Item>> BOWS = new ArrayList<>();

    public static RegistryObject<Item> FLINT_AND_BLAZE;

    private ToolItems() {
    }

    public static void register() {
        Tier bloodwood = TierSortingRegistry.registerTier(
                new ForgeTier(2, 350, 7.0F, 3.0F, 24, BlockTags.NEEDS_IRON_TOOL,
                        () -> Ingredient.of(WoodBlocks.BLOODWOOD.get())),
                new ResourceLocation(NaturaNanianjinxiu.MODID, "bloodwood"), List.of(Tiers.IRON), List.of(Tiers.DIAMOND));
        suite("ghostwood", Tiers.WOOD, 6.0F, -3.2F, 384);
        suite("bloodwood", bloodwood, 3.0F, -3.0F, 1501);
        suite("darkwood", Tiers.STONE, 8.0F, -3.2F, 162);
        suite("fusewood", Tiers.IRON, 8.0F, -3.1F, 28);
        suite("netherquartz", Tiers.STONE, 8.0F, -3.2F, 0);
        FLINT_AND_BLAZE = add("flint_and_blaze", () -> new FlintAndSteelItem(new Item.Properties().durability(64)));
    }

    private static void suite(String material, Tier tier, float axeDamage, float axeSpeed, int bowDurability) {
        add(material + "_sword", () -> new SwordItem(tier, 3, -2.4F, new Item.Properties()));
        add(material + "_pickaxe", () -> new PickaxeItem(tier, 1, -2.8F, new Item.Properties()));
        add(material + "_shovel", () -> new ShovelItem(tier, 1.5F, -3.0F, new Item.Properties()));
        add(material + "_axe", () -> new AxeItem(tier, axeDamage, axeSpeed, new Item.Properties()));
        add(material + "_kama", () -> new KamaItem(tier));
        if (bowDurability > 0) {
            BOWS.add(add(material + "_bow", () -> new BowItem(new Item.Properties().durability(bowDurability))));
        }
    }

    private static RegistryObject<Item> add(String name, Supplier<Item> factory) {
        RegistryObject<Item> item = ModItems.ITEMS.register(name, factory);
        TOOLS.add(item);
        return item;
    }

    public static List<RegistryObject<Item>> all() {
        return List.copyOf(TOOLS);
    }

    public static List<RegistryObject<Item>> bows() {
        return List.copyOf(BOWS);
    }
}

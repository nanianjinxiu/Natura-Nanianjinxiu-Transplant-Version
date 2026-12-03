package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

public final class MaterialItems {
    public static RegistryObject<Item> BARLEY_FLOUR;
    public static RegistryObject<Item> WHEAT_FLOUR;
    public static RegistryObject<Item> SULFUR_POWDER;
    public static RegistryObject<Item> GHOSTWOOD_FLETCHING;
    public static RegistryObject<Item> IMP_LEATHER;
    public static RegistryObject<Item> FLAME_STRING;
    public static RegistryObject<Item> GHOSTWOOD_STICK;
    public static RegistryObject<Item> DARKWOOD_STICK;
    public static RegistryObject<Item> FUSEWOOD_STICK;
    public static RegistryObject<Item> BLOODWOOD_STICK;

    public static void register() {
        BARLEY_FLOUR = material("barley_flour");
        WHEAT_FLOUR = material("wheat_flour");
        SULFUR_POWDER = material("sulfur_powder");
        GHOSTWOOD_FLETCHING = material("ghostwood_fletching");
        IMP_LEATHER = material("imp_leather");
        FLAME_STRING = material("flame_string");
        GHOSTWOOD_STICK = material("ghostwood_stick");
        DARKWOOD_STICK = material("darkwood_stick");
        FUSEWOOD_STICK = material("fusewood_stick");
        BLOODWOOD_STICK = material("bloodwood_stick");
    }

    private static RegistryObject<Item> material(String name) {
        return ModItems.ITEMS.register(name, () -> new Item(new Item.Properties()));
    }
}

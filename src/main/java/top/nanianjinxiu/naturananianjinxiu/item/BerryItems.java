package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

public final class BerryItems {
    public static RegistryObject<Item> RASPBERRY;
    public static RegistryObject<Item> BLUEBERRY;
    public static RegistryObject<Item> BLACKBERRY;
    public static RegistryObject<Item> MALOBERRY;
    public static RegistryObject<Item> BLIGHTBERRY;
    public static RegistryObject<Item> DUSKBERRY;
    public static RegistryObject<Item> SKYBERRY;
    public static RegistryObject<Item> STINGBERRY;
    public static RegistryObject<Item> BERRY_MEDLEY;

    public static void register() {
        RASPBERRY = berry("raspberry");
        BLUEBERRY = berry("blueberry");
        BLACKBERRY = berry("blackberry");
        MALOBERRY = berry("maloberry");
        BLIGHTBERRY = berry("blightberry");
        DUSKBERRY = berry("duskberry");
        SKYBERRY = berry("skyberry");
        STINGBERRY = berry("stingberry");
        BERRY_MEDLEY = ModItems.ITEMS.register("berry_medley", () -> new BowlFoodItem(new Item.Properties()
                .stacksTo(32).food(new FoodProperties.Builder().nutrition(5).saturationMod(1.4F).build())));
    }

    //注册为浆果
    private static RegistryObject<Item> berry(String name) {
        return ModItems.ITEMS.register(name, () -> new Item(new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(1).saturationMod(0.4F).build())));
    }
}

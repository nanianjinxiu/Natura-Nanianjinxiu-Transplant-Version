package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

public final class PlantItems {
    public static RegistryObject<Item> SAGUARO_FRUIT;

    private PlantItems() {
    }

    public static void register() {
        SAGUARO_FRUIT = ModItems.ITEMS.register("saguaro_fruit_item", () -> new SaguaroFruitItem(
                new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationMod(0.3F).build())));
    }
}

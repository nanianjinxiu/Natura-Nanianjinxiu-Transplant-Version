package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

public final class NetherFoodItems {
    public static RegistryObject<Item> GLOWSHROOM_STEW;
    public static RegistryObject<Item> POTASH_APPLE;
    public static RegistryObject<Item> IMP_MEAT_RAW;
    public static RegistryObject<Item> IMP_MEAT_COOKED;
    public static RegistryObject<Item> CACTUS_JUICE;

    public static void register() {
        CACTUS_JUICE = ModItems.ITEMS.register("cactus_juice", () -> new CactusJuiceItem(new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(1).saturationMod(0.1F).build())));
        IMP_MEAT_RAW = ModItems.ITEMS.register("impmeat_raw", () -> new Item(new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(3).saturationMod(0.2F)
                        .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 160), 1.0F)
                        .effect(() -> new MobEffectInstance(MobEffects.POISON, 100), 1.0F).build())));
        IMP_MEAT_COOKED = ModItems.ITEMS.register("impmeat_cooked", () -> new Item(new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(8).saturationMod(0.6F)
                        .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 300), 1.0F)
                        .effect(() -> new MobEffectInstance(MobEffects.POISON, 100), 1.0F).build())));
        GLOWSHROOM_STEW = ModItems.ITEMS.register("glowshroom_stew", () -> new BowlFoodItem(
                new Item.Properties().stacksTo(1).food(new FoodProperties.Builder()
                        .nutrition(6).saturationMod(0.6F).alwaysEat()
                        .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 1125), 1.0F)
                        .effect(() -> new MobEffectInstance(MobEffects.POISON, 400), 1.0F)
                        .effect(() -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 200), 1.0F)
                        .build())));
        POTASH_APPLE = ModItems.ITEMS.register("potash_apple", () -> new Item(
                new Item.Properties().food(new FoodProperties.Builder()
                        .nutrition(4).saturationMod(0.4F).alwaysEat()
                        .effect(() -> new MobEffectInstance(MobEffects.POISON, 50), 1.0F)
                        .build())));
    }
}

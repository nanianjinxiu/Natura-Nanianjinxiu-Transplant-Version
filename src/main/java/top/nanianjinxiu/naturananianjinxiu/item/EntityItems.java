package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.entity.ModEntities;

public final class EntityItems {
    public static RegistryObject<ForgeSpawnEggItem> IMP_SPAWN_EGG;
    public static RegistryObject<ForgeSpawnEggItem> HEATSCAR_SPIDER_SPAWN_EGG;
    public static RegistryObject<ForgeSpawnEggItem> BABY_HEATSCAR_SPIDER_SPAWN_EGG;

    private EntityItems() {
    }

    public static void register() {
        IMP_SPAWN_EGG = ModItems.ITEMS.register("imp_spawn_egg",
                () -> new ForgeSpawnEggItem(ModEntities.IMP, 15898421, 3022608, new Item.Properties()));
        HEATSCAR_SPIDER_SPAWN_EGG = ModItems.ITEMS.register("heatscarspider_spawn_egg",
                () -> new ForgeSpawnEggItem(ModEntities.HEATSCAR_SPIDER, 15093008, 5747133, new Item.Properties()));
        BABY_HEATSCAR_SPIDER_SPAWN_EGG = ModItems.ITEMS.register("babyheatscarspider_spawn_egg",
                () -> new ForgeSpawnEggItem(ModEntities.BABY_HEATSCAR_SPIDER, 15093008, 5747133, new Item.Properties()));
    }
}

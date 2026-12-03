package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.item.tool.ToolItems;
import top.nanianjinxiu.naturananianjinxiu.item.armor.ArmorItems;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, NaturaNanianjinxiu.MODID);

    public static void register(IEventBus modEventBus) {
        BerryItems.register();
        CropItems.register();
        PlantItems.register();
        MaterialItems.register();
        NetherFoodItems.register();
        EntityItems.register();
        ArmorItems.register();
        ToolItems.register();
        ITEMS.register(modEventBus);
    }
}

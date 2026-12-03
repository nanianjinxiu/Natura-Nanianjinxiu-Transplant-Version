package top.nanianjinxiu.naturananianjinxiu.item.armor;

import java.util.List;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.item.ModItems;

public final class ArmorItems {
    public static RegistryObject<ImpArmorItem> IMP_HELMET;
    public static RegistryObject<ImpArmorItem> IMP_CHESTPLATE;
    public static RegistryObject<ImpArmorItem> IMP_LEGGINGS;
    public static RegistryObject<ImpArmorItem> IMP_BOOTS;

    private ArmorItems() {
    }

    public static void register() {
        IMP_HELMET = ModItems.ITEMS.register("imp_armor_helmet", () -> new ImpArmorItem(ArmorItem.Type.HELMET));
        IMP_CHESTPLATE = ModItems.ITEMS.register("imp_armor_chestplate", () -> new ImpArmorItem(ArmorItem.Type.CHESTPLATE));
        IMP_LEGGINGS = ModItems.ITEMS.register("imp_armor_leggings", () -> new ImpArmorItem(ArmorItem.Type.LEGGINGS));
        IMP_BOOTS = ModItems.ITEMS.register("imp_armor_boots", () -> new ImpArmorItem(ArmorItem.Type.BOOTS));
    }

    public static List<RegistryObject<ImpArmorItem>> all() {
        return List.of(IMP_HELMET, IMP_CHESTPLATE, IMP_LEGGINGS, IMP_BOOTS);
    }
}

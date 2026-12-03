package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class CactusJuiceItem extends Item {
    public CactusJuiceItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 12;
    }
}

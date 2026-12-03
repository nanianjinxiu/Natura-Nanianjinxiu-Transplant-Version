package top.nanianjinxiu.naturananianjinxiu.item.armor;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

public final class ImpArmorItem extends ArmorItem {
    public ImpArmorItem(Type type) {
        super(ImpArmorMaterial.INSTANCE, type, new Properties());
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        stack.enchant(switch (getType()) {
            case HELMET -> Enchantments.ALL_DAMAGE_PROTECTION;
            case CHESTPLATE -> Enchantments.BLAST_PROTECTION;
            case LEGGINGS -> Enchantments.PROJECTILE_PROTECTION;
            case BOOTS -> Enchantments.FALL_PROTECTION;
        }, 1);
        stack.enchant(Enchantments.FIRE_PROTECTION, 1);
        return stack;
    }
}

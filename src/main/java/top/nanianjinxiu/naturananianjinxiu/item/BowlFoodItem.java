package top.nanianjinxiu.naturananianjinxiu.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class BowlFoodItem extends Item {
    public BowlFoodItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        ItemStack remaining = super.finishUsingItem(stack, level, consumer);
        if (consumer instanceof Player player && player.getAbilities().instabuild) {
            return remaining;
        }
        ItemStack bowl = new ItemStack(Items.BOWL);
        if (remaining.isEmpty()) {
            return bowl;
        }
        if (!level.isClientSide) {
            if (consumer instanceof Player player) {
                player.getInventory().placeItemBackInInventory(bowl);
            } else {
                consumer.spawnAtLocation(bowl);
            }
        }
        return remaining;
    }
}

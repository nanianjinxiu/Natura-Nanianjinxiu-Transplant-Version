package top.nanianjinxiu.naturananianjinxiu.block.plant;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class ThornVineBlock extends VineBlock {
    public ThornVineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // 旧版每次碰撞重新使用同一随机种子，保留其实际判定；掉落物和恶魂免疫。
        Random random = new Random(2 ^ 16 + 2 ^ 8 + (4 * 3 * 271));
        if (!(entity instanceof ItemEntity) && !(entity instanceof Ghast) && random.nextInt(30) == 0) {
            entity.hurt(random.nextBoolean() ? level.damageSources().cactus() : level.damageSources().lava(), 1.0F);
        }
    }
}

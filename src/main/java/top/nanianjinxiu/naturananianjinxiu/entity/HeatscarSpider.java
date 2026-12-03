package top.nanianjinxiu.naturananianjinxiu.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import top.nanianjinxiu.naturananianjinxiu.config.EntityConfig;

public class HeatscarSpider extends AbstractHeatscarSpider {
    private boolean split;

    public HeatscarSpider(EntityType<? extends HeatscarSpider> type, Level level) {
        super(type, level);
        xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes().add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.45000001788139343D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    public void remove(RemovalReason reason) {
        // 对应旧版 setDead：死亡、自然消失都会分裂；卸载区块和跨维度转移不分裂。
        if (!split && !isRemoved() && reason.shouldDestroy() && level() instanceof ServerLevel server) {
            split = true;
            int minimum = EntityConfig.BABY_HEATSCAR_MINIMUM.get();
            int maximum = Math.max(minimum, EntityConfig.BABY_HEATSCAR_MAXIMUM.get());
            int count = random.nextInt(maximum - minimum + 1) + minimum;
            for (int i = 0; i < count; i++) {
                double xOffset = random.nextDouble() * 2.0D;
                double zOffset = random.nextDouble() * 2.0D;
                BabyHeatscarSpider child = ModEntities.BABY_HEATSCAR_SPIDER.get().create(server);
                if (child != null) {
                    child.moveTo(getX() + xOffset, getY() + 0.5D, getZ() + zOffset,
                            random.nextFloat() * 360.0F, 0.0F);
                    // 旧版直接 new 后加入世界，不执行自然生成时的骑手、药水随机初始化。
                    server.addFreshEntity(child);
                }
            }
        }
        super.remove(reason);
    }
}

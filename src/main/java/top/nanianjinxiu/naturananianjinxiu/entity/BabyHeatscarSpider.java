package top.nanianjinxiu.naturananianjinxiu.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class BabyHeatscarSpider extends AbstractHeatscarSpider {
    public BabyHeatscarSpider(EntityType<? extends BabyHeatscarSpider> type, Level level) {
        super(type, level);
    }
    // 旧版幼体是独立实体，使用普通蜘蛛属性，不会长大，也不会再次分裂。
}

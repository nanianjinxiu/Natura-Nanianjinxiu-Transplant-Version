package top.nanianjinxiu.naturananianjinxiu.event;

import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import top.nanianjinxiu.naturananianjinxiu.entity.AbstractHeatscarSpider;
import top.nanianjinxiu.naturananianjinxiu.entity.HeatscarSpider;
import top.nanianjinxiu.naturananianjinxiu.entity.Imp;
import top.nanianjinxiu.naturananianjinxiu.entity.ModEntities;

public final class EntityEvents {
    private EntityEvents() {
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.IMP.get(), Imp.createAttributes().build());
        event.put(ModEntities.HEATSCAR_SPIDER.get(), HeatscarSpider.createAttributes().build());
        event.put(ModEntities.BABY_HEATSCAR_SPIDER.get(), Spider.createAttributes().build());
    }

    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.IMP.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Imp::checkImpSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.HEATSCAR_SPIDER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractHeatscarSpider::checkHeatscarSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.BABY_HEATSCAR_SPIDER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractHeatscarSpider::checkHeatscarSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}

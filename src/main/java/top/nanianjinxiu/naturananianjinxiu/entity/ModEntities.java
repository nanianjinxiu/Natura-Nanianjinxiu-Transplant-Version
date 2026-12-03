package top.nanianjinxiu.naturananianjinxiu.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NaturaNanianjinxiu.MODID);

    public static final RegistryObject<EntityType<Imp>> IMP = ENTITIES.register("imp",
            () -> EntityType.Builder.of(Imp::new, MobCategory.CREATURE)
                    // 1.20.1 客户端用 3 tick 补间位置，沿用旧版的 5 tick 同步会产生停顿。
                    .sized(0.9F, 0.9F).fireImmune().clientTrackingRange(2).updateInterval(3)
                    .build(NaturaNanianjinxiu.MODID + ":imp"));
    // 始终保留注册 ID，避免修改配置后存档实体丢失；生成和创造栏由旧版开关控制。
    public static final RegistryObject<EntityType<HeatscarSpider>> HEATSCAR_SPIDER = ENTITIES.register("heatscarspider",
            () -> EntityType.Builder.of(HeatscarSpider::new, MobCategory.MONSTER)
                    .sized(2.7F, 1.9F).fireImmune().clientTrackingRange(2).updateInterval(5)
                    .build(NaturaNanianjinxiu.MODID + ":heatscarspider"));
    public static final RegistryObject<EntityType<BabyHeatscarSpider>> BABY_HEATSCAR_SPIDER = ENTITIES.register("babyheatscarspider",
            () -> EntityType.Builder.of(BabyHeatscarSpider::new, MobCategory.MONSTER)
                    .sized(1.2F, 0.8F).fireImmune().clientTrackingRange(2).updateInterval(5)
                    .build(NaturaNanianjinxiu.MODID + ":babyheatscarspider"));

    private ModEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }
}

package top.nanianjinxiu.naturananianjinxiu.client.entity;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import top.nanianjinxiu.naturananianjinxiu.entity.ModEntities;

public final class NaturaEntityRenderers {
    private NaturaEntityRenderers() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(NaturaEntityRenderers::registerLayers);
        modEventBus.addListener(NaturaEntityRenderers::registerRenderers);
    }

    private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ImpModel.LAYER, ImpModel::createBodyLayer);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.IMP.get(), ImpRenderer::new);
        event.registerEntityRenderer(ModEntities.HEATSCAR_SPIDER.get(),
                context -> new HeatscarSpiderRenderer<>(context, 2.0F));
        event.registerEntityRenderer(ModEntities.BABY_HEATSCAR_SPIDER.get(),
                context -> new HeatscarSpiderRenderer<>(context, 0.85F));
    }
}

package top.nanianjinxiu.naturananianjinxiu.event;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.common.MinecraftForge;
import top.nanianjinxiu.naturananianjinxiu.config.WorldgenConfig;
import top.nanianjinxiu.naturananianjinxiu.worldgen.WorldgenPlacements;
import top.nanianjinxiu.naturananianjinxiu.worldgen.retrogen.WorldgenRetrogen;
import top.nanianjinxiu.naturananianjinxiu.client.entity.NaturaEntityRenderers;
import top.nanianjinxiu.naturananianjinxiu.client.TopiaryColors;
import top.nanianjinxiu.naturananianjinxiu.client.LegacyTooltips;
import top.nanianjinxiu.naturananianjinxiu.config.EntityConfig;
import top.nanianjinxiu.naturananianjinxiu.entity.ModEntities;
import top.nanianjinxiu.naturananianjinxiu.worldgen.NetherMobSpawns;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.nether.NetherUtilityBlockEntities;
import top.nanianjinxiu.naturananianjinxiu.item.ModItems;
import top.nanianjinxiu.naturananianjinxiu.tab.ModTabs;
import top.nanianjinxiu.naturananianjinxiu.worldgen.tree.TreeFeatures;
import top.nanianjinxiu.naturananianjinxiu.worldgen.cloud.CloudFeatures;
import top.nanianjinxiu.naturananianjinxiu.worldgen.plant.PlantFeatures;

public final class ModEvents {
    private ModEvents() {
    }

    public static void register(IEventBus modEventBus) {
        EntityConfig.register();
        WorldgenConfig.register();
        WorldgenPlacements.register(modEventBus);
        MinecraftForge.EVENT_BUS.addListener(WorldgenRetrogen::chunkLoaded);
        MinecraftForge.EVENT_BUS.addListener(WorldgenRetrogen::chunkUnloaded);
        MinecraftForge.EVENT_BUS.addListener(WorldgenRetrogen::serverTick);
        MinecraftForge.EVENT_BUS.addListener(WorldgenRetrogen::serverStopped);
        ModEntities.register(modEventBus);
        NetherMobSpawns.SERIALIZERS.register(modEventBus);
        modEventBus.addListener(EntityEvents::registerAttributes);
        modEventBus.addListener(EntityEvents::registerSpawnPlacements);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> NaturaEntityRenderers.register(modEventBus));
        ModBlocks.register(modEventBus);
        TreeFeatures.register(modEventBus);
        CloudFeatures.register(modEventBus);
        PlantFeatures.register(modEventBus);
        ModItems.register(modEventBus);
        NetherUtilityBlockEntities.register(modEventBus);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            TopiaryColors.register(modEventBus);
            MinecraftForge.EVENT_BUS.addListener(LegacyTooltips::addTooltip);
        });
        ModTabs.TABS.register(modEventBus);
    }
}

package top.nanianjinxiu.naturananianjinxiu.worldgen.cloud;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class CloudFeatures {
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, NaturaNanianjinxiu.MODID);

    private CloudFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register("natura_cloud", NaturaCloudFeature::new);
        FEATURES.register(modEventBus);
    }
}

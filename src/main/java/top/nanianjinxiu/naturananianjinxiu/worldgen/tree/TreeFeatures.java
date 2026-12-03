package top.nanianjinxiu.naturananianjinxiu.worldgen.tree;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class TreeFeatures {
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, NaturaNanianjinxiu.MODID);

    public static void register(IEventBus modEventBus) {
        FEATURES.register("natura_tree", NaturaTreeFeature::new);
        FEATURES.register(modEventBus);
    }
}

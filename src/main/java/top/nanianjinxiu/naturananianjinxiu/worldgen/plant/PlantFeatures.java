package top.nanianjinxiu.naturananianjinxiu.worldgen.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class PlantFeatures {
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, NaturaNanianjinxiu.MODID);

    private PlantFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register("berry_patch", BerryPatchFeature::new);
        FEATURES.register("plant_patch", PlantPatchFeature::new);
        FEATURES.register("giant_glowshrooms", GiantGlowshroomFeature::new);
        FEATURES.register("saguaro", SaguaroFeature::new);
        FEATURES.register("thorn_vines", ThornVineFeature::new);
        FEATURES.register(modEventBus);
    }

    static boolean canWrite(WorldGenLevel level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && level.ensureCanWrite(pos);
    }
}

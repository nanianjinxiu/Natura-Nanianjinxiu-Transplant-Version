package top.nanianjinxiu.naturananianjinxiu.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class WorldgenPlacements {
    private static final DeferredRegister<PlacementModifierType<?>> TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, NaturaNanianjinxiu.MODID);
    public static final RegistryObject<PlacementModifierType<DimensionFilter>> DIMENSION_FILTER =
            TYPES.register("dimension_filter", () -> () -> DimensionFilter.CODEC);

    private WorldgenPlacements() {
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
    }
}

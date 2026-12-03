package top.nanianjinxiu.naturananianjinxiu.block.nether;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class NetherUtilityBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, NaturaNanianjinxiu.MODID);

    public static final RegistryObject<BlockEntityType<NetherrackFurnaceBlockEntity>> NETHERRACK_FURNACE =
            TYPES.register("netherrack_furnace", () -> BlockEntityType.Builder.of(
                    NetherrackFurnaceBlockEntity::new, NetherUtilityBlocks.NETHERRACK_FURNACE.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlazeHopperBlockEntity>> BLAZE_HOPPER =
            TYPES.register("blaze_hopper", () -> BlockEntityType.Builder.of(
                    BlazeHopperBlockEntity::new, NetherUtilityBlocks.BLAZE_HOPPER.get()).build(null));

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
    }
}

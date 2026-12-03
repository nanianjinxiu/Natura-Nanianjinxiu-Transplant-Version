package top.nanianjinxiu.naturananianjinxiu.block.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DetectorRailBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.registration.object.ItemObject;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;

import java.util.List;
import java.util.function.Supplier;

public final class BlazeRailBlocks {
    private static final float MAX_SPEED = 0.65F;

    public static final ItemObject<RailBlock> RAIL = register("blaze_rail",
            () -> new RailBlock(railProperties()) {
                @Override
                public float getRailMaxSpeed(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
                    return MAX_SPEED;
                }
            });
    public static final ItemObject<PoweredRailBlock> GOLDEN = register("blaze_rail_golden",
            () -> new BlazePoweredRail(false));
    public static final ItemObject<PoweredRailBlock> ACTIVATOR = register("blaze_rail_activator",
            () -> new BlazePoweredRail(true));
    public static final ItemObject<DetectorRailBlock> DETECTOR = register("blaze_rail_detector",
            () -> new DetectorRailBlock(railProperties()) {
                @Override
                public float getRailMaxSpeed(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
                    return MAX_SPEED;
                }
            });
    public static final List<ItemObject<? extends BaseRailBlock>> RAILS = List.of(RAIL, GOLDEN, ACTIVATOR, DETECTOR);

    private BlazeRailBlocks() {
    }

    public static void register() {
        // Initialize the deferred entries before ModBlocks attaches the register to the mod bus.
    }

    private static <B extends BaseRailBlock> ItemObject<B> register(String name, Supplier<B> factory) {
        return ModBlocks.BLOCKS.register(name, factory, block -> new BlockItem(block, new Item.Properties()));
    }

    private static BlockBehaviour.Properties railProperties() {
        return BlockBehaviour.Properties.copy(Blocks.RAIL).strength(0.7F).sound(SoundType.METAL);
    }

    private static final class BlazePoweredRail extends PoweredRailBlock {
        private BlazePoweredRail(boolean activator) {
            super(railProperties(), activator);
        }

        @Override
        public float getRailMaxSpeed(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
            return MAX_SPEED;
        }
    }
}

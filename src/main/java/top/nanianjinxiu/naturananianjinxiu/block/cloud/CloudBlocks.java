package top.nanianjinxiu.naturananianjinxiu.block.cloud;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import slimeknights.mantle.registration.object.ItemObject;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;

import java.util.List;

public final class CloudBlocks {
    public static final ItemObject<CloudBlock> WHITE = cloud("white_cloud", false);
    public static final ItemObject<CloudBlock> DARK = cloud("dark_cloud", false);
    public static final ItemObject<CloudBlock> ASH = cloud("ash_cloud", false);
    public static final ItemObject<CloudBlock> SULFUR = cloud("sulfur_cloud", true);
    public static final List<ItemObject<CloudBlock>> ALL = List.of(WHITE, DARK, ASH, SULFUR);

    private CloudBlocks() {
    }

    public static void register() {
        // Initialize the cloud registrations before attaching the deferred register.
    }

    private static ItemObject<CloudBlock> cloud(String name, boolean sulfur) {
        return ModBlocks.BLOCKS.register(name,
                () -> new CloudBlock(BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.WOOL)
                        .noOcclusion().dynamicShape(), sulfur),
                block -> new BlockItem(block, new Item.Properties()));
    }
}

package top.nanianjinxiu.naturananianjinxiu.block.wood;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import slimeknights.mantle.registration.object.ItemObject;
import top.nanianjinxiu.naturananianjinxiu.block.ModBlocks;
import top.nanianjinxiu.naturananianjinxiu.worldgen.tree.TreeSpecies;

public final class SaplingBlocks {
    private static final Map<TreeSpecies, ItemObject<NaturaSaplingBlock>> SAPLINGS = new EnumMap<>(TreeSpecies.class);

    public static void register() {
        for (TreeSpecies species : TreeSpecies.values()) {
            SAPLINGS.put(species, ModBlocks.BLOCKS.register(species.getSerializedName() + "_sapling",
                    () -> new NaturaSaplingBlock(species, BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)),
                    block -> new BlockItem(block, new Item.Properties())));
        }
    }

    public static ItemObject<NaturaSaplingBlock> get(TreeSpecies species) {
        return SAPLINGS.get(species);
    }

    public static List<ItemObject<NaturaSaplingBlock>> all() {
        return List.copyOf(SAPLINGS.values());
    }
}

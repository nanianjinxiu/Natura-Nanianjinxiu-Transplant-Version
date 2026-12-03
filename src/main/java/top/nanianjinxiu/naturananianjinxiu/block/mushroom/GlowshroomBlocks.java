package top.nanianjinxiu.naturananianjinxiu.block.mushroom;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.registration.object.ItemObject;

import static top.nanianjinxiu.naturananianjinxiu.block.ModBlocks.BLOCKS;

public final class GlowshroomBlocks {
    public enum Color {
        GREEN, BLUE, PURPLE;

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static ItemObject<GlowshroomBlock> GREEN;
    public static ItemObject<GlowshroomBlock> BLUE;
    public static ItemObject<GlowshroomBlock> PURPLE;
    private static final Map<Color, Map<GlowshroomPart, ItemObject<LargeGlowshroomBlock>>> LARGE = new EnumMap<>(Color.class);

    private GlowshroomBlocks() {
    }

    public static void register() {
        GREEN = small(Color.GREEN);
        BLUE = small(Color.BLUE);
        PURPLE = small(Color.PURPLE);
        registerLarge(Color.GREEN, GREEN);
        registerLarge(Color.BLUE, BLUE);
        registerLarge(Color.PURPLE, PURPLE);
    }

    private static ItemObject<GlowshroomBlock> small(Color color) {
        return BLOCKS.register("nether_glowshroom_" + color.id(),
                () -> new GlowshroomBlock(BlockBehaviour.Properties.copy(Blocks.BROWN_MUSHROOM)
                        .lightLevel(state -> 9), color),
                block -> new BlockItem(block, new Item.Properties()));
    }

    private static void registerLarge(Color color, ItemObject<GlowshroomBlock> small) {
        Map<GlowshroomPart, ItemObject<LargeGlowshroomBlock>> parts = new EnumMap<>(GlowshroomPart.class);
        for (GlowshroomPart part : GlowshroomPart.values()) {
            parts.put(part, BLOCKS.register(color.id() + "_glowshroom_" + part.id(),
                    () -> new LargeGlowshroomBlock(BlockBehaviour.Properties.copy(Blocks.BROWN_MUSHROOM_BLOCK)
                            .noCollission().strength(0.0F).sound(SoundType.STONE)
                            .isSuffocating((state, level, pos) -> false)
                            .isViewBlocking((state, level, pos) -> false)
                            .lightLevel(state -> 9), color, small),
                    block -> new BlockItem(block, new Item.Properties())));
        }
        LARGE.put(color, parts);
    }

    public static List<ItemObject<GlowshroomBlock>> smallBlocks() {
        return List.of(GREEN, BLUE, PURPLE);
    }

    public static BlockState largeState(Color color, GlowshroomPart part) {
        return LARGE.get(color).get(part).get().defaultBlockState();
    }
}

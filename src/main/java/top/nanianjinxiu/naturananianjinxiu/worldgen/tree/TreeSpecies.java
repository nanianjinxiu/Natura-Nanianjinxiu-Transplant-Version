package top.nanianjinxiu.naturananianjinxiu.worldgen.tree;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraftforge.common.IPlantable;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.block.terrain.TaintedSoilBlock;
import top.nanianjinxiu.naturananianjinxiu.block.wood.LeavesBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.wood.WoodBlocks;

public enum TreeSpecies implements StringRepresentable {
    MAPLE(() -> WoodBlocks.MAPLE.getLog(), () -> LeavesBlocks.MAPLE.get(), 4, 2),
    SILVERBELL(() -> WoodBlocks.SILVERBELL.getLog(), () -> LeavesBlocks.SILVERBELL.get(), 4, 2),
    AMARANTH(() -> WoodBlocks.AMARANTH.getLog(), () -> LeavesBlocks.AMARANTH.get(), 9, 8),
    TIGER(() -> WoodBlocks.TIGER.getLog(), () -> LeavesBlocks.TIGER.get(), 6, 4),
    WILLOW(() -> WoodBlocks.WILLOW.getLog(), () -> LeavesBlocks.WILLOW.get(), 4, 5),
    EUCALYPTUS(() -> WoodBlocks.EUCALYPTUS.getLog(), () -> LeavesBlocks.EUCALYPTUS.get(), 6, 3),
    HOPSEED(() -> WoodBlocks.HOPSEED.getLog(), () -> LeavesBlocks.HOPSEED.get(), 2, 3),
    SAKURA(() -> WoodBlocks.SAKURA.getLog(), () -> LeavesBlocks.SAKURA.get(), 5, 12),
    GHOSTWOOD(() -> WoodBlocks.GHOSTWOOD.getLog(), () -> LeavesBlocks.GHOSTWOOD.get(), 5, 12),
    BLOODWOOD(() -> WoodBlocks.BLOODWOOD.getLog(), () -> LeavesBlocks.BLOODWOOD.get(), 8, 8),
    FUSEWOOD(() -> WoodBlocks.FUSEWOOD.getLog(), () -> LeavesBlocks.FUSEWOOD.get(), 3, 3),
    DARKWOOD(() -> WoodBlocks.DARKWOOD.getLog(), () -> LeavesBlocks.DARKWOOD.get(), 3, 3);

    private final Supplier<? extends Block> log;
    private final Supplier<? extends Block> leaves;
    final int minHeight;
    final int heightRange;

    TreeSpecies(Supplier<? extends Block> log, Supplier<? extends Block> leaves, int minHeight, int heightRange) {
        this.log = log;
        this.leaves = leaves;
        this.minHeight = minHeight;
        this.heightRange = heightRange;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ResourceKey<ConfiguredFeature<?, ?>> featureKey() {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE,
                new ResourceLocation(NaturaNanianjinxiu.MODID, getSerializedName() + "_tree"));
    }

    public boolean nether() {
        return switch (this) {
            case GHOSTWOOD, BLOODWOOD, FUSEWOOD, DARKWOOD -> true;
            default -> false;
        };
    }

    public boolean supports(BlockState support, BlockGetter level, BlockPos pos, IPlantable sapling) {
        Direction face = this == BLOODWOOD ? Direction.DOWN : Direction.UP;
        if (nether()) {
            return support.is(Blocks.NETHERRACK) || support.is(Blocks.SOUL_SAND)
                    || support.getBlock() instanceof TaintedSoilBlock
                    || support.canSustainPlant(level, pos, face, sapling);
        }
        return support.is(BlockTags.DIRT) || (this == WILLOW && support.is(Blocks.SAND))
                || support.canSustainPlant(level, pos, face, sapling);
    }

    BlockState log() {
        return log.get().defaultBlockState();
    }

    BlockState leaves() {
        return leaves.get().defaultBlockState();
    }
}

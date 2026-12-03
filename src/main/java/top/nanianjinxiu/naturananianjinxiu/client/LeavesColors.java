package top.nanianjinxiu.naturananianjinxiu.client;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.block.wood.LeavesBlocks;

@Mod.EventBusSubscriber(modid = NaturaNanianjinxiu.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LeavesColors {
    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> 13391640, LeavesBlocks.MAPLE.get());
        event.register((state, level, pos, tint) -> level == null || pos == null
                ? 10079569 : BiomeColors.getAverageFoliageColor(level, pos) + 0x222222,
                LeavesBlocks.AMARANTH.get());
        BlockColor foliage = (state, level, pos, tint) -> level == null || pos == null
                ? 7842607 : BiomeColors.getAverageFoliageColor(level, pos);
        event.register(foliage, LeavesBlocks.EUCALYPTUS.get(), LeavesBlocks.HOPSEED.get(),
                LeavesBlocks.REDWOOD.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> 13391640, LeavesBlocks.MAPLE.get());
        event.register((stack, tint) -> 10079569, LeavesBlocks.AMARANTH.get());
        event.register((stack, tint) -> 7842607, LeavesBlocks.EUCALYPTUS.get(),
                LeavesBlocks.HOPSEED.get(), LeavesBlocks.REDWOOD.get());
    }
}

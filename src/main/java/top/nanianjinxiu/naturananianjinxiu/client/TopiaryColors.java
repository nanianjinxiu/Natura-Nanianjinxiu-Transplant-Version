package top.nanianjinxiu.naturananianjinxiu.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.ColorResolver;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import top.nanianjinxiu.naturananianjinxiu.block.terrain.TopiaryBlocks;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class TopiaryColors {
    private static volatile int[][] palettes = {new int[65536], new int[65536]};
    // 固定 resolver 实例，避免每次渲染创建一个新的生物群系颜色缓存。
    private static final ColorResolver[] RESOLVERS = {
            (biome, x, z) -> color(0, Mth.clamp(biome.getBaseTemperature(), 0.0F, 1.0F),
                    Mth.clamp(biome.getModifiedClimateSettings().downfall(), 0.0F, 1.0F)),
            (biome, x, z) -> color(1, Mth.clamp(biome.getBaseTemperature(), 0.0F, 1.0F),
                    Mth.clamp(biome.getModifiedClimateSettings().downfall(), 0.0F, 1.0F))
    };

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(TopiaryColors::registerColorResolvers);
        modEventBus.addListener(TopiaryColors::registerBlockColors);
        modEventBus.addListener(TopiaryColors::registerItemColors);
        modEventBus.addListener(TopiaryColors::registerReloadListener);
    }

    private static void registerColorResolvers(RegisterColorHandlersEvent.ColorResolvers event) {
        // ClientLevel 只为已注册的解析器创建染色缓存，必须注册渲染时使用的同一实例。
        for (ColorResolver resolver : RESOLVERS) {
            event.register(resolver);
        }
    }

    private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, index) -> level == null || pos == null
                        ? GrassColor.get(0.5D, 1.0D) : BiomeColors.getAverageGrassColor(level, pos),
                TopiaryBlocks.GRASS.get(), TopiaryBlocks.GRASS.getSlab(), TopiaryBlocks.GRASS.getStairs());
        for (int index = 0; index < 2; index++) {
            int palette = index;
            var grass = index == 0 ? TopiaryBlocks.BLUEGRASS : TopiaryBlocks.AUTUMNAL;
            event.register((state, level, pos, tint) -> level == null || pos == null ? staticColor(palette)
                            : level.getBlockTint(pos, RESOLVERS[palette]),
                    grass.get(), grass.getSlab(), grass.getStairs());
        }
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> GrassColor.get(0.5D, 1.0D),
                TopiaryBlocks.GRASS.get(), TopiaryBlocks.GRASS.getSlab(), TopiaryBlocks.GRASS.getStairs());
        event.register((stack, index) -> staticColor(0),
                TopiaryBlocks.BLUEGRASS.get(), TopiaryBlocks.BLUEGRASS.getSlab(), TopiaryBlocks.BLUEGRASS.getStairs());
        event.register((stack, index) -> staticColor(1),
                TopiaryBlocks.AUTUMNAL.get(), TopiaryBlocks.AUTUMNAL.getSlab(), TopiaryBlocks.AUTUMNAL.getStairs());
    }

    private static int staticColor(int palette) {
        return palette == 0 ? color(0, 0.5D, 0.5D) : color(1, 1.0D, 1.0D);
    }

    private static int color(int palette, double temperature, double humidity) {
        int x = (int) ((1.0D - temperature) * 255.0D);
        int y = (int) ((1.0D - humidity * temperature) * 255.0D);
        return palettes[palette][y << 8 | x];
    }

    private static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SimplePreparableReloadListener<int[][]>() {
            @Override
            protected int[][] prepare(ResourceManager manager, ProfilerFiller profiler) {
                int[][] loaded = new int[2][65536];
                String[] names = {"bluegrasscolor", "orangegrasscolor"};
                try {
                    for (int i = 0; i < names.length; i++) {
                        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(NaturaNanianjinxiu.MODID,
                                "textures/colormap/" + names[i] + ".png");
                        try (var stream = manager.getResourceOrThrow(id).open(); NativeImage image = NativeImage.read(stream)) {
                            if (image.getWidth() != 256 || image.getHeight() != 256) {
                                throw new IOException("Expected a 256x256 grass color map: " + id);
                            }
                            for (int y = 0; y < 256; y++) {
                                for (int x = 0; x < 256; x++) {
                                    int pixel = image.getPixelRGBA(x, y);
                                    loaded[i][y << 8 | x] = (pixel & 255) << 16 | pixel & 65280 | pixel >>> 16 & 255;
                                }
                            }
                        }
                    }
                    return loaded;
                } catch (IOException exception) {
                    LogUtils.getLogger().error("Could not load Natura grass color maps", exception);
                    return palettes;
                }
            }

            @Override
            protected void apply(int[][] loaded, ResourceManager manager, ProfilerFiller profiler) {
                palettes = loaded;
                if (Minecraft.getInstance().level != null) {
                    Minecraft.getInstance().level.clearTintCaches();
                }
            }
        });
    }
}

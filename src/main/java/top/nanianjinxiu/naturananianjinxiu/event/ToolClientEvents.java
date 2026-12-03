package top.nanianjinxiu.naturananianjinxiu.event;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.item.tool.ToolItems;

@Mod.EventBusSubscriber(modid = NaturaNanianjinxiu.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ToolClientEvents {
    private ToolClientEvents() {
    }

    @SubscribeEvent
    public static void registerBowProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ToolItems.bows().forEach(entry -> {
            ItemProperties.register(entry.get(), new ResourceLocation("pulling"), (stack, level, entity, seed) ->
                    entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            ItemProperties.register(entry.get(), new ResourceLocation("pull"), (stack, level, entity, seed) ->
                    entity != null && entity.getUseItem() == stack
                            ? (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F : 0.0F);
        }));
    }
}

package top.nanianjinxiu.naturananianjinxiu.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.registries.ForgeRegistries;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class LegacyTooltips {
    private LegacyTooltips() {
    }

    public static void addTooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !NaturaNanianjinxiu.MODID.equals(id.getNamespace())) {
            return;
        }
        String key = stack.getDescriptionId() + ".tooltip";
        if (I18n.exists(key)) {
            var lines = I18n.get(key).lines()
                    .map(line -> Component.literal(line).withStyle(ChatFormatting.GRAY)).toList();
            event.getToolTip().addAll(Math.min(1, event.getToolTip().size()), lines);
        }
    }
}

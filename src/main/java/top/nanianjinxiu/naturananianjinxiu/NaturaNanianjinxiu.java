package top.nanianjinxiu.naturananianjinxiu;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import top.nanianjinxiu.naturananianjinxiu.event.ModEvents;

@Mod(NaturaNanianjinxiu.MODID)
public class NaturaNanianjinxiu
{
    public static final String MODID = "naturananianjinxiu";

    public NaturaNanianjinxiu(FMLJavaModLoadingContext context) {
        ModEvents.register(context.getModEventBus());
    }
}


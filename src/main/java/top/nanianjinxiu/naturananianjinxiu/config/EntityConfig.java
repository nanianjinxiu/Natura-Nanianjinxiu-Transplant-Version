package top.nanianjinxiu.naturananianjinxiu.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class EntityConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLE_HEATSCAR_SPIDER;
    public static final ForgeConfigSpec.IntValue BABY_HEATSCAR_MINIMUM;
    public static final ForgeConfigSpec.IntValue BABY_HEATSCAR_MAXIMUM;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("entities");
        ENABLE_HEATSCAR_SPIDER = builder.comment("旧版默认关闭。开启后，两种灼疤蜘蛛在下界自然生成，并显示刷怪蛋。")
                .worldRestart().define("enableHeatscarSpider", false);
        BABY_HEATSCAR_MINIMUM = builder.comment("大蜘蛛移除时分裂的幼体最少数量，旧版默认 2。")
                .defineInRange("babyHeatscarMinimum", 2, 0, Integer.MAX_VALUE - 1);
        BABY_HEATSCAR_MAXIMUM = builder.comment("幼体最多数量，旧版默认 4；小于最少数量时按最少数量处理。")
                .defineInRange("babyHeatscarMaximum", 4, 0, Integer.MAX_VALUE - 1);
        builder.pop();
        SPEC = builder.build();
    }

    private EntityConfig() {
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC,
                NaturaNanianjinxiu.MODID + "-entities.toml");
    }
}

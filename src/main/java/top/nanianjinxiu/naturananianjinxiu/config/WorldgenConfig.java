package top.nanianjinxiu.naturananianjinxiu.config;

import java.util.List;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;

public final class WorldgenConfig {
    public enum Group implements StringRepresentable {
        OVERWORLD, NETHER, WHITE_CLOUD, DARK_CLOUD, ASH_CLOUD, SULFUR_CLOUD;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public int mask() {
            return 1 << ordinal();
        }
    }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue DO_RETROGEN;
    public static final ForgeConfigSpec.IntValue RETROGEN_CHUNKS_PER_TICK;
    public static final ForgeConfigSpec.BooleanValue GENERATE_WHITE_CLOUDS;
    public static final ForgeConfigSpec.BooleanValue GENERATE_DARK_CLOUDS;
    public static final ForgeConfigSpec.BooleanValue GENERATE_ASH_CLOUDS;
    public static final ForgeConfigSpec.BooleanValue GENERATE_SULFUR_CLOUDS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DIMENSION_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> OVERWORLD_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> NETHER_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> WHITE_CLOUD_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DARK_CLOUD_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ASH_CLOUD_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> SULFUR_CLOUD_BLACKLIST;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("retrogen");
        DO_RETROGEN = builder.comment("旧区块补生成。旧版默认 false；开启后仅处理已加载的旧区块。",
                        "会在已探索区域补入本模组植被、云和土壤，每类每区块只处理一次。更改后重新进入存档。")
                .worldRestart().define("doRetrogen", false);
        RETROGEN_CHUNKS_PER_TICK = builder.comment("每个服务端 tick 最多处理几个旧区块。")
                .defineInRange("chunksPerTick", 1, 1, 16);
        builder.pop().push("clouds");
        GENERATE_WHITE_CLOUDS = cloudGeneration(builder, "generateWhiteClouds", "白云");
        GENERATE_DARK_CLOUDS = cloudGeneration(builder, "generateDarkClouds", "乌云");
        GENERATE_ASH_CLOUDS = cloudGeneration(builder, "generateAshClouds", "灰烬云");
        GENERATE_SULFUR_CLOUDS = cloudGeneration(builder, "generateSulfurClouds", "硫磺云");
        builder.pop().push("blacklists");
        DIMENSION_BLACKLIST = blacklist(builder, "dimensionBlacklist", "禁止本模组全部方块自然生成及补生成的维度。");
        OVERWORLD_BLACKLIST = blacklist(builder, "overworldWorldGenBlacklist", "主世界树木、浆果、作物、蓝铃花和仙人掌。");
        NETHER_BLACKLIST = blacklist(builder, "netherWorldGenBlacklist", "下界树木、浆果、蘑菇、荆棘藤、腐沙和热沙。");
        WHITE_CLOUD_BLACKLIST = blacklist(builder, "cloudBlacklist", "白云。");
        DARK_CLOUD_BLACKLIST = blacklist(builder, "darkCloudBlacklist", "乌云。");
        ASH_CLOUD_BLACKLIST = blacklist(builder, "ashBlacklist", "灰烬云。");
        SULFUR_CLOUD_BLACKLIST = blacklist(builder, "sulfurCloudBlacklist", "硫磺云。");
        builder.pop();
        SPEC = builder.build();
    }

    private WorldgenConfig() {
    }

    private static ForgeConfigSpec.BooleanValue cloudGeneration(
            ForgeConfigSpec.Builder builder, String name, String cloud) {
        return builder.comment("启用" + cloud + "自然生成，默认关闭。也控制旧区块补生成。",
                        "更改后重新进入存档；已生成的云不会移除。")
                .worldRestart().define(name, false);
    }

    private static ForgeConfigSpec.ConfigValue<List<? extends String>> blacklist(
            ForgeConfigSpec.Builder builder, String name, String description) {
        return builder.comment(description, "填写维度 ID，例如 [\"minecraft:the_nether\"]；空列表不限制。",
                        "只影响世界生成，不限制玩家种植。更改后重新进入存档。")
                .worldRestart().defineListAllowEmpty(List.of(name), List.<String>of(),
                        value -> value instanceof String id && id.contains(":") && ResourceLocation.tryParse(id) != null);
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC,
                NaturaNanianjinxiu.MODID + "-worldgen.toml");
    }

    public static boolean allows(Level level, Group group) {
        boolean enabled = switch (group) {
            case OVERWORLD, NETHER -> true;
            case WHITE_CLOUD -> GENERATE_WHITE_CLOUDS.get();
            case DARK_CLOUD -> GENERATE_DARK_CLOUDS.get();
            case ASH_CLOUD -> GENERATE_ASH_CLOUDS.get();
            case SULFUR_CLOUD -> GENERATE_SULFUR_CLOUDS.get();
        };
        if (!enabled) {
            return false;
        }
        String dimension = level.dimension().location().toString();
        if (DIMENSION_BLACKLIST.get().contains(dimension)) {
            return false;
        }
        var blacklist = switch (group) {
            case OVERWORLD -> OVERWORLD_BLACKLIST;
            case NETHER -> NETHER_BLACKLIST;
            case WHITE_CLOUD -> WHITE_CLOUD_BLACKLIST;
            case DARK_CLOUD -> DARK_CLOUD_BLACKLIST;
            case ASH_CLOUD -> ASH_CLOUD_BLACKLIST;
            case SULFUR_CLOUD -> SULFUR_CLOUD_BLACKLIST;
        };
        return !blacklist.get().contains(dimension);
    }

    public static int allowedMask(Level level) {
        int mask = 0;
        for (Group group : Group.values()) {
            if (allows(level, group)) {
                mask |= group.mask();
            }
        }
        return mask;
    }
}

package top.nanianjinxiu.naturananianjinxiu.block.wood;

import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import slimeknights.mantle.registration.object.WoodBlockObject;
import static top.nanianjinxiu.naturananianjinxiu.block.ModBlocks.BLOCKS;

public final class WoodBlocks {
    // 接收用
    public static WoodBlockObject MAPLE;
    public static WoodBlockObject SILVERBELL;
    public static WoodBlockObject AMARANTH;
    public static WoodBlockObject TIGER;
    public static WoodBlockObject WILLOW;
    public static WoodBlockObject EUCALYPTUS;
    public static WoodBlockObject HOPSEED;
    public static WoodBlockObject SAKURA;
    public static WoodBlockObject GHOSTWOOD;
    public static WoodBlockObject BLOODWOOD;
    public static WoodBlockObject FUSEWOOD;
    public static WoodBlockObject DARKWOOD;

    // 注册用
    public static void register() {
        MAPLE = registerOverworldWood("maple");
        SILVERBELL = registerOverworldWood("silverbell");
        AMARANTH = registerOverworldWood("amaranth");
        TIGER = registerOverworldWood("tiger");
        WILLOW = registerOverworldWood("willow");
        EUCALYPTUS = registerOverworldWood("eucalyptus");
        HOPSEED = registerOverworldWood("hopseed");
        SAKURA = registerOverworldWood("sakura");
        GHOSTWOOD = registerNetherWood("ghostwood");
        BLOODWOOD = registerNetherWood("bloodwood");
        FUSEWOOD = registerNetherWood("fusewood");
        DARKWOOD = registerNetherWood("darkwood");
    }

    private static WoodBlockObject registerOverworldWood(String name) {
        return BLOCKS.registerWood(name, variant -> variant == WoodBlockObject.WoodVariant.PLANKS
                ? BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
                : BlockBehaviour.Properties.copy(Blocks.OAK_LOG).strength(1.5F, 3.0F), true);
    }

    private static WoodBlockObject registerNetherWood(String name) {
        return BLOCKS.registerWood(name, variant -> {
            if (variant == WoodBlockObject.WoodVariant.PLANKS) {
                return BlockBehaviour.Properties.copy(Blocks.CRIMSON_PLANKS);
            }
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.copy(Blocks.CRIMSON_STEM);
            // The old setResistance(40) was exposed to explosions as 40 * 3 / 5.
            return switch (name) {
                case "bloodwood" -> properties.strength(8.0F, 8.0F)
                        .sound(SoundType.METAL).requiresCorrectToolForDrops();
                case "fusewood" -> properties.strength(3.5F, 24.0F).requiresCorrectToolForDrops();
                default -> properties.strength(3.5F, 24.0F);
            };
        }, false);
    }

    public static List<WoodBlockObject> all() {
        return List.of(MAPLE, SILVERBELL, AMARANTH, TIGER, WILLOW, EUCALYPTUS, HOPSEED, SAKURA,
                GHOSTWOOD, BLOODWOOD, FUSEWOOD, DARKWOOD);
    }
}

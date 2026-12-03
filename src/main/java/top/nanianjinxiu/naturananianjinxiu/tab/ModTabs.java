package top.nanianjinxiu.naturananianjinxiu.tab;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.registration.object.WoodBlockObject;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.block.berry.BerryBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.cloud.CloudBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.rail.BlazeRailBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.nether.NetherUtilityBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.mushroom.GlowshroomBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.terrain.NetherTerrainBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.terrain.TopiaryBlocks;
import top.nanianjinxiu.naturananianjinxiu.item.CropItems;
import top.nanianjinxiu.naturananianjinxiu.item.armor.ArmorItems;
import top.nanianjinxiu.naturananianjinxiu.item.PlantItems;
import top.nanianjinxiu.naturananianjinxiu.block.plant.PlantBlocks;
import top.nanianjinxiu.naturananianjinxiu.item.BerryItems;
import top.nanianjinxiu.naturananianjinxiu.item.MaterialItems;
import top.nanianjinxiu.naturananianjinxiu.item.NetherFoodItems;
import top.nanianjinxiu.naturananianjinxiu.item.EntityItems;
import top.nanianjinxiu.naturananianjinxiu.config.EntityConfig;
import top.nanianjinxiu.naturananianjinxiu.item.tool.ToolItems;
import top.nanianjinxiu.naturananianjinxiu.block.wood.WoodBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.wood.LeavesBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.wood.SaplingBlocks;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NaturaNanianjinxiu.MODID);

    public static final RegistryObject<CreativeModeTab> GENERAL = TABS.register("general",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.naturananianjinxiu.general"))
                    .icon(() -> new ItemStack(CropItems.COTTON.get()))
                    .displayItems((parameters, output) -> {
                        BerryBlocks.all().forEach(entry -> output.accept(entry.get().getFruit()));
                        output.accept(CropItems.COTTON.get());
                        output.accept(CropItems.BARLEY.get());
                        output.accept(PlantItems.SAGUARO_FRUIT.get());
                        output.accept(CropItems.COTTON_SEEDS.get());
                        output.accept(CropItems.BARLEY_SEEDS.get());
                        output.accept(BerryItems.BERRY_MEDLEY.get());
                        output.accept(NetherFoodItems.GLOWSHROOM_STEW.get());
                        output.accept(NetherFoodItems.POTASH_APPLE.get());
                        output.accept(NetherFoodItems.CACTUS_JUICE.get());
                        output.accept(NetherFoodItems.IMP_MEAT_RAW.get());
                        output.accept(NetherFoodItems.IMP_MEAT_COOKED.get());
                        output.accept(EntityItems.IMP_SPAWN_EGG.get());
                        if (EntityConfig.ENABLE_HEATSCAR_SPIDER.get()) {
                            output.accept(EntityItems.HEATSCAR_SPIDER_SPAWN_EGG.get());
                            output.accept(EntityItems.BABY_HEATSCAR_SPIDER_SPAWN_EGG.get());
                        }
                        output.accept(CropItems.WHEAT_SEED_BAG.get());
                        output.accept(CropItems.BARLEY_SEED_BAG.get());
                        output.accept(CropItems.COTTON_SEED_BAG.get());
                        output.accept(CropItems.POTATOES_SEED_BAG.get());
                        output.accept(CropItems.CARROTS_SEED_BAG.get());
                        output.accept(CropItems.NETHER_WART_SEED_BAG.get());
                        output.accept(CropItems.BONEMEAL_BAG.get());
                        output.accept(MaterialItems.BARLEY_FLOUR.get());
                        output.accept(MaterialItems.WHEAT_FLOUR.get());
                        output.accept(MaterialItems.SULFUR_POWDER.get());
                        output.accept(MaterialItems.GHOSTWOOD_FLETCHING.get());
                        output.accept(MaterialItems.IMP_LEATHER.get());
                        output.accept(MaterialItems.FLAME_STRING.get());
                        output.accept(MaterialItems.GHOSTWOOD_STICK.get());
                        output.accept(MaterialItems.DARKWOOD_STICK.get());
                        output.accept(MaterialItems.FUSEWOOD_STICK.get());
                        output.accept(MaterialItems.BLOODWOOD_STICK.get());
                        ToolItems.all().forEach(tool -> output.accept(tool.get()));
                        ArmorItems.all().forEach(armor -> output.accept(armor.get().getDefaultInstance()));
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> WORLD = TABS.register("world",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.naturananianjinxiu.world"))
                    .icon(() -> new ItemStack(WoodBlocks.MAPLE.getLog()))
                    .displayItems((parameters, output) -> {
                        for (WoodBlockObject wood : WoodBlocks.all()) {
                            output.accept(wood.getLog());
                            output.accept(wood.get());
                            output.accept(wood.getWood());
                            output.accept(wood.getStrippedLog());
                            output.accept(wood.getStrippedWood());
                        }
                        BerryBlocks.all().forEach(entry -> output.accept(entry.get()));
                        output.accept(PlantBlocks.SAGUARO.get());
                        output.accept(PlantBlocks.SAGUARO_BABY.get());
                        output.accept(PlantBlocks.SAGUARO_FRUIT.get());
                        output.accept(PlantBlocks.BLUEBELLS.get());
                        output.accept(PlantBlocks.THORN_VINE.get());
                        output.accept(NetherUtilityBlocks.NETHER_BUTTON.get());
                        output.accept(NetherUtilityBlocks.NETHER_LEVER.get());
                        output.accept(NetherUtilityBlocks.NETHER_PRESSURE_PLATE.get());
                        output.accept(NetherUtilityBlocks.NETHERRACK_FURNACE.get());
                        output.accept(NetherUtilityBlocks.BLAZE_HOPPER.get());
                        BlazeRailBlocks.RAILS.forEach(entry -> output.accept(entry.get()));
                        LeavesBlocks.all().forEach(leaves -> output.accept(leaves.get()));
                        SaplingBlocks.all().forEach(sapling -> output.accept(sapling.get()));
                        GlowshroomBlocks.smallBlocks().forEach(shroom -> output.accept(shroom.get()));
                        NetherTerrainBlocks.all().forEach(block -> output.accept(block.get()));
                        TopiaryBlocks.all().forEach(grass -> output.accept(grass.get()));
                        CloudBlocks.ALL.forEach(block -> output.accept(block.get()));
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> DECORATIVE = TABS.register("decorative",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.naturananianjinxiu.decorative"))
                    .icon(() -> new ItemStack(WoodBlocks.WILLOW.getDoor()))
                    .displayItems((parameters, output) -> {
                        // 装饰栏展示木制品。墙上的告示牌共用同一个背包物品。
                        TopiaryBlocks.all().forEach(grass -> {
                            output.accept(grass.getSlab());
                            output.accept(grass.getStairs());
                        });
                        for (WoodBlockObject wood : WoodBlocks.all()) {
                            output.accept(wood.getStairs());
                            output.accept(wood.getSlab());
                            output.accept(wood.getFence());
                            output.accept(wood.getFenceGate());
                            output.accept(wood.getDoor());
                            output.accept(wood.getTrapdoor());
                            output.accept(wood.getPressurePlate());
                            output.accept(wood.getButton());
                            output.accept(wood.getSign());
                            output.accept(wood.getHangingSign());
                        }
                    })
                    .build());

}


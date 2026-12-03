package top.nanianjinxiu.naturananianjinxiu.block;

import net.minecraftforge.eventbus.api.IEventBus;
import top.nanianjinxiu.naturananianjinxiu.block.berry.BerryBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.cloud.CloudBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.crop.CropBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.plant.PlantBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.rail.BlazeRailBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.mushroom.GlowshroomBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.terrain.NetherTerrainBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.terrain.TopiaryBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.nether.NetherUtilityBlocks;
import slimeknights.mantle.registration.deferred.BlockDeferredRegister;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.block.wood.WoodBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.wood.WoodBlockRegister;
import top.nanianjinxiu.naturananianjinxiu.block.wood.LeavesBlocks;
import top.nanianjinxiu.naturananianjinxiu.block.wood.SaplingBlocks;

public final class ModBlocks {
    //地幔的方法，用来传给其他方法让其他文件内的代码能进行方块登记
    public static final BlockDeferredRegister BLOCKS = new WoodBlockRegister(NaturaNanianjinxiu.MODID);

    public static void register(IEventBus modEventBus) {
        //register就是专门调用方块登记的方法
        WoodBlocks.register();
        BerryBlocks.register();
        CloudBlocks.register();
        LeavesBlocks.register();
        SaplingBlocks.register();
        CropBlocks.register();
        PlantBlocks.register();
        BlazeRailBlocks.register();
        GlowshroomBlocks.register();
        NetherTerrainBlocks.register();
        TopiaryBlocks.register();
        NetherUtilityBlocks.register();
        //登记完了之后给BLOCKS提供一个真正的总线接入forge
        BLOCKS.register(modEventBus);
    }
}


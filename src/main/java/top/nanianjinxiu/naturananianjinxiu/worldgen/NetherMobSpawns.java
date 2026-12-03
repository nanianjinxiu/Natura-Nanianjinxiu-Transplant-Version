package top.nanianjinxiu.naturananianjinxiu.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.config.EntityConfig;
import top.nanianjinxiu.naturananianjinxiu.entity.ModEntities;

public record NetherMobSpawns() implements BiomeModifier {
    public static final DeferredRegister<Codec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, NaturaNanianjinxiu.MODID);
    public static final RegistryObject<Codec<NetherMobSpawns>> CODEC =
            SERIALIZERS.register("nether_mob_spawns", () -> Codec.unit(new NetherMobSpawns()));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD || !biome.is(BiomeTags.IS_NETHER)) {
            return;
        }
        var spawns = builder.getMobSpawnSettings();
        spawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(ModEntities.IMP.get(), 10, 8, 12));
        if (EntityConfig.ENABLE_HEATSCAR_SPIDER.get()) {
            spawns.addSpawn(MobCategory.MONSTER,
                    new MobSpawnSettings.SpawnerData(ModEntities.HEATSCAR_SPIDER.get(), 10, 4, 4));
            spawns.addSpawn(MobCategory.MONSTER,
                    new MobSpawnSettings.SpawnerData(ModEntities.BABY_HEATSCAR_SPIDER.get(), 10, 4, 4));
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC.get();
    }
}

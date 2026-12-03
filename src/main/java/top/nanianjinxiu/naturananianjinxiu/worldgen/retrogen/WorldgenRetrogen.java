package top.nanianjinxiu.naturananianjinxiu.worldgen.retrogen;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.config.WorldgenConfig;
import top.nanianjinxiu.naturananianjinxiu.worldgen.DimensionFilter;

public final class WorldgenRetrogen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private record Change(ServerLevel level, ChunkPos pos, boolean fresh, boolean unload) {
    }

    private static final Queue<Change> CHANGES = new ConcurrentLinkedQueue<>();
    private static final Map<ServerLevel, LinkedHashMap<Long, Boolean>> PENDING = new IdentityHashMap<>();
    private static int nextLevel;

    private WorldgenRetrogen() {
    }

    public static void chunkLoaded(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            if (!event.isNewChunk() && !WorldgenConfig.DO_RETROGEN.get()) {
                return;
            }
            CHANGES.add(new Change(level, event.getChunk().getPos(), event.isNewChunk(), false));
        }
    }

    public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            CHANGES.add(new Change(level, event.getChunk().getPos(), false, true));
        }
    }

    public static void serverStopped(ServerStoppedEvent event) {
        CHANGES.clear();
        PENDING.clear();
        nextLevel = 0;
    }

    public static void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Change change;
        while ((change = CHANGES.poll()) != null) {
            if (change.unload()) {
                var pending = PENDING.get(change.level());
                if (pending != null) {
                    pending.remove(change.pos().toLong());
                }
            } else {
                var pending = PENDING.computeIfAbsent(change.level(), ignored -> new LinkedHashMap<>());
                pending.merge(change.pos().toLong(), change.fresh(), Boolean::logicalOr);
            }
        }
        List<ServerLevel> levels = new ArrayList<>(PENDING.keySet());
        int budget = WorldgenConfig.RETROGEN_CHUNKS_PER_TICK.get();
        for (int i = 0; i < levels.size(); i++) {
            ServerLevel level = levels.get(Math.floorMod(nextLevel + i, levels.size()));
            if (level.getServer() == event.getServer()) {
                budget -= process(level, budget, event.haveTime());
            }
        }
        nextLevel = levels.isEmpty() ? 0 : (nextLevel + 1) % levels.size();
    }

    private static int process(ServerLevel level, int budget, boolean haveTime) {
        var pending = PENDING.get(level);
        if (pending.isEmpty()) {
            return 0;
        }
        var iterator = pending.entrySet().iterator();
        List<Map.Entry<Long, Boolean>> deferred = new ArrayList<>();
        int scanned = 0;
        int processed = 0;
        while (iterator.hasNext() && scanned++ < 64) {
            var entry = iterator.next();
            if (!entry.getValue() && !WorldgenConfig.DO_RETROGEN.get()) {
                iterator.remove();
                continue;
            }
            long key = entry.getKey();
            ChunkPos pos = new ChunkPos(key);
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
            if (chunk == null) {
                deferred.add(Map.entry(key, entry.getValue()));
                iterator.remove();
                continue;
            }
            WorldgenRetroData data = WorldgenRetroData.get(level);
            int allowed = WorldgenConfig.allowedMask(level);
            if (entry.getValue()) {
                data.mark(key, allowed);
                iterator.remove();
                continue;
            }
            int remaining = allowed & ~data.mask(key);
            if (remaining == 0) {
                iterator.remove();
                continue;
            }
            if (!WorldgenConfig.DO_RETROGEN.get() || !haveTime || processed >= budget || !neighboursLoaded(level, pos)) {
                deferred.add(Map.entry(key, false));
                iterator.remove();
                continue;
            }
            try {
                generate(level, chunk, remaining);
                data.mark(key, remaining);
            } catch (RuntimeException exception) {
                LOGGER.error("Natura retrogen failed in {} at {}", level.dimension().location(), pos, exception);
            }
            processed++;
            iterator.remove();
        }
        for (var entry : deferred) {
            pending.put(entry.getKey(), entry.getValue());
        }
        return processed;
    }

    private static boolean neighboursLoaded(ServerLevel level, ChunkPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getChunkSource().getChunkNow(pos.x + dx, pos.z + dz) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void generate(ServerLevel level, LevelChunk loaded, int remaining) {
        ChunkPos chunk = loaded.getPos();
        var registry = level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        Set<Holder<Biome>> biomes = new LinkedHashSet<>();
        for (var section : loaded.getSections()) {
            section.getBiomes().getAll(biomes::add);
        }
        Set<ResourceLocation> seen = new HashSet<>();
        for (Holder<Biome> biome : biomes) {
            for (HolderSet<PlacedFeature> step : biome.value().getGenerationSettings().features()) {
                for (Holder<PlacedFeature> holder : step) {
                    PlacedFeature feature = holder.value();
                    ResourceLocation id = registry.getKey(feature);
                    if (id == null || !id.getNamespace().equals(NaturaNanianjinxiu.MODID) || !seen.add(id)) {
                        continue;
                    }
                    DimensionFilter filter = feature.placement().stream().filter(DimensionFilter.class::isInstance)
                            .map(DimensionFilter.class::cast).findFirst().orElse(null);
                    if (filter == null || (remaining & filter.group().mask()) == 0) {
                        continue;
                    }
                    long seed = level.getSeed() ^ chunk.toLong() * 341873128712L
                            ^ (long) id.toString().hashCode() * 132897987541L;
                    feature.placeWithBiomeCheck(level, level.getChunkSource().getGenerator(), RandomSource.create(seed),
                            new BlockPos(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ()));
                }
            }
        }
    }
}

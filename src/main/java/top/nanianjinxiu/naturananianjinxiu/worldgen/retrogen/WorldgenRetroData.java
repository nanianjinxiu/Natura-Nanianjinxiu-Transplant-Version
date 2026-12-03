package top.nanianjinxiu.naturananianjinxiu.worldgen.retrogen;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

final class WorldgenRetroData extends SavedData {
    private static final String NAME = "naturananianjinxiu_worldgen";
    // 新增需要对旧区块执行的整批内容时再更新版本；不要在每次启动时清空。
    private static final int VERSION = 1;
    private final Long2IntOpenHashMap completed = new Long2IntOpenHashMap();

    static WorldgenRetroData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(WorldgenRetroData::load, WorldgenRetroData::new, NAME);
    }

    private static WorldgenRetroData load(CompoundTag tag) {
        WorldgenRetroData data = new WorldgenRetroData();
        if (tag.getInt("version") == VERSION) {
            long[] chunks = tag.getLongArray("chunks");
            int[] masks = tag.getIntArray("masks");
            for (int i = 0; i < Math.min(chunks.length, masks.length); i++) {
                data.completed.put(chunks[i], masks[i]);
            }
        }
        return data;
    }

    int mask(long chunk) {
        return completed.get(chunk);
    }

    void mark(long chunk, int mask) {
        int combined = mask(chunk) | mask;
        if (combined != mask(chunk)) {
            completed.put(chunk, combined);
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        long[] chunks = new long[completed.size()];
        int[] masks = new int[completed.size()];
        int i = 0;
        for (Long2IntMap.Entry entry : completed.long2IntEntrySet()) {
            chunks[i] = entry.getLongKey();
            masks[i++] = entry.getIntValue();
        }
        tag.putInt("version", VERSION);
        tag.putLongArray("chunks", chunks);
        tag.putIntArray("masks", masks);
        return tag;
    }
}

package com.mintmachine.rematch;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Where each defeated boss's spawner stood, by lair. A boss's home point is the spawner it came from, and it is
 * recorded when the boss dies, so a Rematch Sigil can put the spawner back in exactly that place.
 * Kept in the overworld's data storage ({@code data/twilight_rematch_lairs.dat}).
 */
public final class LairRecords extends SavedData {
    private static final String NAME = "twilight_rematch_lairs";

    public record Lair(ResourceLocation boss, BlockPos spawnerPos) {}

    private final Map<String, Lair> lairs = new HashMap<>();

    public static LairRecords get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(LairRecords::new, LairRecords::load), NAME);
    }

    static String key(ServerLevel level, ResourceLocation structure, ChunkPos startChunk) {
        return level.dimension().location() + "|" + structure + "|" + startChunk.x + "," + startChunk.z;
    }

    public Optional<Lair> find(String key) {
        return Optional.ofNullable(lairs.get(key));
    }

    public void put(String key, Lair lair) {
        if (!lair.equals(lairs.put(key, lair))) setDirty();
    }

    private static LairRecords load(CompoundTag tag, HolderLookup.Provider registries) {
        LairRecords records = new LairRecords();
        CompoundTag all = tag.getCompound("lairs");
        for (String key : all.getAllKeys()) {
            CompoundTag t = all.getCompound(key);
            ResourceLocation boss = ResourceLocation.tryParse(t.getString("boss"));
            Optional<BlockPos> pos = NbtUtils.readBlockPos(t, "spawner");
            if (boss != null && pos.isPresent()) records.lairs.put(key, new Lair(boss, pos.get()));
        }
        return records;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag all = new CompoundTag();
        lairs.forEach((key, lair) -> {
            CompoundTag t = new CompoundTag();
            t.putString("boss", lair.boss().toString());
            t.put("spawner", NbtUtils.writeBlockPos(lair.spawnerPos()));
            all.put(key, t);
        });
        tag.put("lairs", all);
        return tag;
    }
}

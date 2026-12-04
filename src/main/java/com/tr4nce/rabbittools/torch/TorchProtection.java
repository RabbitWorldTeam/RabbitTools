package com.tr4nce.rabbittools.torch;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.LongConsumer;

final class TorchProtection extends SavedData {
    private static final Factory<TorchProtection> FACTORY =
            new Factory<>(TorchProtection::new, TorchProtection::load);
    private final Map<BlockPos, TorchRange> torches = new HashMap<>();
    private final Map<Long, Set<BlockPos>> chunks = new HashMap<>();

    static TorchProtection get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, "rabbittools_torch_protection");
    }

    boolean contains(BlockPos target) {
        Set<BlockPos> candidates = chunks.get(ChunkPos.asLong(target));
        if (candidates == null) return false;
        for (BlockPos center : candidates) {
            if (torches.get(center).contains(center, target)) return true;
        }
        return false;
    }

    void put(BlockPos pos, TorchRange range) {
        if (range.equals(torches.get(pos))) return;
        remove(pos);
        BlockPos center = pos.immutable();
        torches.put(center, range);
        visitChunks(center, range, key -> chunks.computeIfAbsent(key, unused -> new HashSet<>()).add(center));
        setDirty();
    }

    void remove(BlockPos pos) {
        TorchRange range = torches.remove(pos);
        if (range == null) return;
        visitChunks(pos, range, key -> {
            Set<BlockPos> candidates = chunks.get(key);
            candidates.remove(pos);
            if (candidates.isEmpty()) chunks.remove(key);
        });
        setDirty();
    }

    private static void visitChunks(BlockPos pos, TorchRange range, LongConsumer visitor) {
        int radius = range.radius();
        for (int x = (pos.getX() - radius) >> 4; x <= (pos.getX() + radius) >> 4; x++) {
            for (int z = (pos.getZ() - radius) >> 4; z <= (pos.getZ() + radius) >> 4; z++) {
                visitor.accept(ChunkPos.asLong(x, z));
            }
        }
    }

    private static TorchProtection load(CompoundTag tag, HolderLookup.Provider registries) {
        TorchProtection protection = new TorchProtection();
        for (Tag value : tag.getList("Torches", Tag.TAG_COMPOUND)) {
            if (value instanceof CompoundTag entry) {
                TorchRange range = TorchRange.load(entry);
                if (range.isValid(64)) protection.put(BlockPos.of(entry.getLong("Pos")), range);
            }
        }
        protection.setDirty(false);
        return protection;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        torches.forEach((pos, range) -> {
            CompoundTag entry = range.save();
            entry.putLong("Pos", pos.asLong());
            list.add(entry);
        });
        tag.put("Torches", list);
        return tag;
    }
}

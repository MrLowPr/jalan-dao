package com.mrlowpr.jalandao.persistence;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Cadangan NPC yang sedang dipindah ke arena, supaya bisa dipulihkan setelah server mati mendadak. */
public class DuelData extends SavedData {
    private static final String NAME = "jalandao_duels";
    private CompoundTag entries = new CompoundTag();

    public static DuelData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(tag -> {
            DuelData data = new DuelData();
            data.entries = tag.getCompound("entries");
            return data;
        }, DuelData::new, NAME);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("entries", entries.copy());
        return tag;
    }

    public void put(UUID player, String dimension, CompoundTag npc) {
        CompoundTag entry = new CompoundTag();
        entry.putString("dimension", dimension);
        entry.put("npc", npc);
        entries.put(player.toString(), entry);
        setDirty();
    }

    /** Mengambil sekaligus menghapus cadangan; null kalau tidak ada. */
    public CompoundTag remove(UUID player) {
        String key = player.toString();
        if (!entries.contains(key)) return null;
        CompoundTag entry = entries.getCompound(key);
        entries.remove(key);
        setDirty();
        return entry;
    }

    public List<UUID> players() {
        List<UUID> out = new ArrayList<>();
        for (String key : entries.getAllKeys()) out.add(UUID.fromString(key));
        return out;
    }
}

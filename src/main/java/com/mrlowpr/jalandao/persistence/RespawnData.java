package com.mrlowpr.jalandao.persistence;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

/** NPC penetap yang mati dan menunggu muncul lagi, disimpan per dimensi. */
public class RespawnData extends SavedData {
    private static final String NAME = "jalandao_npc_respawn";

    public record Entry(String kind, BlockPos home, long due) {}

    public final List<Entry> waiting = new ArrayList<>();

    public static RespawnData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(RespawnData::load, RespawnData::new, NAME);
    }

    private static RespawnData load(CompoundTag tag) {
        RespawnData data = new RespawnData();
        for (Tag raw : tag.getList("waiting", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) raw;
            data.waiting.add(new Entry(entry.getString("kind"), NbtUtils.readBlockPos(entry.getCompound("home")), entry.getLong("due")));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Entry entry : waiting) {
            CompoundTag out = new CompoundTag();
            out.putString("kind", entry.kind());
            out.put("home", NbtUtils.writeBlockPos(entry.home()));
            out.putLong("due", entry.due());
            list.add(out);
        }
        tag.put("waiting", list);
        return tag;
    }

    public void add(String kind, BlockPos home, long due) {
        waiting.add(new Entry(kind, home, due));
        setDirty();
    }
}

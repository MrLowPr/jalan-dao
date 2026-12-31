package com.mrlowpr.jalandao.path;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Catatan tempat lahir yang sudah dibangun di dunia ini. */
public class SiteData extends SavedData {
    private final CompoundTag tag;

    private SiteData(CompoundTag tag) {
        this.tag = tag;
    }

    public static SiteData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(SiteData::new, () -> new SiteData(new CompoundTag()), "jalandao_sites");
    }

    @Override
    public CompoundTag save(CompoundTag out) {
        return out.merge(tag);
    }

    /** Berapa perkemahan yang sudah dibuat untuk tempat lahir ini. */
    public int camps(Origin origin) {
        return tag.getInt(origin.id() + "_camps");
    }

    /** Pusat wilayah tempat lahir, atau null kalau belum pernah dipilih siapa pun. */
    public BlockPos center(Origin origin) {
        return tag.contains(origin.id()) ? BlockPos.of(tag.getLong(origin.id())) : null;
    }

    /** Gerbang halaman sekte yang dibangun untuk tempat lahir ini, atau null. */
    public BlockPos hall(Origin origin) {
        String key = origin.id() + "_hall";
        return tag.contains(key) ? BlockPos.of(tag.getLong(key)) : null;
    }

    public void hall(Origin origin, BlockPos at) {
        tag.putLong(origin.id() + "_hall", at.asLong());
        setDirty();
    }

    public void addCamp(Origin origin, BlockPos at) {
        if (!tag.contains(origin.id())) tag.putLong(origin.id(), at.asLong());
        tag.putInt(origin.id() + "_camps", camps(origin) + 1);
        setDirty();
    }
}

package com.mrlowpr.jalandao.persistence;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class RespawnData extends SavedData {
   private static final String NAME = "jalandao_npc_respawn";
   public final List<RespawnData.Entry> waiting = new ArrayList<>();

   public static RespawnData get(ServerLevel level) {
      return (RespawnData)level.getDataStorage().computeIfAbsent(RespawnData::load, RespawnData::new, "jalandao_npc_respawn");
   }

   private static RespawnData load(CompoundTag tag) {
      RespawnData data = new RespawnData();

      for (Tag raw : tag.getList("waiting", 10)) {
         CompoundTag entry = (CompoundTag)raw;
         data.waiting.add(new RespawnData.Entry(entry.getString("kind"), NbtUtils.readBlockPos(entry.getCompound("home")), entry.getLong("due")));
      }

      return data;
   }

   public CompoundTag save(CompoundTag tag) {
      ListTag list = new ListTag();

      for (RespawnData.Entry entry : this.waiting) {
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
      this.waiting.add(new RespawnData.Entry(kind, home, due));
      this.setDirty();
   }

   public static record Entry(String kind, BlockPos home, long due) {
   }
}

package com.mrlowpr.jalandao.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class DuelData extends SavedData {
   private static final String NAME = "jalandao_duels";
   private CompoundTag entries = new CompoundTag();

   public static DuelData get(MinecraftServer server) {
      return (DuelData)server.overworld().getDataStorage().computeIfAbsent(tag -> {
         DuelData data = new DuelData();
         data.entries = tag.getCompound("entries");
         return data;
      }, DuelData::new, "jalandao_duels");
   }

   public CompoundTag save(CompoundTag tag) {
      tag.put("entries", this.entries.copy());
      return tag;
   }

   public void put(UUID player, String dimension, CompoundTag npc) {
      CompoundTag entry = new CompoundTag();
      entry.putString("dimension", dimension);
      entry.put("npc", npc);
      this.entries.put(player.toString(), entry);
      this.setDirty();
   }

   public CompoundTag remove(UUID player) {
      String key = player.toString();
      if (!this.entries.contains(key)) {
         return null;
      } else {
         CompoundTag entry = this.entries.getCompound(key);
         this.entries.remove(key);
         this.setDirty();
         return entry;
      }
   }

   public List<UUID> players() {
      List<UUID> out = new ArrayList<>();

      for (String key : this.entries.getAllKeys()) {
         out.add(UUID.fromString(key));
      }

      return out;
   }
}

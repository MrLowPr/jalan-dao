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

   public static DuelData get(MinecraftServer var0) {
      return (DuelData)var0.overworld().getDataStorage().computeIfAbsent(var0x -> {
         DuelData var1 = new DuelData();
         var1.entries = var0x.getCompound("entries");
         return var1;
      }, DuelData::new, "jalandao_duels");
   }

   public CompoundTag save(CompoundTag var1) {
      var1.put("entries", this.entries.copy());
      return var1;
   }

   public void put(UUID var1, String var2, CompoundTag var3) {
      CompoundTag var4 = new CompoundTag();
      var4.putString("dimension", var2);
      var4.put("npc", var3);
      this.entries.put(var1.toString(), var4);
      this.setDirty();
   }

   public CompoundTag remove(UUID var1) {
      String var2 = var1.toString();
      if (!this.entries.contains(var2)) {
         return null;
      } else {
         CompoundTag var3 = this.entries.getCompound(var2);
         this.entries.remove(var2);
         this.setDirty();
         return var3;
      }
   }

   public List<UUID> players() {
      ArrayList var1 = new ArrayList();

      for (String var3 : this.entries.getAllKeys()) {
         var1.add(UUID.fromString(var3));
      }

      return var1;
   }
}

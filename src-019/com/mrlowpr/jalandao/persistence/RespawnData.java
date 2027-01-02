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

   public static RespawnData get(ServerLevel var0) {
      return (RespawnData)var0.getDataStorage().computeIfAbsent(RespawnData::load, RespawnData::new, "jalandao_npc_respawn");
   }

   private static RespawnData load(CompoundTag var0) {
      RespawnData var1 = new RespawnData();

      for (Tag var3 : var0.getList("waiting", 10)) {
         CompoundTag var4 = (CompoundTag)var3;
         var1.waiting.add(new RespawnData.Entry(var4.getString("kind"), NbtUtils.readBlockPos(var4.getCompound("home")), var4.getLong("due")));
      }

      return var1;
   }

   public CompoundTag save(CompoundTag var1) {
      ListTag var2 = new ListTag();

      for (RespawnData.Entry var4 : this.waiting) {
         CompoundTag var5 = new CompoundTag();
         var5.putString("kind", var4.kind());
         var5.put("home", NbtUtils.writeBlockPos(var4.home()));
         var5.putLong("due", var4.due());
         var2.add(var5);
      }

      var1.put("waiting", var2);
      return var1;
   }

   public void add(String var1, BlockPos var2, long var3) {
      this.waiting.add(new RespawnData.Entry(var1, var2, var3));
      this.setDirty();
   }

   public static record Entry(String kind, BlockPos home, long due) {
   }
}

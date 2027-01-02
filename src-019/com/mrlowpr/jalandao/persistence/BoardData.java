package com.mrlowpr.jalandao.persistence;

import com.mrlowpr.jalandao.quest.BoardQuests;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class BoardData extends SavedData {
   private static final String NAME = "jalandao_board";
   public final BoardQuests board = new BoardQuests();

   public static BoardData get(MinecraftServer var0) {
      return (BoardData)var0.overworld().getDataStorage().computeIfAbsent(BoardData::load, BoardData::new, "jalandao_board");
   }

   private static BoardData load(CompoundTag var0) {
      BoardData var1 = new BoardData();
      var1.board.nextId = var0.getInt("nextId");
      var1.board.nextUpdate = var0.getLong("nextUpdate");

      for (Tag var3 : var0.getList("quests", 10)) {
         BoardQuests.Quest var4 = read((CompoundTag)var3);
         if (var4 != null) {
            var1.board.quests.add(var4);
         }
      }

      return var1;
   }

   public CompoundTag save(CompoundTag var1) {
      var1.putInt("nextId", this.board.nextId);
      var1.putLong("nextUpdate", this.board.nextUpdate);
      ListTag var2 = new ListTag();

      for (BoardQuests.Quest var4 : this.board.quests) {
         var2.add(write(var4));
      }

      var1.put("quests", var2);
      return var1;
   }

   public static CompoundTag write(BoardQuests.Quest var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putInt("id", var0.id);
      var1.putString("type", var0.type.name());
      var1.putInt("count", var0.count);
      var1.putInt("coins", var0.coins);
      var1.putInt("stones", var0.stones);
      var1.putInt("progress", var0.progress);
      var1.putString("poster", var0.poster);
      if (var0.owner != null) {
         var1.putUUID("owner", var0.owner);
      }

      var1.putInt("done", var0.done);
      var1.putString("rival", var0.rival);
      var1.putLong("deadline", var0.deadline);
      return var1;
   }

   public static BoardQuests.Quest read(CompoundTag var0) {
      BoardQuests.Quest var1 = new BoardQuests.Quest();

      try {
         var1.type = BoardQuests.Type.valueOf(var0.getString("type"));
      } catch (IllegalArgumentException var3) {
         return null;
      }

      var1.id = var0.getInt("id");
      var1.count = var0.getInt("count");
      var1.coins = var0.getInt("coins");
      var1.stones = var0.getInt("stones");
      var1.progress = var0.getInt("progress");
      var1.poster = var0.getString("poster");
      if (var0.hasUUID("owner")) {
         var1.owner = var0.getUUID("owner");
      }

      var1.done = var0.getInt("done");
      var1.rival = var0.getString("rival");
      var1.deadline = var0.getLong("deadline");
      return var1;
   }
}

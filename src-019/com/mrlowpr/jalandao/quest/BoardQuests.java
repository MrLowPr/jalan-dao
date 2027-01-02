package com.mrlowpr.jalandao.quest;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public final class BoardQuests {
   public static final int MIN_OPEN = 3;
   public static final int MAX_OPEN = 8;
   public static final int MAX_OWNED = 3;
   public static final long PERIOD = 1200L;
   private static final long OWNED_LIFETIME = 72000L;
   public static final String[] NPCS = new String[]{"petani", "pemburu", "pengembara", "tabib", "penjaga", "ketua_sekte"};
   public final List<BoardQuests.Quest> quests = new ArrayList<>();
   public int nextId = 1;
   public long nextUpdate;

   public List<BoardQuests.Quest> update(long var1, Random var3) {
      ArrayList var4 = new ArrayList();
      Iterator var5 = this.quests.iterator();

      while (var5.hasNext()) {
         BoardQuests.Quest var6 = (BoardQuests.Quest)var5.next();
         if (var6.owner != null && var1 >= var6.deadline) {
            var4.add(var6);
            var5.remove();
         }
      }

      if (var1 >= this.nextUpdate || this.nextUpdate - var1 > 1200L) {
         this.nextUpdate = var1 + 1200L;
         this.quests.removeIf(var1x -> var1x.owner == null && var3.nextInt(10) == 0);
         int var7 = var3.nextInt(3);

         for (int var8 = 0; var8 < var7 && this.open() < 8; var8++) {
            this.post(var3);
         }
      }

      while (this.open() < 3) {
         this.post(var3);
      }

      return var4;
   }

   public int open() {
      return (int)this.quests.stream().filter(var0 -> var0.owner == null).count();
   }

   private void post(Random var1) {
      BoardQuests.Quest var2 = new BoardQuests.Quest();
      var2.id = this.nextId++;
      var2.type = BoardQuests.Type.values()[var1.nextInt(BoardQuests.Type.values().length)];
      var2.poster = NPCS[var1.nextInt(NPCS.length)];
      switch (var2.type) {
         case HUNT:
            var2.count = 3 + var1.nextInt(6);
            var2.coins = var2.count * 6;
            var2.stones = var2.count / 3;
            break;
         case GRASS:
            var2.count = 3 + var1.nextInt(4);
            var2.coins = var2.count * 3;
            break;
         case CORE:
            var2.count = 1 + var1.nextInt(4);
            var2.coins = var2.count * 14;
            var2.stones = var2.count;
            break;
         case WHEAT:
            var2.count = 8 + var1.nextInt(9);
            var2.coins = var2.count;
            break;
         case STONE:
            var2.count = 2 + var1.nextInt(4);
            var2.coins = var2.count * 7;
      }

      var2.progress = 30 + var1.nextInt(8) * 10 + var2.count * 5;
      this.quests.add(var2);
   }

   public BoardQuests.Quest find(int var1) {
      for (BoardQuests.Quest var3 : this.quests) {
         if (var3.id == var1) {
            return var3;
         }
      }

      return null;
   }

   public long owned(UUID var1) {
      return this.quests.stream().filter(var1x -> var1.equals(var1x.owner)).count();
   }

   public boolean accept(int var1, UUID var2, long var3, Random var5) {
      BoardQuests.Quest var6 = this.find(var1);
      if (var6 != null && var6.owner == null && this.owned(var2) < 3L) {
         var6.owner = var2;
         var6.done = 0;
         if (var5.nextBoolean()) {
            var6.rival = NPCS[var5.nextInt(NPCS.length)];
            var6.deadline = var3 + 6000L + (long)var5.nextInt(6000);
         } else {
            var6.rival = "";
            var6.deadline = var3 + 72000L;
         }

         return true;
      } else {
         return false;
      }
   }

   public void abandon(int var1, UUID var2) {
      this.quests.removeIf(var2x -> var2x.id == var1 && var2.equals(var2x.owner));
   }

   public boolean onKill(UUID var1) {
      boolean var2 = false;

      for (BoardQuests.Quest var4 : this.quests) {
         if (var4.type == BoardQuests.Type.HUNT && var1.equals(var4.owner) && var4.done < var4.count) {
            var4.done++;
            var2 = true;
         }
      }

      return var2;
   }

   public static final class Quest {
      public int id;
      public BoardQuests.Type type;
      public int count;
      public int coins;
      public int stones;
      public int progress;
      public String poster;
      public UUID owner;
      public int done;
      public String rival = "";
      public long deadline;
   }

   public static enum Type {
      HUNT,
      GRASS,
      CORE,
      WHEAT,
      STONE;
   }
}

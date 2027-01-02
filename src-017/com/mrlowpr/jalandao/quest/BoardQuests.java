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

   public List<BoardQuests.Quest> update(long now, Random random) {
      List<BoardQuests.Quest> lost = new ArrayList<>();
      Iterator<BoardQuests.Quest> it = this.quests.iterator();

      while (it.hasNext()) {
         BoardQuests.Quest quest = it.next();
         if (quest.owner != null && now >= quest.deadline) {
            lost.add(quest);
            it.remove();
         }
      }

      if (now >= this.nextUpdate || this.nextUpdate - now > 1200L) {
         this.nextUpdate = now + 1200L;
         this.quests.removeIf(q -> q.owner == null && random.nextInt(10) == 0);
         int post = random.nextInt(3);

         for (int i = 0; i < post && this.open() < 8; i++) {
            this.post(random);
         }
      }

      while (this.open() < 3) {
         this.post(random);
      }

      return lost;
   }

   public int open() {
      return (int)this.quests.stream().filter(q -> q.owner == null).count();
   }

   private void post(Random random) {
      BoardQuests.Quest quest = new BoardQuests.Quest();
      quest.id = this.nextId++;
      quest.type = BoardQuests.Type.values()[random.nextInt(BoardQuests.Type.values().length)];
      quest.poster = NPCS[random.nextInt(NPCS.length)];
      switch (quest.type) {
         case HUNT:
            quest.count = 3 + random.nextInt(6);
            quest.coins = quest.count * 6;
            quest.stones = quest.count / 3;
            break;
         case GRASS:
            quest.count = 3 + random.nextInt(4);
            quest.coins = quest.count * 3;
            break;
         case CORE:
            quest.count = 1 + random.nextInt(4);
            quest.coins = quest.count * 14;
            quest.stones = quest.count;
            break;
         case WHEAT:
            quest.count = 8 + random.nextInt(9);
            quest.coins = quest.count;
            break;
         case STONE:
            quest.count = 2 + random.nextInt(4);
            quest.coins = quest.count * 7;
      }

      quest.progress = 30 + random.nextInt(8) * 10 + quest.count * 5;
      this.quests.add(quest);
   }

   public BoardQuests.Quest find(int id) {
      for (BoardQuests.Quest quest : this.quests) {
         if (quest.id == id) {
            return quest;
         }
      }

      return null;
   }

   public long owned(UUID player) {
      return this.quests.stream().filter(q -> player.equals(q.owner)).count();
   }

   public boolean accept(int id, UUID player, long now, Random random) {
      BoardQuests.Quest quest = this.find(id);
      if (quest != null && quest.owner == null && this.owned(player) < 3L) {
         quest.owner = player;
         quest.done = 0;
         if (random.nextBoolean()) {
            quest.rival = NPCS[random.nextInt(NPCS.length)];
            quest.deadline = now + 6000L + (long)random.nextInt(6000);
         } else {
            quest.rival = "";
            quest.deadline = now + 72000L;
         }

         return true;
      } else {
         return false;
      }
   }

   public void abandon(int id, UUID player) {
      this.quests.removeIf(q -> q.id == id && player.equals(q.owner));
   }

   public boolean onKill(UUID player) {
      boolean changed = false;

      for (BoardQuests.Quest quest : this.quests) {
         if (quest.type == BoardQuests.Type.HUNT && player.equals(quest.owner) && quest.done < quest.count) {
            quest.done++;
            changed = true;
         }
      }

      return changed;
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

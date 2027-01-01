package com.mrlowpr.jalandao.quest;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Isi papan quest: NPC memasang quest, mengambil quest terbuka, dan beradu cepat dengan pemain.
 * Tidak memakai kelas Minecraft supaya aturannya bisa diuji sendiri.
 */
public final class BoardQuests {
    public static final int MIN_OPEN = 3;
    public static final int MAX_OPEN = 8;
    public static final int MAX_OWNED = 3;
    public static final long PERIOD = 1200;
    private static final long OWNED_LIFETIME = 72000;

    public enum Type { HUNT, GRASS, CORE, WHEAT, STONE }

    /** Jenis NPC yang memasang atau mengerjakan quest. */
    public static final String[] NPCS = {"petani", "pemburu", "pengembara", "tabib", "penjaga", "ketua_sekte"};

    public static final class Quest {
        public int id;
        public Type type;
        public int count;
        public int coins;
        public int stones;
        public int progress;
        public String poster;
        public UUID owner;
        public int done;
        /** Kosong kalau tidak ada saingan. */
        public String rival = "";
        /** Saat saingan selesai, atau saat quest yang diambil hangus. */
        public long deadline;
    }

    public final List<Quest> quests = new ArrayList<>();
    public int nextId = 1;
    public long nextUpdate;

    /** Mengembalikan quest milik pemain yang baru saja hilang (direbut atau kedaluwarsa). */
    public List<Quest> update(long now, Random random) {
        List<Quest> lost = new ArrayList<>();
        for (Iterator<Quest> it = quests.iterator(); it.hasNext(); ) {
            Quest quest = it.next();
            if (quest.owner != null && now >= quest.deadline) {
                lost.add(quest);
                it.remove();
            }
        }
        if (now >= nextUpdate || nextUpdate - now > PERIOD) {
            nextUpdate = now + PERIOD;
            quests.removeIf(q -> q.owner == null && random.nextInt(10) == 0);
            int post = random.nextInt(3);
            for (int i = 0; i < post && open() < MAX_OPEN; i++) post(random);
        }
        while (open() < MIN_OPEN) post(random);
        return lost;
    }

    public int open() {
        return (int) quests.stream().filter(q -> q.owner == null).count();
    }

    private void post(Random random) {
        Quest quest = new Quest();
        quest.id = nextId++;
        quest.type = Type.values()[random.nextInt(Type.values().length)];
        quest.poster = NPCS[random.nextInt(NPCS.length)];
        switch (quest.type) {
            case HUNT -> {
                quest.count = 3 + random.nextInt(6);
                quest.coins = quest.count * 6;
                quest.stones = quest.count / 3;
            }
            case GRASS -> {
                quest.count = 3 + random.nextInt(4);
                // di bawah harga beli rumput, supaya tidak bisa dipakai menggandakan koin
                quest.coins = quest.count * 3;
            }
            case CORE -> {
                quest.count = 1 + random.nextInt(4);
                quest.coins = quest.count * 14;
                quest.stones = quest.count;
            }
            case WHEAT -> {
                quest.count = 8 + random.nextInt(9);
                quest.coins = quest.count;
            }
            case STONE -> {
                quest.count = 2 + random.nextInt(4);
                quest.coins = quest.count * 7;
            }
        }
        quest.progress = 30 + random.nextInt(8) * 10 + quest.count * 5;
        quests.add(quest);
    }

    public Quest find(int id) {
        for (Quest quest : quests) if (quest.id == id) return quest;
        return null;
    }

    public long owned(UUID player) {
        return quests.stream().filter(q -> player.equals(q.owner)).count();
    }

    public boolean accept(int id, UUID player, long now, Random random) {
        Quest quest = find(id);
        if (quest == null || quest.owner != null || owned(player) >= MAX_OWNED) return false;
        quest.owner = player;
        quest.done = 0;
        if (random.nextBoolean()) {
            quest.rival = NPCS[random.nextInt(NPCS.length)];
            quest.deadline = now + 6000 + random.nextInt(6000);
        } else {
            quest.rival = "";
            quest.deadline = now + OWNED_LIFETIME;
        }
        return true;
    }

    public void abandon(int id, UUID player) {
        quests.removeIf(q -> q.id == id && player.equals(q.owner));
    }

    public boolean onKill(UUID player) {
        boolean changed = false;
        for (Quest quest : quests) {
            if (quest.type == Type.HUNT && player.equals(quest.owner) && quest.done < quest.count) {
                quest.done++;
                changed = true;
            }
        }
        return changed;
    }
}

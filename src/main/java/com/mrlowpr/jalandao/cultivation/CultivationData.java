package com.mrlowpr.jalandao.cultivation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Data kultivasi disimpan di tag "PlayerPersisted", sehingga Forge otomatis
 * menyalinnya saat pemain mati lalu respawn.
 */
public class CultivationData {
    private static final String KEY = "jalandao";

    public SpiritRoot root = new SpiritRoot(0);
    public Realm realm = Realm.MORTAL;
    public int stage;
    public double progress;
    public double qi = 20;
    public double pillBonus;
    /** Tambahan peluang terobosan yang terkumpul selama bersila (0 sampai MAX_INSIGHT). */
    public double insight;
    /** Pengali dari tempat bersila (matras, urat spirit), untuk ditampilkan. */
    public double boost = 1;
    public static final double MAX_INSIGHT = 0.5;
    public int technique;
    public boolean meditating;
    public boolean swordFlight;
    public int tribulationLeft;
    /** Tanda Dao: satu bit untuk tiap bos yang pernah dikalahkan. */
    public int bossMarks;
    public static final double MARK_BONUS = 0.05;
    /** Keadaan misi dan jeda layanan NPC. */
    public CompoundTag npc = new CompoundTag();

    public static CultivationData get(Player player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CultivationData data = new CultivationData();
        if (persisted.contains(KEY)) data.load(persisted.getCompound(KEY));
        return data;
    }

    public void save(Player player) {
        CompoundTag all = player.getPersistentData();
        CompoundTag persisted = all.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(KEY, write());
        all.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("root", root.mask());
        tag.putString("realm", realm.name());
        tag.putInt("stage", stage);
        tag.putDouble("progress", progress);
        tag.putDouble("qi", qi);
        tag.putDouble("pillBonus", pillBonus);
        tag.putDouble("insight", insight);
        tag.putDouble("boost", boost);
        tag.putInt("technique", technique);
        tag.putBoolean("meditating", meditating);
        tag.putBoolean("swordFlight", swordFlight);
        tag.putInt("tribulationLeft", tribulationLeft);
        tag.putInt("bossMarks", bossMarks);
        tag.put("npc", npc.copy());
        return tag;
    }

    public void load(CompoundTag tag) {
        root = new SpiritRoot(tag.getInt("root"));
        try {
            realm = Realm.valueOf(tag.getString("realm"));
        } catch (IllegalArgumentException e) {
            realm = Realm.MORTAL;
        }
        stage = Math.max(0, Math.min(tag.getInt("stage"), realm.stages() - 1));
        progress = tag.getDouble("progress");
        qi = tag.getDouble("qi");
        pillBonus = tag.getDouble("pillBonus");
        insight = tag.getDouble("insight");
        boost = Math.max(1, tag.getDouble("boost"));
        technique = tag.getInt("technique");
        meditating = tag.getBoolean("meditating");
        swordFlight = tag.getBoolean("swordFlight");
        tribulationLeft = tag.getInt("tribulationLeft");
        bossMarks = tag.getInt("bossMarks");
        npc = tag.getCompound("npc").copy();
    }

    public int needed() {
        return realm.needed(stage);
    }

    public int maxQi() {
        return realm.maxQi(stage);
    }

    public boolean atPeak() {
        return realm == Realm.SPIRIT && stage == realm.stages() - 1;
    }

    /** Menambah kultivasi; tidak bisa melebihi batas lapis sampai pemain menerobos. */
    public void addProgress(double amount) {
        progress = Math.min(needed(), progress + amount);
    }

    public void addQi(double amount) {
        qi = Math.max(0, Math.min(maxQi(), qi + amount));
    }

    public boolean isMajorStep() {
        return stage == realm.stages() - 1;
    }

    /** Peluang dasar menurut besarnya langkah, sebelum bonus. */
    private double baseChance() {
        if (!isMajorStep()) return 0.6;
        return switch (realm) {
            case MORTAL -> 0.8;
            case QI -> 0.35;
            case FOUNDATION -> 0.4;
            case CORE -> 0.35;
            default -> 0.3;
        };
    }

    public int markCount() {
        return Integer.bitCount(bossMarks);
    }

    public double successChance() {
        double chance = baseChance() + root.breakthroughBonus() + insight + (isMajorStep() ? pillBonus : 0)
                + markCount() * MARK_BONUS;
        return Math.min(1.0, chance);
    }

    /**
     * Satu detik bersila menaikkan peluang terobosan: pelan selagi kultivasi belum penuh,
     * empat kali lebih cepat setelah penuh.
     */
    public void gainInsight(double multiplier) {
        if (atPeak()) return;
        double perSecond = progress >= needed() ? 0.01 : 0.0025;
        insight = Math.min(MAX_INSIGHT, insight + perSecond * multiplier);
    }

    public void advance() {
        if (isMajorStep()) {
            realm = realm.next();
            stage = 0;
            pillBonus = 0;
        } else {
            stage++;
        }
        progress = 0;
        insight = 0;
        qi = maxQi();
    }

    public List<Technique> techniques() {
        return Technique.available(root, realm);
    }

    public Technique selectedTechnique() {
        List<Technique> list = techniques();
        return list.isEmpty() ? null : list.get(Math.floorMod(technique, list.size()));
    }
}

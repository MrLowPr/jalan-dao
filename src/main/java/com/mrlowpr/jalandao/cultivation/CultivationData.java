package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.Sect;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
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

    // ---------- karakter ----------
    public boolean created;
    public String fullName = "";
    public String nickname = "";
    @Nullable
    public CultivationPath path;
    public Sect sect = Sect.NONE;
    /** null berarti tidak memilih tempat lahir (pemain lama yang tetap di tempatnya). */
    @Nullable
    public Origin origin;
    /** Anugerah tempat lahir sudah disadari pemain. */
    public boolean originRevealed;
    /** Posisi perkemahan tempat lahir (BlockPos.asLong). */
    public long home;
    /** Catatan keanggotaan sekte: jasa, tugas harian, dan jatah. */
    public int contribution;
    public int dutyProgress;
    public long dutyDay = -1;
    public long dutyDoneDay = -1;
    public long stipendDay = -1;
    /** Hari game terakhir jiwa bayi spirit menyelamatkan pemain. */
    public long rebirthTime;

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
        tag.putBoolean("created", created);
        tag.putString("fullName", fullName);
        tag.putString("nickname", nickname);
        tag.putString("path", path == null ? "" : path.id());
        tag.putString("sect", sect.id());
        tag.putString("origin", origin == null ? "" : origin.id());
        tag.putBoolean("originRevealed", originRevealed);
        tag.putLong("home", home);
        tag.putInt("contribution", contribution);
        tag.putInt("dutyProgress", dutyProgress);
        tag.putLong("dutyDay", dutyDay);
        tag.putLong("dutyDoneDay", dutyDoneDay);
        tag.putLong("stipendDay", stipendDay);
        tag.putLong("rebirthTime", rebirthTime);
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
        created = tag.getBoolean("created");
        fullName = tag.getString("fullName");
        nickname = tag.getString("nickname");
        path = CultivationPath.byId(tag.getString("path"));
        sect = Sect.byId(tag.getString("sect"));
        origin = Origin.byId(tag.getString("origin"));
        originRevealed = tag.getBoolean("originRevealed");
        home = tag.getLong("home");
        contribution = tag.getInt("contribution");
        dutyProgress = tag.getInt("dutyProgress");
        dutyDay = tag.contains("dutyDay") ? tag.getLong("dutyDay") : -1;
        dutyDoneDay = tag.contains("dutyDoneDay") ? tag.getLong("dutyDoneDay") : -1;
        stipendDay = tag.contains("stipendDay") ? tag.getLong("stipendDay") : -1;
        rebirthTime = tag.getLong("rebirthTime");
    }

    public int needed() {
        return realm.needed(stage);
    }

    public int maxQi() {
        int max = realm.maxQi(stage);
        return origin == Origin.SNOW ? max * 5 / 4 : max;
    }

    public boolean atPeak() {
        return realm == Realm.HEAVENLY_DAO && stage == realm.stages() - 1;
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
        // sampai Radiant: 100% di awal, turun 2% setiap dua ranah
        if (realm.ordinal() <= Realm.RADIANT.ordinal()) return 1.0 - 0.02 * (realm.ordinal() / 2);
        if (!isMajorStep()) return 0.6;
        return switch (realm) {
            case MORTAL -> 0.8;
            case QI -> 0.35;
            case FOUNDATION -> 0.4;
            case CORE -> 0.35;
            case NASCENT -> 0.3;
            default -> 0.25;
        };
    }

    public int markCount() {
        return Integer.bitCount(bossMarks);
    }

    public double successChance() {
        double chance = baseChance() + root.breakthroughBonus() + insight + (isMajorStep() ? pillBonus : 0)
                + markCount() * MARK_BONUS
                + (path == null ? 0 : path.breakthroughBonus)
                + (origin == Origin.PEACH ? 0.05 : 0);
        return Math.max(0, Math.min(1.0, chance));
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
        return Technique.available(root, realm, path);
    }

    public Technique selectedTechnique() {
        List<Technique> list = techniques();
        return list.isEmpty() ? null : list.get(Math.floorMod(technique, list.size()));
    }
}

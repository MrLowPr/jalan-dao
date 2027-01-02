package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.Sect;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class CultivationData {
   private static final String KEY = "jalandao";
   public SpiritRoot root = new SpiritRoot(0);
   public Realm realm = Realm.MORTAL;
   public int stage;
   public double progress;
   public double qi = 20.0;
   public double pillBonus;
   public double insight;
   public double boost = 1.0;
   public static final double MAX_INSIGHT = 0.5;
   public int technique;
   public boolean meditating;
   public boolean swordFlight;
   public int tribulationLeft;
   public int bossMarks;
   public static final double MARK_BONUS = 0.05;
   public CompoundTag npc = new CompoundTag();
   public boolean created;
   public String fullName = "";
   public String nickname = "";
   @Nullable
   public CultivationPath path;
   public Sect sect = Sect.NONE;
   @Nullable
   public Origin origin;
   public boolean originRevealed;
   public long home;
   public int contribution;
   public int dutyProgress;
   public long dutyDay = -1L;
   public long dutyDoneDay = -1L;
   public long stipendDay = -1L;
   public long rebirthTime;

   public static CultivationData get(Player player) {
      CompoundTag persisted = player.getPersistentData().getCompound("PlayerPersisted");
      CultivationData data = new CultivationData();
      if (persisted.contains("jalandao")) {
         data.load(persisted.getCompound("jalandao"));
      }

      return data;
   }

   public void save(Player player) {
      CompoundTag all = player.getPersistentData();
      CompoundTag persisted = all.getCompound("PlayerPersisted");
      persisted.put("jalandao", this.write());
      all.put("PlayerPersisted", persisted);
   }

   public CompoundTag write() {
      CompoundTag tag = new CompoundTag();
      tag.putInt("root", this.root.mask());
      tag.putString("realm", this.realm.name());
      tag.putInt("stage", this.stage);
      tag.putDouble("progress", this.progress);
      tag.putDouble("qi", this.qi);
      tag.putDouble("pillBonus", this.pillBonus);
      tag.putDouble("insight", this.insight);
      tag.putDouble("boost", this.boost);
      tag.putInt("technique", this.technique);
      tag.putBoolean("meditating", this.meditating);
      tag.putBoolean("swordFlight", this.swordFlight);
      tag.putInt("tribulationLeft", this.tribulationLeft);
      tag.putInt("bossMarks", this.bossMarks);
      tag.put("npc", this.npc.copy());
      tag.putBoolean("created", this.created);
      tag.putString("fullName", this.fullName);
      tag.putString("nickname", this.nickname);
      tag.putString("path", this.path == null ? "" : this.path.id());
      tag.putString("sect", this.sect.id());
      tag.putString("origin", this.origin == null ? "" : this.origin.id());
      tag.putBoolean("originRevealed", this.originRevealed);
      tag.putLong("home", this.home);
      tag.putInt("contribution", this.contribution);
      tag.putInt("dutyProgress", this.dutyProgress);
      tag.putLong("dutyDay", this.dutyDay);
      tag.putLong("dutyDoneDay", this.dutyDoneDay);
      tag.putLong("stipendDay", this.stipendDay);
      tag.putLong("rebirthTime", this.rebirthTime);
      return tag;
   }

   public void load(CompoundTag tag) {
      this.root = new SpiritRoot(tag.getInt("root"));

      try {
         this.realm = Realm.valueOf(tag.getString("realm"));
      } catch (IllegalArgumentException var3) {
         this.realm = Realm.MORTAL;
      }

      this.stage = Math.max(0, Math.min(tag.getInt("stage"), this.realm.stages() - 1));
      this.progress = tag.getDouble("progress");
      this.qi = tag.getDouble("qi");
      this.pillBonus = tag.getDouble("pillBonus");
      this.insight = tag.getDouble("insight");
      this.boost = Math.max(1.0, tag.getDouble("boost"));
      this.technique = tag.getInt("technique");
      this.meditating = tag.getBoolean("meditating");
      this.swordFlight = tag.getBoolean("swordFlight");
      this.tribulationLeft = tag.getInt("tribulationLeft");
      this.bossMarks = tag.getInt("bossMarks");
      this.npc = tag.getCompound("npc").copy();
      this.created = tag.getBoolean("created");
      this.fullName = tag.getString("fullName");
      this.nickname = tag.getString("nickname");
      this.path = CultivationPath.byId(tag.getString("path"));
      this.sect = Sect.byId(tag.getString("sect"));
      this.origin = Origin.byId(tag.getString("origin"));
      this.originRevealed = tag.getBoolean("originRevealed");
      this.home = tag.getLong("home");
      this.contribution = tag.getInt("contribution");
      this.dutyProgress = tag.getInt("dutyProgress");
      this.dutyDay = tag.contains("dutyDay") ? tag.getLong("dutyDay") : -1L;
      this.dutyDoneDay = tag.contains("dutyDoneDay") ? tag.getLong("dutyDoneDay") : -1L;
      this.stipendDay = tag.contains("stipendDay") ? tag.getLong("stipendDay") : -1L;
      this.rebirthTime = tag.getLong("rebirthTime");
   }

   public int needed() {
      return this.realm.needed(this.stage);
   }

   public int maxQi() {
      int max = this.realm.maxQi(this.stage);
      return this.origin == Origin.SNOW ? max * 5 / 4 : max;
   }

   public boolean atPeak() {
      return this.realm == Realm.HEAVENLY_DAO && this.stage == this.realm.stages() - 1;
   }

   public void addProgress(double amount) {
      this.progress = Math.min((double)this.needed(), this.progress + amount);
   }

   public void addQi(double amount) {
      this.qi = Math.max(0.0, Math.min((double)this.maxQi(), this.qi + amount));
   }

   public boolean isMajorStep() {
      return this.stage == this.realm.stages() - 1;
   }

   private double baseChance() {
      if (this.realm.ordinal() <= Realm.RADIANT.ordinal()) {
         return 1.0 - 0.02 * (double)(this.realm.ordinal() / 2);
      } else if (!this.isMajorStep()) {
         return 0.6;
      } else {
         return switch (this.realm) {
            case MORTAL -> 0.8;
            case QI -> 0.35;
            case FOUNDATION -> 0.4;
            case CORE -> 0.35;
            case NASCENT -> 0.3;
            default -> 0.25;
         };
      }
   }

   public int markCount() {
      return Integer.bitCount(this.bossMarks);
   }

   public double successChance() {
      double chance = this.baseChance()
         + this.root.breakthroughBonus()
         + this.insight
         + (this.isMajorStep() ? this.pillBonus : 0.0)
         + (double)this.markCount() * 0.05
         + (this.path == null ? 0.0 : this.path.breakthroughBonus)
         + (this.origin == Origin.PEACH ? 0.05 : 0.0);
      return Math.max(0.0, Math.min(1.0, chance));
   }

   public void gainInsight(double multiplier) {
      if (!this.atPeak()) {
         double perSecond = this.progress >= (double)this.needed() ? 0.01 : 0.0025;
         this.insight = Math.min(0.5, this.insight + perSecond * multiplier);
      }
   }

   public void advance() {
      if (this.isMajorStep()) {
         this.realm = this.realm.next();
         this.stage = 0;
         this.pillBonus = 0.0;
      } else {
         this.stage++;
      }

      this.progress = 0.0;
      this.insight = 0.0;
      this.qi = (double)this.maxQi();
   }

   public List<Technique> techniques() {
      return Technique.available(this.root, this.realm, this.path);
   }

   public Technique selectedTechnique() {
      List<Technique> list = this.techniques();
      return list.isEmpty() ? null : list.get(Math.floorMod(this.technique, list.size()));
   }
}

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
   public int contractsCompleted;
   public int perfectBrews;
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

   public static CultivationData get(Player var0) {
      CompoundTag var1 = var0.getPersistentData().getCompound("PlayerPersisted");
      CultivationData var2 = new CultivationData();
      if (var1.contains("jalandao")) {
         var2.load(var1.getCompound("jalandao"));
      }

      return var2;
   }

   public void save(Player var1) {
      CompoundTag var2 = var1.getPersistentData();
      CompoundTag var3 = var2.getCompound("PlayerPersisted");
      var3.put("jalandao", this.write());
      var2.put("PlayerPersisted", var3);
   }

   public CompoundTag write() {
      CompoundTag var1 = new CompoundTag();
      var1.putInt("root", this.root.mask());
      var1.putString("realm", this.realm.name());
      var1.putInt("stage", this.stage);
      var1.putDouble("progress", this.progress);
      var1.putDouble("qi", this.qi);
      var1.putDouble("pillBonus", this.pillBonus);
      var1.putDouble("insight", this.insight);
      var1.putDouble("boost", this.boost);
      var1.putInt("technique", this.technique);
      var1.putBoolean("meditating", this.meditating);
      var1.putBoolean("swordFlight", this.swordFlight);
      var1.putInt("tribulationLeft", this.tribulationLeft);
      var1.putInt("bossMarks", this.bossMarks);
      var1.put("npc", this.npc.copy());
      var1.putBoolean("created", this.created);
      var1.putString("fullName", this.fullName);
      var1.putString("nickname", this.nickname);
      var1.putInt("contractsCompleted", this.contractsCompleted);
      var1.putInt("perfectBrews", this.perfectBrews);
      var1.putString("path", this.path == null ? "" : this.path.id());
      var1.putString("sect", this.sect.id());
      var1.putString("origin", this.origin == null ? "" : this.origin.id());
      var1.putBoolean("originRevealed", this.originRevealed);
      var1.putLong("home", this.home);
      var1.putInt("contribution", this.contribution);
      var1.putInt("dutyProgress", this.dutyProgress);
      var1.putLong("dutyDay", this.dutyDay);
      var1.putLong("dutyDoneDay", this.dutyDoneDay);
      var1.putLong("stipendDay", this.stipendDay);
      var1.putLong("rebirthTime", this.rebirthTime);
      return var1;
   }

   public void load(CompoundTag var1) {
      this.root = new SpiritRoot(var1.getInt("root"));

      try {
         this.realm = Realm.valueOf(var1.getString("realm"));
      } catch (IllegalArgumentException var3) {
         this.realm = Realm.MORTAL;
      }

      this.stage = Math.max(0, Math.min(var1.getInt("stage"), this.realm.stages() - 1));
      this.progress = var1.getDouble("progress");
      this.qi = var1.getDouble("qi");
      this.pillBonus = var1.getDouble("pillBonus");
      this.insight = var1.getDouble("insight");
      this.boost = Math.max(1.0, var1.getDouble("boost"));
      this.technique = var1.getInt("technique");
      this.meditating = var1.getBoolean("meditating");
      this.swordFlight = var1.getBoolean("swordFlight");
      this.tribulationLeft = var1.getInt("tribulationLeft");
      this.bossMarks = var1.getInt("bossMarks");
      this.npc = var1.getCompound("npc").copy();
      this.created = var1.getBoolean("created");
      this.fullName = var1.getString("fullName");
      this.nickname = var1.getString("nickname");
      this.contractsCompleted = Math.max(0, var1.getInt("contractsCompleted"));
      this.perfectBrews = Math.max(0, var1.getInt("perfectBrews"));
      this.path = CultivationPath.byId(var1.getString("path"));
      this.sect = Sect.byId(var1.getString("sect"));
      this.origin = Origin.byId(var1.getString("origin"));
      this.originRevealed = var1.getBoolean("originRevealed");
      this.home = var1.getLong("home");
      this.contribution = var1.getInt("contribution");
      this.dutyProgress = var1.getInt("dutyProgress");
      this.dutyDay = var1.contains("dutyDay") ? var1.getLong("dutyDay") : -1L;
      this.dutyDoneDay = var1.contains("dutyDoneDay") ? var1.getLong("dutyDoneDay") : -1L;
      this.stipendDay = var1.contains("stipendDay") ? var1.getLong("stipendDay") : -1L;
      this.rebirthTime = var1.getLong("rebirthTime");
   }

   public int needed() {
      return this.realm.needed(this.stage);
   }

   public int maxQi() {
      int var1 = this.realm.maxQi(this.stage);
      return this.origin == Origin.SNOW ? var1 * 5 / 4 : var1;
   }

   public boolean atPeak() {
      return this.realm == Realm.HEAVENLY_DAO && this.stage == this.realm.stages() - 1;
   }

   public void addProgress(double var1) {
      this.progress = Math.min((double)this.needed(), this.progress + var1);
   }

   public void addQi(double var1) {
      this.qi = Math.max(0.0, Math.min((double)this.maxQi(), this.qi + var1));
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
      double var1 = this.baseChance()
         + this.root.breakthroughBonus()
         + this.insight
         + (this.isMajorStep() ? this.pillBonus : 0.0)
         + (double)this.markCount() * 0.05
         + (this.path == null ? 0.0 : this.path.breakthroughBonus)
         + (this.origin == Origin.PEACH ? 0.05 : 0.0);
      return Math.max(0.0, Math.min(1.0, var1));
   }

   public void gainInsight(double var1) {
      if (!this.atPeak()) {
         double var3 = this.progress >= (double)this.needed() ? 0.01 : 0.0025;
         this.insight = Math.min(0.5, this.insight + var3 * var1);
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
      List var1 = this.techniques();
      return var1.isEmpty() ? null : (Technique)var1.get(Math.floorMod(this.technique, var1.size()));
   }
}

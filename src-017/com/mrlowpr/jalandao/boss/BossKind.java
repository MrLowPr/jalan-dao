package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModEntities;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.entity.EntityType;

public enum BossKind {
   TIGER("jade_tiger", Realm.QI, BossBarColor.GREEN, 400, 60),
   REMNANT("tomb_remnant", Realm.FOUNDATION, BossBarColor.BLUE, 1500, 120),
   DEMON("blood_elder", Realm.CORE, BossBarColor.RED, 5000, 250);

   public final String id;
   public final Realm realm;
   public final BossBarColor barColor;
   public final int progress;
   public final int xp;

   private BossKind(String id, Realm realm, BossBarColor barColor, int progress, int xp) {
      this.id = id;
      this.realm = realm;
      this.barColor = barColor;
      this.progress = progress;
      this.xp = xp;
   }

   public EntityType<? extends BossEntity> type() {
      return switch (this) {
         case TIGER -> (EntityType)ModEntities.JADE_TIGER.get();
         case REMNANT -> (EntityType)ModEntities.TOMB_REMNANT.get();
         case DEMON -> (EntityType)ModEntities.BLOOD_ELDER.get();
      };
   }

   public String nameKey() {
      return "entity.jalandao." + this.id;
   }

   public int bit() {
      return 1 << this.ordinal();
   }
}

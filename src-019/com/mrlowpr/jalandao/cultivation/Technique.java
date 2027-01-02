package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.path.CultivationPath;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;

public enum Technique {
   SWORD_QI(CultivationPath.RIGHTEOUS, Technique.Kind.SKILL, Realm.QI, 12, 20),
   CLOUD_STEP(CultivationPath.RIGHTEOUS, Technique.Kind.MOVEMENT, Realm.QI, 15, 40),
   TRIGRAM(CultivationPath.RIGHTEOUS, Technique.Kind.SKILL, Realm.FOUNDATION, 40, 200),
   QI_BARRIER(CultivationPath.RIGHTEOUS, Technique.Kind.BODY, Realm.FOUNDATION, 30, 400),
   SUN_SWORD(CultivationPath.RIGHTEOUS, Technique.Kind.SKILL, Realm.CORE, 60, 160),
   BLOOD_CLAW(CultivationPath.DEMONIC, Technique.Kind.SKILL, Realm.QI, 12, 20),
   SHADOW_STEP(CultivationPath.DEMONIC, Technique.Kind.MOVEMENT, Realm.QI, 18, 60),
   CORPSE_MIST(CultivationPath.DEMONIC, Technique.Kind.SKILL, Realm.FOUNDATION, 35, 200),
   BLOOD_BODY(CultivationPath.DEMONIC, Technique.Kind.BODY, Realm.FOUNDATION, 10, 400),
   SOUL_DEVOUR(CultivationPath.DEMONIC, Technique.Kind.SKILL, Realm.CORE, 60, 240),
   VENOM_NEEDLE(CultivationPath.UNORTHODOX, Technique.Kind.SKILL, Realm.QI, 10, 15),
   EEL_LEAP(CultivationPath.UNORTHODOX, Technique.Kind.MOVEMENT, Realm.QI, 12, 40),
   TREASURE_EYE(CultivationPath.UNORTHODOX, Technique.Kind.SKILL, Realm.FOUNDATION, 20, 200),
   SMOKE_VEIL(CultivationPath.UNORTHODOX, Technique.Kind.SKILL, Realm.FOUNDATION, 30, 240),
   CICADA_SHELL(CultivationPath.UNORTHODOX, Technique.Kind.BODY, Realm.CORE, 35, 300),
   VAJRA_PALM(CultivationPath.BUDDHIST, Technique.Kind.SKILL, Realm.QI, 14, 30),
   LOTUS_STEP(CultivationPath.BUDDHIST, Technique.Kind.MOVEMENT, Realm.QI, 12, 60),
   LION_ROAR(CultivationPath.BUDDHIST, Technique.Kind.SKILL, Realm.FOUNDATION, 40, 200),
   COMPASSION(CultivationPath.BUDDHIST, Technique.Kind.SKILL, Realm.FOUNDATION, 35, 300),
   GOLDEN_BELL(CultivationPath.BUDDHIST, Technique.Kind.BODY, Realm.CORE, 50, 500),
   GOLD_NEEDLES(Element.METAL, Realm.QI, 18, 60),
   LIFE_SPRING(Element.WOOD, Realm.QI, 30, 300),
   TIDE_WAVE(Element.WATER, Realm.QI, 20, 100),
   FLAME_PALM(Element.FIRE, Realm.QI, 20, 60),
   EARTH_SHIELD(Element.EARTH, Realm.QI, 30, 400),
   HEAVEN_THUNDER(Element.LIGHTNING, Realm.QI, 35, 120),
   FROST_DOMAIN(Element.ICE, Realm.QI, 30, 160);

   @Nullable
   public final CultivationPath path;
   @Nullable
   public final Element element;
   public final Technique.Kind kind;
   public final Realm realm;
   public final int cost;
   public final int cooldown;

   private Technique(CultivationPath var3, Technique.Kind var4, Realm var5, int var6, int var7) {
      this.path = var3;
      this.element = null;
      this.kind = var4;
      this.realm = var5;
      this.cost = var6;
      this.cooldown = var7;
   }

   private Technique(Element var3, Realm var4, int var5, int var6) {
      this.path = null;
      this.element = var3;
      this.kind = Technique.Kind.ELEMENT;
      this.realm = var4;
      this.cost = var5;
      this.cooldown = var6;
   }

   public static List<Technique> available(SpiritRoot var0, Realm var1, @Nullable CultivationPath var2) {
      ArrayList var3 = new ArrayList();

      for (Technique var7 : values()) {
         if (var1.atLeast(var7.realm) && (var7.element != null ? var0.has(var7.element) : var7.path == var2)) {
            var3.add(var7);
         }
      }

      return var3;
   }

   public static List<Technique> of(CultivationPath var0) {
      ArrayList var1 = new ArrayList();

      for (Technique var5 : values()) {
         if (var5.path == var0) {
            var1.add(var5);
         }
      }

      return var1;
   }

   public String key() {
      return "technique.jalandao." + this.name().toLowerCase(Locale.ROOT);
   }

   public static enum Kind {
      SKILL,
      MOVEMENT,
      BODY,
      ELEMENT;
   }
}

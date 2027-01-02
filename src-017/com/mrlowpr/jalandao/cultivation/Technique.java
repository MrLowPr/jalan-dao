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

   private Technique(CultivationPath path, Technique.Kind kind, Realm realm, int cost, int cooldown) {
      this.path = path;
      this.element = null;
      this.kind = kind;
      this.realm = realm;
      this.cost = cost;
      this.cooldown = cooldown;
   }

   private Technique(Element element, Realm realm, int cost, int cooldown) {
      this.path = null;
      this.element = element;
      this.kind = Technique.Kind.ELEMENT;
      this.realm = realm;
      this.cost = cost;
      this.cooldown = cooldown;
   }

   public static List<Technique> available(SpiritRoot root, Realm realm, @Nullable CultivationPath path) {
      List<Technique> out = new ArrayList<>();

      for (Technique t : values()) {
         if (realm.atLeast(t.realm) && (t.element != null ? root.has(t.element) : t.path == path)) {
            out.add(t);
         }
      }

      return out;
   }

   public static List<Technique> of(CultivationPath path) {
      List<Technique> out = new ArrayList<>();

      for (Technique t : values()) {
         if (t.path == path) {
            out.add(t);
         }
      }

      return out;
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

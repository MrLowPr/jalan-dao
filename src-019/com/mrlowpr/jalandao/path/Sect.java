package com.mrlowpr.jalandao.path;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;

public enum Sect {
   NONE("", null, true),
   MOUNT_HUA("Mount Hua Sect", CultivationPath.RIGHTEOUS, true),
   WUDANG("Wudang Sect", CultivationPath.RIGHTEOUS, true),
   HEAVENLY_DEMON("Heavenly Demon Sect", CultivationPath.DEMONIC, true),
   TANG("Tang Clan", CultivationPath.UNORTHODOX, true),
   MISTY_CLOUD("Misty Cloud Sect", CultivationPath.BUDDHIST, true),
   SHAOLIN("Shaolin Temple", CultivationPath.BUDDHIST, false),
   BEGGAR("Beggar Sect", CultivationPath.UNORTHODOX, false),
   KUNLUN("Kunlun Sect", CultivationPath.RIGHTEOUS, false),
   NORTHERN_SWORD("Northern Heavenly Sword Sect", CultivationPath.RIGHTEOUS, false),
   HIGH_HEAVEN("High Heaven Pavilion", CultivationPath.RIGHTEOUS, false),
   GUSU_LAN("Gusu Lan Sect", CultivationPath.RIGHTEOUS, false),
   TAIYI("Taiyi Sect", CultivationPath.RIGHTEOUS, false),
   HEAVEN_MYSTIC("Heaven Mystic Sect", CultivationPath.UNORTHODOX, false),
   SWORD_GOD("Sword God Sect", CultivationPath.UNORTHODOX, false);

   public final String title;
   @Nullable
   public final CultivationPath path;
   public final boolean starter;

   private Sect(String var3, @Nullable CultivationPath var4, boolean var5) {
      this.title = var3;
      this.path = var4;
      this.starter = var5;
   }

   public static List<Sect> choices(CultivationPath var0) {
      ArrayList var1 = new ArrayList();
      var1.add(NONE);

      for (Sect var5 : values()) {
         if (var5.path == var0 && var5.starter) {
            var1.add(var5);
         }
      }

      return var1;
   }

   public String id() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public String key() {
      return "sect.jalandao." + this.id();
   }

   public static Sect byId(String var0) {
      String var1 = switch (var0) {
         case "azure_sword" -> "mount_hua";
         case "jade_peak" -> "wudang";
         case "blood_moon", "black_bone" -> "heavenly_demon";
         case "thousand_poison", "free_shadow" -> "tang";
         case "golden_vajra" -> "shaolin";
         case "white_lotus" -> "misty_cloud";
         default -> var0;
      };

      for (Sect var5 : values()) {
         if (var5.id().equals(var1)) {
            return var5;
         }
      }

      return NONE;
   }
}

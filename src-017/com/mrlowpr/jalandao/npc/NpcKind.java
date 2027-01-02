package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModContent;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum NpcKind {
   PETANI("petani", Realm.MORTAL, 0, 14, () -> Items.WOODEN_HOE, "hat", NpcKind.Cap.TRADE, NpcKind.Cap.QUEST),
   PEMBURU("pemburu", Realm.MORTAL, 0, 12, () -> Items.BOW, "backpack", NpcKind.Cap.QUEST),
   MURID_LUAR("murid_luar", Realm.QI, 1, 8, () -> Items.WOODEN_SWORD, "bun", NpcKind.Cap.DUEL),
   MURID_DALAM("murid_dalam", Realm.QI, 6, 5, () -> Items.IRON_SWORD, "bun,sword", NpcKind.Cap.DUEL),
   PEMETIK_HERBA("pemetik_herba", Realm.QI, 2, 10, () -> Items.SHEARS, "hat,backpack", NpcKind.Cap.TRADE),
   PENGEMBARA("pengembara", Realm.QI, 4, 12, () -> Items.STICK, "hat,sword", NpcKind.Cap.QUEST, NpcKind.Cap.DUEL),
   BANDIT("bandit", Realm.QI, 4, 9, () -> Items.STONE_AXE, "", NpcKind.Cap.HOSTILE),
   TABIB("tabib", Realm.FOUNDATION, 1, 5, () -> Items.BOWL, "bun,backpack", NpcKind.Cap.TRADE, NpcKind.Cap.QUEST, NpcKind.Cap.HEAL),
   PEDAGANG("pedagang", Realm.FOUNDATION, 0, 7, null, "hat,backpack", NpcKind.Cap.TRADE),
   PENDEKAR("pendekar", Realm.FOUNDATION, 2, 5, () -> Items.DIAMOND_SWORD, "long_hair,sword", NpcKind.Cap.DUEL),
   IBLIS("iblis", Realm.FOUNDATION, 1, 5, () -> Items.IRON_SWORD, "long_hair,horns", NpcKind.Cap.HOSTILE),
   PENJAGA("penjaga", Realm.FOUNDATION, 0, 2, () -> Items.TRIDENT, "bun", NpcKind.Cap.DUEL, NpcKind.Cap.QUEST),
   TETUA("tetua", Realm.CORE, 1, 2, () -> Items.STICK, "bun,long_hair", NpcKind.Cap.TEACH, NpcKind.Cap.DUEL),
   PANDAI_ARTEFAK("pandai_artefak", Realm.CORE, 0, 3, () -> Items.IRON_PICKAXE, "backpack", NpcKind.Cap.TRADE),
   PERI_TERATAI("peri_teratai", Realm.CORE, 1, 3, () -> Items.PINK_TULIP, "bun,long_hair", NpcKind.Cap.HEAL),
   PEMBUNUH("pembunuh", Realm.CORE, 2, 2, () -> Items.NETHERITE_SWORD, "sword", NpcKind.Cap.HOSTILE),
   KETUA_SEKTE("ketua_sekte", Realm.NASCENT, 1, 1, () -> (Item)ModContent.FLYING_SWORD.get(), "crown,long_hair", NpcKind.Cap.QUEST, NpcKind.Cap.DUEL),
   PERTAPA("pertapa", Realm.NASCENT, 0, 2, () -> Items.BAMBOO, "hat,long_hair", NpcKind.Cap.TEACH),
   RAJA_IBLIS("raja_iblis", Realm.SPIRIT, 2, 1, () -> (Item)ModContent.SOUL_SWORD.get(), "crown,horns,long_hair", NpcKind.Cap.HOSTILE),
   LELUHUR("leluhur", Realm.EMPEROR, 2, 1, () -> Items.END_ROD, "crown,long_hair,sword", NpcKind.Cap.TEACH, NpcKind.Cap.DUEL),
   ORAKEL("orakel", Realm.RADIANT, 1, 1, () -> Items.AMETHYST_SHARD, "crown,bun,long_hair", NpcKind.Cap.TEACH, NpcKind.Cap.DUEL),
   GEROBAK("pedagang_gerobak", Realm.MORTAL, 1, 0, () -> Items.AIR, "hat,backpack", NpcKind.Cap.TRADE);

   public final String id;
   public final Realm realm;
   public final int stage;
   public final int weight;
   @Nullable
   private final Supplier<Item> weapon;
   public final List<String> accessories;
   private final EnumSet<NpcKind.Cap> caps;

   private NpcKind(String id, Realm realm, int stage, int weight, @Nullable Supplier<Item> weapon, String accessories, NpcKind.Cap first, NpcKind.Cap... rest) {
      this.id = id;
      this.realm = realm;
      this.stage = stage;
      this.weight = weight;
      this.weapon = weapon;
      this.accessories = accessories.isEmpty() ? List.of() : Arrays.asList(accessories.split(","));
      this.caps = EnumSet.of(first, rest);
   }

   public boolean can(NpcKind.Cap cap) {
      return this.caps.contains(cap);
   }

   public boolean hostile() {
      return this.caps.contains(NpcKind.Cap.HOSTILE);
   }

   @Nullable
   public Item weapon() {
      return this.weapon == null ? null : this.weapon.get();
   }

   public String nameKey() {
      return "npc.jalandao." + this.id;
   }

   public double maxHealth() {
      return new double[]{20.0, 36.0, 70.0, 130.0, 240.0, 450.0, 560.0, 700.0}[this.realm.ordinal()];
   }

   public double damage() {
      return new double[]{2.0, 4.0, 6.0, 9.0, 13.0, 18.0, 21.0, 24.0}[this.realm.ordinal()];
   }

   public double armor() {
      return new double[]{0.0, 2.0, 6.0, 10.0, 14.0, 18.0, 19.0, 20.0}[this.realm.ordinal()];
   }

   public static NpcKind byId(String id) {
      for (NpcKind kind : values()) {
         if (kind.id.equals(id)) {
            return kind;
         }
      }

      return PETANI;
   }

   public static NpcKind byOrdinal(int ordinal) {
      return values()[Math.floorMod(ordinal, values().length)];
   }

   public static Item coin() {
      return (Item)ModContent.GOLD_COIN.get();
   }

   public static Item currency() {
      return (Item)ModContent.SPIRIT_STONE.get();
   }

   public static enum Cap {
      TRADE,
      QUEST,
      DUEL,
      TEACH,
      HEAL,
      HOSTILE;
   }
}

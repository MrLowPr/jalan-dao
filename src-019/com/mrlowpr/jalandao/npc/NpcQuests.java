package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.registry.ModContent;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public final class NpcQuests {
   public static final long REPEAT_TICKS = 24000L;

   private NpcQuests() {
   }

   private static NpcQuests.Quest kill(int var0, int var1, Supplier<List<ItemStack>> var2) {
      return new NpcQuests.Quest(NpcQuests.Type.KILL, var0, null, null, var1, var2);
   }

   private static NpcQuests.Quest deliver(Supplier<Item> var0, int var1, int var2, Supplier<List<ItemStack>> var3) {
      return new NpcQuests.Quest(NpcQuests.Type.DELIVER, var1, var0, null, var2, var3);
   }

   private static NpcQuests.Quest boss(BossKind var0, int var1, Supplier<List<ItemStack>> var2) {
      return new NpcQuests.Quest(NpcQuests.Type.BOSS, 1, null, var0, var1, var2);
   }

   private static ItemStack stones(int var0) {
      return new ItemStack((ItemLike)ModContent.SPIRIT_STONE.get(), var0);
   }

   private static ItemStack coins(int var0) {
      return new ItemStack((ItemLike)ModContent.GOLD_COIN.get(), var0);
   }

   public static List<NpcQuests.Quest> of(NpcKind var0) {
      return switch (var0) {
         case PETANI -> List.of(deliver(() -> Items.WHEAT, 8, 30, () -> List.of(coins(16))));
         case PEMBURU -> List.of(kill(5, 80, () -> List.of(coins(20), new ItemStack((ItemLike)ModContent.BEAST_CORE.get(), 2))));
         case PENGEMBARA -> List.of(
         deliver(() -> ((Block)ModContent.SPIRIT_GRASS.get()).asItem(), 4, 120, () -> List.of(stones(4), new ItemStack((ItemLike)ModContent.QI_PILL.get())))
      );
         case TABIB -> List.of(
         deliver(() -> (Item)ModContent.BEAST_CORE.get(), 4, 200, () -> List.of(new ItemStack((ItemLike)ModContent.FOUNDATION_PILL.get())))
      );
         case PENJAGA -> List.of(kill(12, 300, () -> List.of(stones(10), new ItemStack((ItemLike)ModContent.QI_PILL.get(), 2))));
         case KETUA_SEKTE -> List.of(
         boss(BossKind.TIGER, 500, () -> List.of(stones(16), new ItemStack((ItemLike)ModContent.TALISMAN_REMNANT.get()))),
         boss(
            BossKind.REMNANT,
            1500,
            () -> List.of(new ItemStack((ItemLike)ModContent.TALISMAN_DEMON.get()), new ItemStack((ItemLike)ModContent.GOLDEN_CORE_PILL.get()))
         ),
         boss(BossKind.DEMON, 5000, () -> List.of(stones(64), new ItemStack((ItemLike)ModContent.MARROW_PILL.get())))
      );
         default -> List.of();
      };
   }

   private static CompoundTag state(CultivationData var0, NpcKind var1) {
      CompoundTag var2 = var0.npc.getCompound(var1.id);
      var0.npc.put(var1.id, var2);
      return var2;
   }

   public static int step(CultivationData var0, NpcKind var1) {
      return var0.npc.getCompound(var1.id).getInt("step");
   }

   @Nullable
   public static NpcQuests.Quest current(CultivationData var0, NpcKind var1) {
      List var2 = of(var1);
      if (var2.isEmpty()) {
         return null;
      } else {
         int var3 = step(var0, var1);
         return var3 < var2.size() ? (NpcQuests.Quest)var2.get(var3) : null;
      }
   }

   public static int count(CultivationData var0, NpcKind var1) {
      return var0.npc.getCompound(var1.id).getInt("count");
   }

   public static NpcQuests.Status status(CultivationData var0, NpcKind var1, long var2, int var4) {
      if (of(var1).isEmpty()) {
         return NpcQuests.Status.NONE;
      } else {
         NpcQuests.Quest var5 = current(var0, var1);
         if (var5 == null) {
            return NpcQuests.Status.FINISHED;
         } else {
            CompoundTag var6 = var0.npc.getCompound(var1.id);
            if (var6.getBoolean("on")) {
               boolean var7 = switch (var5.type()) {
                  case KILL -> var6.getInt("count") >= var5.count();
                  case DELIVER -> var4 >= var5.count();
                  case BOSS -> (var0.bossMarks & var5.boss().bit()) != 0;
               };
               return var7 ? NpcQuests.Status.READY : NpcQuests.Status.ACTIVE;
            } else {
               return var6.getLong("next") > var2 && var6.getLong("next") - var2 <= 24000L ? NpcQuests.Status.COOLDOWN : NpcQuests.Status.AVAILABLE;
            }
         }
      }
   }

   public static void accept(CultivationData var0, NpcKind var1) {
      CompoundTag var2 = state(var0, var1);
      var2.putBoolean("on", true);
      var2.putInt("count", 0);
   }

   public static void complete(CultivationData var0, NpcKind var1, long var2) {
      NpcQuests.Quest var4 = current(var0, var1);
      if (var4 != null) {
         CompoundTag var5 = state(var0, var1);
         var5.putBoolean("on", false);
         var5.putInt("count", 0);
         if (var4.type() == NpcQuests.Type.BOSS) {
            var5.putInt("step", var5.getInt("step") + 1);
         } else {
            var5.putLong("next", var2 + 24000L);
         }

         var0.addProgress((double)var4.progress());
      }
   }

   public static boolean onKill(CultivationData var0) {
      boolean var1 = false;

      for (NpcKind var5 : NpcKind.values()) {
         NpcQuests.Quest var6 = current(var0, var5);
         if (var6 != null && var6.type() == NpcQuests.Type.KILL) {
            CompoundTag var7 = var0.npc.getCompound(var5.id);
            if (var7.getBoolean("on") && var7.getInt("count") < var6.count()) {
               var7.putInt("count", var7.getInt("count") + 1);
               var1 = true;
            }
         }
      }

      return var1;
   }

   public static record Quest(
      NpcQuests.Type type, int count, @Nullable Supplier<Item> item, @Nullable BossKind boss, int progress, Supplier<List<ItemStack>> reward
   ) {
   }

   public static enum Status {
      NONE,
      AVAILABLE,
      ACTIVE,
      READY,
      COOLDOWN,
      FINISHED;
   }

   public static enum Type {
      KILL,
      DELIVER,
      BOSS;
   }
}

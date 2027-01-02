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

   private static NpcQuests.Quest kill(int count, int progress, Supplier<List<ItemStack>> reward) {
      return new NpcQuests.Quest(NpcQuests.Type.KILL, count, null, null, progress, reward);
   }

   private static NpcQuests.Quest deliver(Supplier<Item> item, int count, int progress, Supplier<List<ItemStack>> reward) {
      return new NpcQuests.Quest(NpcQuests.Type.DELIVER, count, item, null, progress, reward);
   }

   private static NpcQuests.Quest boss(BossKind boss, int progress, Supplier<List<ItemStack>> reward) {
      return new NpcQuests.Quest(NpcQuests.Type.BOSS, 1, null, boss, progress, reward);
   }

   private static ItemStack stones(int count) {
      return new ItemStack((ItemLike)ModContent.SPIRIT_STONE.get(), count);
   }

   private static ItemStack coins(int count) {
      return new ItemStack((ItemLike)ModContent.GOLD_COIN.get(), count);
   }

   public static List<NpcQuests.Quest> of(NpcKind kind) {
      return switch (kind) {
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

   private static CompoundTag state(CultivationData data, NpcKind kind) {
      CompoundTag tag = data.npc.getCompound(kind.id);
      data.npc.put(kind.id, tag);
      return tag;
   }

   public static int step(CultivationData data, NpcKind kind) {
      return data.npc.getCompound(kind.id).getInt("step");
   }

   @Nullable
   public static NpcQuests.Quest current(CultivationData data, NpcKind kind) {
      List<NpcQuests.Quest> list = of(kind);
      if (list.isEmpty()) {
         return null;
      } else {
         int step = step(data, kind);
         return step < list.size() ? list.get(step) : null;
      }
   }

   public static int count(CultivationData data, NpcKind kind) {
      return data.npc.getCompound(kind.id).getInt("count");
   }

   public static NpcQuests.Status status(CultivationData data, NpcKind kind, long now, int have) {
      if (of(kind).isEmpty()) {
         return NpcQuests.Status.NONE;
      } else {
         NpcQuests.Quest quest = current(data, kind);
         if (quest == null) {
            return NpcQuests.Status.FINISHED;
         } else {
            CompoundTag tag = data.npc.getCompound(kind.id);
            if (tag.getBoolean("on")) {
               boolean done = switch (quest.type()) {
                  case KILL -> tag.getInt("count") >= quest.count();
                  case DELIVER -> have >= quest.count();
                  case BOSS -> (data.bossMarks & quest.boss().bit()) != 0;
               };
               return done ? NpcQuests.Status.READY : NpcQuests.Status.ACTIVE;
            } else {
               return tag.getLong("next") > now && tag.getLong("next") - now <= 24000L ? NpcQuests.Status.COOLDOWN : NpcQuests.Status.AVAILABLE;
            }
         }
      }
   }

   public static void accept(CultivationData data, NpcKind kind) {
      CompoundTag tag = state(data, kind);
      tag.putBoolean("on", true);
      tag.putInt("count", 0);
   }

   public static void complete(CultivationData data, NpcKind kind, long now) {
      NpcQuests.Quest quest = current(data, kind);
      if (quest != null) {
         CompoundTag tag = state(data, kind);
         tag.putBoolean("on", false);
         tag.putInt("count", 0);
         if (quest.type() == NpcQuests.Type.BOSS) {
            tag.putInt("step", tag.getInt("step") + 1);
         } else {
            tag.putLong("next", now + 24000L);
         }

         data.addProgress((double)quest.progress());
      }
   }

   public static boolean onKill(CultivationData data) {
      boolean changed = false;

      for (NpcKind kind : NpcKind.values()) {
         NpcQuests.Quest quest = current(data, kind);
         if (quest != null && quest.type() == NpcQuests.Type.KILL) {
            CompoundTag tag = data.npc.getCompound(kind.id);
            if (tag.getBoolean("on") && tag.getInt("count") < quest.count()) {
               tag.putInt("count", tag.getInt("count") + 1);
               changed = true;
            }
         }
      }

      return changed;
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

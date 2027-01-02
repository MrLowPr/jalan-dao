package com.mrlowpr.jalandao.quest;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.persistence.BoardData;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class QuestBoard {
   public static final int OPEN_NPC = 0;
   public static final int ACCEPT = 1;
   public static final int TURN_IN = 2;
   public static final int ABANDON = 3;
   private static final Map<UUID, QuestBoard.Access> ACCESS = new HashMap<>();
   private static final Random RANDOM = new Random();
   private static int ticks;

   private QuestBoard() {
   }

   public static void clear() {
      ACCESS.clear();
      ticks = 0;
   }

   public static void open(ServerPlayer var0, BlockPos var1) {
      ACCESS.put(var0.getUUID(), new QuestBoard.Access(var1.immutable(), -1));
      refresh(var0.server);
      send(var0, true);
   }

   public static void act(ServerPlayer var0, int var1, int var2) {
      if (var1 == 0) {
         ACCESS.put(var0.getUUID(), new QuestBoard.Access(BlockPos.ZERO, var2));
         if (allowed(var0)) {
            refresh(var0.server);
            send(var0, true);
         }
      } else if (allowed(var0)) {
         refresh(var0.server);
         BoardData var3 = BoardData.get(var0.server);
         long var4 = var0.server.overworld().getGameTime();
         if (var1 == 1) {
            if (!var3.board.accept(var2, var0.getUUID(), var4, RANDOM)) {
               Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.board.cannot");
            }
         } else if (var1 == 2) {
            turnIn(var0, var3, var2);
         } else if (var1 == 3) {
            var3.board.abandon(var2, var0.getUUID());
         }

         var3.setDirty();
         send(var0, false);
      }
   }

   private static boolean allowed(ServerPlayer var0) {
      QuestBoard.Access var1 = ACCESS.get(var0.getUUID());
      if (var1 == null || !var0.isAlive()) {
         return false;
      } else if (var1.npc() < 0) {
         return var1.pos().closerToCenterThan(var0.position(), 8.0) && var0.level().getBlockState(var1.pos()).is((Block)StructureBlocks.QUEST_BOARD.get());
      } else {
         if (var0.level().getEntity(var1.npc()) instanceof CultivatorEntity var3
            && var3.isAlive()
            && var3.kind().can(NpcKind.Cap.QUEST)
            && var3.getTarget() != var0
            && var3.distanceToSqr(var0) <= 64.0) {
            return true;
         }

         return false;
      }
   }

   private static Item item(BoardQuests.Type var0) {
      return switch (var0) {
         case HUNT -> null;
         case GRASS -> ((Block)ModContent.SPIRIT_GRASS.get()).asItem();
         case CORE -> (Item)ModContent.BEAST_CORE.get();
         case WHEAT -> Items.WHEAT;
         case STONE -> (Item)ModContent.SPIRIT_STONE.get();
      };
   }

   private static void turnIn(ServerPlayer var0, BoardData var1, int var2) {
      BoardQuests.Quest var3 = var1.board.find(var2);
      if (var3 != null && var0.getUUID().equals(var3.owner)) {
         Item var4 = item(var3.type);
         if (var4 == null ? var3.done >= var3.count : NpcInteraction.take(var0, var4, var3.count)) {
            var1.board.quests.remove(var3);
            give(var0, new ItemStack((ItemLike)ModContent.GOLD_COIN.get(), var3.coins));
            if (var3.stones > 0) {
               give(var0, new ItemStack((ItemLike)ModContent.SPIRIT_STONE.get(), var3.stones));
            }

            CultivationData var5 = CultivationData.get(var0);
            double var6 = (double)var3.progress * Math.max(1.0, var5.realm.gain);
            var5.addProgress(var6);
            PlayerProfile.recordContract(var0, var5);
            Cultivation.commit(var0, var5);
            Cultivation.say(var0, ChatFormatting.GREEN, "message.jalandao.board.done", var3.coins, var3.stones);
         } else {
            Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.board.unfinished");
         }
      }
   }

   private static void give(ServerPlayer var0, ItemStack var1) {
      if (!var0.getInventory().add(var1)) {
         var0.drop(var1, false);
      }
   }

   public static void onKill(ServerPlayer var0) {
      BoardData var1 = BoardData.get(var0.server);
      if (var1.board.onKill(var0.getUUID())) {
         var1.setDirty();
      }
   }

   private static void refresh(MinecraftServer var0) {
      BoardData var1 = BoardData.get(var0);

      for (BoardQuests.Quest var3 : var1.board.update(var0.overworld().getGameTime(), RANDOM)) {
         ServerPlayer var4 = var0.getPlayerList().getPlayer(var3.owner);
         if (var4 != null) {
            if (var3.rival.isEmpty()) {
               Cultivation.say(var4, ChatFormatting.GRAY, "message.jalandao.board.expired");
            } else {
               Cultivation.say(var4, ChatFormatting.GOLD, "message.jalandao.board.stolen", Component.translatable("npc.jalandao." + var3.rival));
            }
         }
      }

      var1.setDirty();
   }

   @SubscribeEvent
   public static void tick(ServerTickEvent var0) {
      if (var0.phase == Phase.END && ++ticks % 200 == 0) {
         refresh(var0.getServer());
      }
   }

   private static void send(ServerPlayer var0, boolean var1) {
      BoardData var2 = BoardData.get(var0.server);
      long var3 = var0.server.overworld().getGameTime();
      CompoundTag var5 = new CompoundTag();
      var5.putBoolean("open", var1);
      ListTag var6 = new ListTag();

      for (BoardQuests.Quest var8 : var2.board.quests) {
         boolean var9 = var0.getUUID().equals(var8.owner);
         if (var8.owner == null || var9) {
            CompoundTag var10 = BoardData.write(var8);
            var10.remove("owner");
            var10.putBoolean("mine", var9);
            var10.putInt("seconds", var9 ? (int)Math.max(0L, (var8.deadline - var3) / 20L) : 0);
            Item var11 = item(var8.type);
            if (var9 && var11 != null) {
               var10.putInt("done", Math.min(var8.count, NpcInteraction.count(var0, var11)));
            }

            var6.add(var10);
         }
      }

      var5.put("quests", var6);
      Net.board(var0, var5);
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent var0) {
      ACCESS.remove(var0.getEntity().getUUID());
   }

   private static record Access(BlockPos pos, int npc) {
   }
}

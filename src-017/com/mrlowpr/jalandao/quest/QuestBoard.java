package com.mrlowpr.jalandao.quest;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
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

   public static void open(ServerPlayer player, BlockPos pos) {
      ACCESS.put(player.getUUID(), new QuestBoard.Access(pos.immutable(), -1));
      refresh(player.server);
      send(player, true);
   }

   public static void act(ServerPlayer player, int action, int value) {
      if (action == 0) {
         ACCESS.put(player.getUUID(), new QuestBoard.Access(BlockPos.ZERO, value));
         if (allowed(player)) {
            refresh(player.server);
            send(player, true);
         }
      } else if (allowed(player)) {
         refresh(player.server);
         BoardData data = BoardData.get(player.server);
         long now = player.server.overworld().getGameTime();
         if (action == 1) {
            if (!data.board.accept(value, player.getUUID(), now, RANDOM)) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.board.cannot");
            }
         } else if (action == 2) {
            turnIn(player, data, value);
         } else if (action == 3) {
            data.board.abandon(value, player.getUUID());
         }

         data.setDirty();
         send(player, false);
      }
   }

   private static boolean allowed(ServerPlayer player) {
      QuestBoard.Access access = ACCESS.get(player.getUUID());
      if (access == null || !player.isAlive()) {
         return false;
      } else if (access.npc() < 0) {
         return access.pos().closerToCenterThan(player.position(), 8.0) && player.level().getBlockState(access.pos()).is((Block)StructureBlocks.QUEST_BOARD.get());
      } else {
         if (player.level().getEntity(access.npc()) instanceof CultivatorEntity npc
            && npc.isAlive()
            && npc.kind().can(NpcKind.Cap.QUEST)
            && npc.getTarget() != player
            && npc.distanceToSqr(player) <= 64.0) {
            return true;
         }

         return false;
      }
   }

   private static Item item(BoardQuests.Type type) {
      return switch (type) {
         case HUNT -> null;
         case GRASS -> ((Block)ModContent.SPIRIT_GRASS.get()).asItem();
         case CORE -> (Item)ModContent.BEAST_CORE.get();
         case WHEAT -> Items.WHEAT;
         case STONE -> (Item)ModContent.SPIRIT_STONE.get();
      };
   }

   private static void turnIn(ServerPlayer player, BoardData data, int id) {
      BoardQuests.Quest quest = data.board.find(id);
      if (quest != null && player.getUUID().equals(quest.owner)) {
         Item item = item(quest.type);
         if (item == null ? quest.done >= quest.count : NpcInteraction.take(player, item, quest.count)) {
            data.board.quests.remove(quest);
            give(player, new ItemStack((ItemLike)ModContent.GOLD_COIN.get(), quest.coins));
            if (quest.stones > 0) {
               give(player, new ItemStack((ItemLike)ModContent.SPIRIT_STONE.get(), quest.stones));
            }

            CultivationData cultivation = CultivationData.get(player);
            double progress = (double)quest.progress * Math.max(1.0, cultivation.realm.gain);
            cultivation.addProgress(progress);
            Cultivation.commit(player, cultivation);
            Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.board.done", quest.coins, quest.stones);
         } else {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.board.unfinished");
         }
      }
   }

   private static void give(ServerPlayer player, ItemStack stack) {
      if (!player.getInventory().add(stack)) {
         player.drop(stack, false);
      }
   }

   public static void onKill(ServerPlayer player) {
      BoardData data = BoardData.get(player.server);
      if (data.board.onKill(player.getUUID())) {
         data.setDirty();
      }
   }

   private static void refresh(MinecraftServer server) {
      BoardData data = BoardData.get(server);

      for (BoardQuests.Quest quest : data.board.update(server.overworld().getGameTime(), RANDOM)) {
         ServerPlayer owner = server.getPlayerList().getPlayer(quest.owner);
         if (owner != null) {
            if (quest.rival.isEmpty()) {
               Cultivation.say(owner, ChatFormatting.GRAY, "message.jalandao.board.expired");
            } else {
               Cultivation.say(owner, ChatFormatting.GOLD, "message.jalandao.board.stolen", Component.translatable("npc.jalandao." + quest.rival));
            }
         }
      }

      data.setDirty();
   }

   @SubscribeEvent
   public static void tick(ServerTickEvent event) {
      if (event.phase == Phase.END && ++ticks % 200 == 0) {
         refresh(event.getServer());
      }
   }

   private static void send(ServerPlayer player, boolean open) {
      BoardData data = BoardData.get(player.server);
      long now = player.server.overworld().getGameTime();
      CompoundTag tag = new CompoundTag();
      tag.putBoolean("open", open);
      ListTag list = new ListTag();

      for (BoardQuests.Quest quest : data.board.quests) {
         boolean mine = player.getUUID().equals(quest.owner);
         if (quest.owner == null || mine) {
            CompoundTag entry = BoardData.write(quest);
            entry.remove("owner");
            entry.putBoolean("mine", mine);
            entry.putInt("seconds", mine ? (int)Math.max(0L, (quest.deadline - now) / 20L) : 0);
            Item item = item(quest.type);
            if (mine && item != null) {
               entry.putInt("done", Math.min(quest.count, NpcInteraction.count(player, item)));
            }

            list.add(entry);
         }
      }

      tag.put("quests", list);
      Net.board(player, tag);
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent event) {
      ACCESS.remove(event.getEntity().getUUID());
   }

   private static record Access(BlockPos pos, int npc) {
   }
}

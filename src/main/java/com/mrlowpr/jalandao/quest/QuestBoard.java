package com.mrlowpr.jalandao.quest;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.persistence.BoardData;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** Papan quest di sisi server. Bisa dibuka dari blok papan atau dari NPC pemberi misi. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class QuestBoard {
    public static final int OPEN_NPC = 0;
    public static final int ACCEPT = 1;
    public static final int TURN_IN = 2;
    public static final int ABANDON = 3;

    /** Dari mana pemain membuka papan; diperiksa lagi tiap aksi. */
    private record Access(BlockPos pos, int npc) {}

    private static final Map<UUID, Access> ACCESS = new HashMap<>();
    private static final Random RANDOM = new Random();
    private static int ticks;

    private QuestBoard() {}

    public static void clear() {
        ACCESS.clear();
        ticks = 0;
    }

    public static void open(ServerPlayer player, BlockPos pos) {
        ACCESS.put(player.getUUID(), new Access(pos.immutable(), -1));
        refresh(player.server);
        send(player, true);
    }

    public static void act(ServerPlayer player, int action, int value) {
        if (action == OPEN_NPC) {
            ACCESS.put(player.getUUID(), new Access(BlockPos.ZERO, value));
            if (!allowed(player)) return;
            refresh(player.server);
            send(player, true);
            return;
        }
        if (!allowed(player)) return;
        refresh(player.server);
        BoardData data = BoardData.get(player.server);
        long now = player.server.overworld().getGameTime();
        if (action == ACCEPT) {
            if (!data.board.accept(value, player.getUUID(), now, RANDOM)) {
                Cultivation.say(player, ChatFormatting.RED, "message.jalandao.board.cannot");
            }
        } else if (action == TURN_IN) {
            turnIn(player, data, value);
        } else if (action == ABANDON) {
            data.board.abandon(value, player.getUUID());
        }
        data.setDirty();
        send(player, false);
    }

    private static boolean allowed(ServerPlayer player) {
        Access access = ACCESS.get(player.getUUID());
        if (access == null || !player.isAlive()) return false;
        if (access.npc() < 0) {
            return access.pos().closerToCenterThan(player.position(), 8)
                    && player.level().getBlockState(access.pos()).is(StructureBlocks.QUEST_BOARD.get());
        }
        Entity entity = player.level().getEntity(access.npc());
        return entity instanceof CultivatorEntity npc && npc.isAlive() && npc.kind().can(NpcKind.Cap.QUEST)
                && npc.getTarget() != player && npc.distanceToSqr(player) <= 64;
    }

    private static Item item(BoardQuests.Type type) {
        return switch (type) {
            case HUNT -> null;
            case GRASS -> ModContent.SPIRIT_GRASS.get().asItem();
            case CORE -> ModContent.BEAST_CORE.get();
            case WHEAT -> Items.WHEAT;
            case STONE -> ModContent.SPIRIT_STONE.get();
        };
    }

    private static void turnIn(ServerPlayer player, BoardData data, int id) {
        BoardQuests.Quest quest = data.board.find(id);
        if (quest == null || !player.getUUID().equals(quest.owner)) return;
        Item item = item(quest.type);
        if (item == null ? quest.done < quest.count : !NpcInteraction.take(player, item, quest.count)) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.board.unfinished");
            return;
        }
        data.board.quests.remove(quest);
        give(player, new ItemStack(ModContent.GOLD_COIN.get(), quest.coins));
        if (quest.stones > 0) give(player, new ItemStack(ModContent.SPIRIT_STONE.get(), quest.stones));
        CultivationData cultivation = CultivationData.get(player);
        double progress = quest.progress * Math.max(1, cultivation.realm.gain);
        cultivation.addProgress(progress);
        Cultivation.commit(player, cultivation);
        Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.board.done", quest.coins, quest.stones);
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    public static void onKill(ServerPlayer player) {
        BoardData data = BoardData.get(player.server);
        if (data.board.onKill(player.getUUID())) data.setDirty();
    }

    /** Menjalankan giliran NPC dan memberi tahu pemain yang kalah cepat. */
    private static void refresh(MinecraftServer server) {
        BoardData data = BoardData.get(server);
        for (BoardQuests.Quest quest : data.board.update(server.overworld().getGameTime(), RANDOM)) {
            ServerPlayer owner = server.getPlayerList().getPlayer(quest.owner);
            if (owner == null) continue;
            if (quest.rival.isEmpty()) {
                Cultivation.say(owner, ChatFormatting.GRAY, "message.jalandao.board.expired");
            } else {
                Cultivation.say(owner, ChatFormatting.GOLD, "message.jalandao.board.stolen",
                        Component.translatable("npc.jalandao." + quest.rival));
            }
        }
        data.setDirty();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++ticks % 200 != 0) return;
        refresh(event.getServer());
    }

    private static void send(ServerPlayer player, boolean open) {
        BoardData data = BoardData.get(player.server);
        long now = player.server.overworld().getGameTime();
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("open", open);
        ListTag list = new ListTag();
        for (BoardQuests.Quest quest : data.board.quests) {
            boolean mine = player.getUUID().equals(quest.owner);
            if (quest.owner != null && !mine) continue;
            CompoundTag entry = BoardData.write(quest);
            entry.remove("owner");
            entry.putBoolean("mine", mine);
            entry.putInt("seconds", mine ? (int) Math.max(0, (quest.deadline - now) / 20) : 0);
            Item item = item(quest.type);
            if (mine && item != null) entry.putInt("done", Math.min(quest.count, NpcInteraction.count(player, item)));
            list.add(entry);
        }
        tag.put("quests", list);
        Net.board(player, tag);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACCESS.remove(event.getEntity().getUUID());
    }
}

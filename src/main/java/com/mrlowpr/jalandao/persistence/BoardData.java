package com.mrlowpr.jalandao.persistence;

import com.mrlowpr.jalandao.quest.BoardQuests;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Papan quest disimpan per dunia, dipakai bersama semua pemain. */
public class BoardData extends SavedData {
    private static final String NAME = "jalandao_board";
    public final BoardQuests board = new BoardQuests();

    public static BoardData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(BoardData::load, BoardData::new, NAME);
    }

    private static BoardData load(CompoundTag tag) {
        BoardData data = new BoardData();
        data.board.nextId = tag.getInt("nextId");
        data.board.nextUpdate = tag.getLong("nextUpdate");
        for (Tag raw : tag.getList("quests", Tag.TAG_COMPOUND)) {
            BoardQuests.Quest quest = read((CompoundTag) raw);
            if (quest != null) data.board.quests.add(quest);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("nextId", board.nextId);
        tag.putLong("nextUpdate", board.nextUpdate);
        ListTag list = new ListTag();
        for (BoardQuests.Quest quest : board.quests) list.add(write(quest));
        tag.put("quests", list);
        return tag;
    }

    public static CompoundTag write(BoardQuests.Quest quest) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("id", quest.id);
        tag.putString("type", quest.type.name());
        tag.putInt("count", quest.count);
        tag.putInt("coins", quest.coins);
        tag.putInt("stones", quest.stones);
        tag.putInt("progress", quest.progress);
        tag.putString("poster", quest.poster);
        if (quest.owner != null) tag.putUUID("owner", quest.owner);
        tag.putInt("done", quest.done);
        tag.putString("rival", quest.rival);
        tag.putLong("deadline", quest.deadline);
        return tag;
    }

    public static BoardQuests.Quest read(CompoundTag tag) {
        BoardQuests.Quest quest = new BoardQuests.Quest();
        try {
            quest.type = BoardQuests.Type.valueOf(tag.getString("type"));
        } catch (IllegalArgumentException e) {
            return null;
        }
        quest.id = tag.getInt("id");
        quest.count = tag.getInt("count");
        quest.coins = tag.getInt("coins");
        quest.stones = tag.getInt("stones");
        quest.progress = tag.getInt("progress");
        quest.poster = tag.getString("poster");
        if (tag.hasUUID("owner")) quest.owner = tag.getUUID("owner");
        quest.done = tag.getInt("done");
        quest.rival = tag.getString("rival");
        quest.deadline = tag.getLong("deadline");
        return quest;
    }
}

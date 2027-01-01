package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/**
 * Misi dari NPC. Keadaannya disimpan di data kultivasi pemain, per jenis NPC.
 * Misi berburu dan antar bisa diulang tiap hari game; rantai misi Ketua Sekte hanya sekali.
 */
public final class NpcQuests {
    public enum Type { KILL, DELIVER, BOSS }

    public enum Status { NONE, AVAILABLE, ACTIVE, READY, COOLDOWN, FINISHED }

    public record Quest(Type type, int count, @Nullable Supplier<Item> item, @Nullable BossKind boss, int progress,
                        Supplier<List<ItemStack>> reward) {}

    public static final long REPEAT_TICKS = 24000;

    private NpcQuests() {}

    private static Quest kill(int count, int progress, Supplier<List<ItemStack>> reward) {
        return new Quest(Type.KILL, count, null, null, progress, reward);
    }

    private static Quest deliver(Supplier<Item> item, int count, int progress, Supplier<List<ItemStack>> reward) {
        return new Quest(Type.DELIVER, count, item, null, progress, reward);
    }

    private static Quest boss(BossKind boss, int progress, Supplier<List<ItemStack>> reward) {
        return new Quest(Type.BOSS, 1, null, boss, progress, reward);
    }

    private static ItemStack stones(int count) {
        return new ItemStack(ModContent.SPIRIT_STONE.get(), count);
    }

    private static ItemStack coins(int count) {
        return new ItemStack(ModContent.GOLD_COIN.get(), count);
    }

    /** Daftar misi satu jenis NPC. Lebih dari satu berarti rantai misi. */
    public static List<Quest> of(NpcKind kind) {
        return switch (kind) {
            case PETANI -> List.of(deliver(() -> Items.WHEAT, 8, 30, () -> List.of(coins(16))));
            case PEMBURU -> List.of(kill(5, 80, () -> List.of(coins(20), new ItemStack(ModContent.BEAST_CORE.get(), 2))));
            case PENGEMBARA -> List.of(deliver(() -> ModContent.SPIRIT_GRASS.get().asItem(), 4, 120,
                    () -> List.of(stones(4), new ItemStack(ModContent.QI_PILL.get()))));
            case TABIB -> List.of(deliver(() -> ModContent.BEAST_CORE.get(), 4, 200,
                    () -> List.of(new ItemStack(ModContent.FOUNDATION_PILL.get()))));
            case PENJAGA -> List.of(kill(12, 300, () -> List.of(stones(10), new ItemStack(ModContent.QI_PILL.get(), 2))));
            case KETUA_SEKTE -> List.of(
                    boss(BossKind.TIGER, 500, () -> List.of(stones(16), new ItemStack(ModContent.TALISMAN_REMNANT.get()))),
                    boss(BossKind.REMNANT, 1500, () -> List.of(new ItemStack(ModContent.TALISMAN_DEMON.get()),
                            new ItemStack(ModContent.GOLDEN_CORE_PILL.get()))),
                    boss(BossKind.DEMON, 5000, () -> List.of(stones(64), new ItemStack(ModContent.MARROW_PILL.get()))));
            default -> List.of();
        };
    }

    private static CompoundTag state(CultivationData data, NpcKind kind) {
        CompoundTag tag = data.npc.getCompound(kind.id);
        data.npc.put(kind.id, tag);
        return tag;
    }

    /** Nomor misi dalam rantai yang sedang berlaku. */
    public static int step(CultivationData data, NpcKind kind) {
        return data.npc.getCompound(kind.id).getInt("step");
    }

    @Nullable
    public static Quest current(CultivationData data, NpcKind kind) {
        List<Quest> list = of(kind);
        if (list.isEmpty()) return null;
        int step = step(data, kind);
        return step < list.size() ? list.get(step) : null;
    }

    public static int count(CultivationData data, NpcKind kind) {
        return data.npc.getCompound(kind.id).getInt("count");
    }

    /** @param have jumlah barang yang diminta yang sedang dibawa pemain */
    public static Status status(CultivationData data, NpcKind kind, long now, int have) {
        if (of(kind).isEmpty()) return Status.NONE;
        Quest quest = current(data, kind);
        if (quest == null) return Status.FINISHED;
        CompoundTag tag = data.npc.getCompound(kind.id);
        if (!tag.getBoolean("on")) {
            return tag.getLong("next") > now && tag.getLong("next") - now <= REPEAT_TICKS ? Status.COOLDOWN : Status.AVAILABLE;
        }
        boolean done = switch (quest.type()) {
            case KILL -> tag.getInt("count") >= quest.count();
            case DELIVER -> have >= quest.count();
            case BOSS -> (data.bossMarks & quest.boss().bit()) != 0;
        };
        return done ? Status.READY : Status.ACTIVE;
    }

    public static void accept(CultivationData data, NpcKind kind) {
        CompoundTag tag = state(data, kind);
        tag.putBoolean("on", true);
        tag.putInt("count", 0);
    }

    /** Menutup misi yang sudah READY. Hadiah barang diserahkan oleh pemanggil. */
    public static void complete(CultivationData data, NpcKind kind, long now) {
        Quest quest = current(data, kind);
        if (quest == null) return;
        CompoundTag tag = state(data, kind);
        tag.putBoolean("on", false);
        tag.putInt("count", 0);
        if (quest.type() == Type.BOSS) tag.putInt("step", tag.getInt("step") + 1);
        else tag.putLong("next", now + REPEAT_TICKS);
        data.addProgress(quest.progress());
    }

    /** Satu monster dibunuh pemain. Mengembalikan true kalau ada misi berburu yang maju. */
    public static boolean onKill(CultivationData data) {
        boolean changed = false;
        for (NpcKind kind : NpcKind.values()) {
            Quest quest = current(data, kind);
            if (quest == null || quest.type() != Type.KILL) continue;
            CompoundTag tag = data.npc.getCompound(kind.id);
            if (!tag.getBoolean("on") || tag.getInt("count") >= quest.count()) continue;
            tag.putInt("count", tag.getInt("count") + 1);
            changed = true;
        }
        return changed;
    }
}

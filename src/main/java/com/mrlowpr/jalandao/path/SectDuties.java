package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Difficulty;

/**
 * Hak dan tanggung jawab anggota sekte. Tiap hari game ada satu tugas; anggota mendapat
 * bonus kultivasi, jatah pil harian, dan pangkat. Tiga hari tanpa tugas membuat hak dibekukan.
 * Pemain tanpa sekte tidak mendapat apa pun dan tidak dibebani apa pun.
 */
public final class SectDuties {
    public enum Duty {
        HUNT(5), OFFER(4), GATHER(3);

        public final int count;

        Duty(int count) {
            this.count = count;
        }
    }

    public enum Rank { OUTER, INNER, ELDER }

    public static final long DAY = 24000;
    private static final int GRACE_DAYS = 3;
    private static final int CONTRIBUTION = 10;

    private SectDuties() {}

    public static long day(long gameTime) {
        return gameTime / DAY;
    }

    public static Rank rank(int contribution) {
        return contribution >= 100 ? Rank.ELDER : contribution >= 30 ? Rank.INNER : Rank.OUTER;
    }

    public static Duty duty(long day, boolean peaceful) {
        Duty duty = Duty.values()[(int) Math.floorMod(day, (long) Duty.values().length)];
        return duty == Duty.HUNT && peaceful ? Duty.OFFER : duty;
    }

    public static Item item(Duty duty) {
        return switch (duty) {
            case HUNT -> null;
            case OFFER -> ModContent.SPIRIT_STONE.get();
            case GATHER -> ModContent.SPIRIT_GRASS.get().asItem();
        };
    }

    public static boolean suspended(CultivationData data, long gameTime) {
        return data.sect != Sect.NONE && day(gameTime) - data.dutyDoneDay > GRACE_DAYS;
    }

    public static boolean doneToday(CultivationData data, long gameTime) {
        return data.dutyDoneDay == day(gameTime) && data.dutyDay == day(gameTime);
    }

    public static int progress(CultivationData data, long gameTime) {
        return data.dutyDay == day(gameTime) ? data.dutyProgress : 0;
    }

    public static double meditationBonus(CultivationData data, long gameTime) {
        if (data.sect == Sect.NONE || suspended(data, gameTime)) return 1;
        return switch (rank(data.contribution)) {
            case OUTER -> 1.25;
            case INNER -> 1.35;
            case ELDER -> 1.5;
        };
    }

    /** Dipanggil saat bergabung: hari pertama dianggap sudah memenuhi kewajiban. */
    public static void join(CultivationData data, Sect sect, long gameTime) {
        data.sect = sect;
        data.contribution = 0;
        data.dutyProgress = 0;
        data.dutyDay = -1;
        data.dutyDoneDay = day(gameTime);
        data.stipendDay = -1;
    }

    private static void startDay(CultivationData data, long gameTime) {
        if (data.dutyDay != day(gameTime)) {
            data.dutyDay = day(gameTime);
            data.dutyProgress = 0;
        }
    }

    public static void onKill(CultivationData data, long gameTime) {
        if (data.sect == Sect.NONE || duty(day(gameTime), false) != Duty.HUNT) return;
        startDay(data, gameTime);
        if (data.dutyProgress < Duty.HUNT.count) data.dutyProgress++;
    }

    /** Menutup tugas hari ini. Mengembalikan false kalau syaratnya belum terpenuhi atau sudah selesai. */
    public static boolean complete(CultivationData data, Duty duty, int have, long gameTime) {
        if (data.sect == Sect.NONE || doneToday(data, gameTime)) return false;
        startDay(data, gameTime);
        if ((duty == Duty.HUNT ? data.dutyProgress : have) < duty.count) return false;
        data.dutyProgress = duty.count;
        data.dutyDoneDay = day(gameTime);
        data.contribution += CONTRIBUTION;
        return true;
    }

    public static void submit(ServerPlayer player) {
        CultivationData data = CultivationData.get(player);
        long now = player.level().getGameTime();
        if (data.sect == Sect.NONE) return;
        if (doneToday(data, now)) {
            Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.sect.done_already");
            return;
        }
        Duty duty = duty(day(now), player.level().getDifficulty() == Difficulty.PEACEFUL);
        Item item = item(duty);
        int have = item == null ? 0 : player.getAbilities().instabuild ? duty.count : NpcInteraction.count(player, item);
        Rank before = rank(data.contribution);
        if (!complete(data, duty, have, now)) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.sect.not_ready");
            return;
        }
        if (item != null) NpcInteraction.take(player, item, duty.count);
        Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.sect.done", CONTRIBUTION);
        Rank after = rank(data.contribution);
        if (after != before) {
            Cultivation.say(player, ChatFormatting.GOLD, "message.jalandao.sect.promoted",
                    net.minecraft.network.chat.Component.translatable("rank.jalandao." + after.ordinal()));
            give(player, new ItemStack((after == Rank.INNER ? ModContent.FOUNDATION_PILL : ModContent.GOLDEN_CORE_PILL).get()));
        }
        Cultivation.commit(player, data);
    }

    public static void stipend(ServerPlayer player) {
        CultivationData data = CultivationData.get(player);
        long now = player.level().getGameTime();
        if (data.sect == Sect.NONE) return;
        if (suspended(data, now)) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.sect.suspended");
            return;
        }
        if (data.stipendDay == day(now)) {
            Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.sect.stipend_taken");
            return;
        }
        data.stipendDay = day(now);
        int factor = rank(data.contribution).ordinal() + 1;
        give(player, new ItemStack(ModContent.QI_PILL.get(), factor));
        give(player, new ItemStack(ModContent.SPIRIT_STONE.get(), 2 * factor));
        Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.sect.stipend");
        Cultivation.commit(player, data);
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}

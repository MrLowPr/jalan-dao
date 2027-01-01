package com.mrlowpr.jalandao.alchemy;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.item.PillItem;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Tungku alkimia di sisi server. Bahan diambil saat mulai; meninggalkan tungku berarti bahan hangus. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class Alchemy {
    public static final int START = 0;
    public static final int ADD = 1;
    public static final int FAN = 2;
    public static final int CLOSE = 3;

    private static final class Table {
        final BlockPos pos;
        AlchemySession session;

        Table(BlockPos pos) {
            this.pos = pos;
        }
    }

    private static final Map<UUID, Table> TABLES = new HashMap<>();

    private Alchemy() {}

    public static void clear() {
        TABLES.clear();
    }

    public static void open(ServerPlayer player, BlockPos pos) {
        Table current = TABLES.get(player.getUUID());
        if (current == null || current.session == null) {
            current = new Table(pos.immutable());
            TABLES.put(player.getUUID(), current);
        }
        send(player, current, true);
    }

    public static void act(ServerPlayer player, int action, int value) {
        Table table = TABLES.get(player.getUUID());
        if (table == null) return;
        if (action == CLOSE) {
            if (table.session != null && table.session.outcome() == null) {
                Cultivation.say(player, ChatFormatting.RED, "message.jalandao.alchemy.abandoned");
            }
            TABLES.remove(player.getUUID());
            return;
        }
        if (!usable(player, table)) return;
        if (action == START && (table.session == null || table.session.outcome() != null)) {
            start(player, table, value);
        } else if (action == ADD && table.session != null && value >= 0 && value < PillRecipe.Ingredient.values().length) {
            table.session.add(PillRecipe.Ingredient.values()[value]);
            if (table.session.outcome() != null) finish(player, table);
            send(player, table, false);
        } else if (action == FAN && table.session != null) {
            table.session.fan(value != 0);
        }
    }

    private static void start(ServerPlayer player, Table table, int index) {
        if (index < 0 || index >= PillRecipe.values().length) return;
        PillRecipe recipe = PillRecipe.values()[index];
        for (PillRecipe.Ingredient ingredient : PillRecipe.Ingredient.values()) {
            if (!player.getAbilities().instabuild
                    && NpcInteraction.count(player, item(ingredient)) < recipe.count(ingredient)) {
                Cultivation.say(player, ChatFormatting.RED, "message.jalandao.alchemy.missing");
                return;
            }
        }
        for (PillRecipe.Ingredient ingredient : PillRecipe.Ingredient.values()) {
            NpcInteraction.take(player, item(ingredient), recipe.count(ingredient));
        }
        table.session = new AlchemySession(recipe);
        send(player, table, false);
    }

    public static Item item(PillRecipe.Ingredient ingredient) {
        return switch (ingredient) {
            case GRASS -> ModContent.SPIRIT_GRASS.get().asItem();
            case CORE -> ModContent.BEAST_CORE.get();
            case STONE -> ModContent.SPIRIT_STONE.get();
        };
    }

    private static Item pill(PillRecipe recipe) {
        return switch (recipe) {
            case QI -> ModContent.QI_PILL.get();
            case FOUNDATION -> ModContent.FOUNDATION_PILL.get();
            case CORE -> ModContent.GOLDEN_CORE_PILL.get();
        };
    }

    private static boolean usable(ServerPlayer player, Table table) {
        return player.isAlive() && table.pos.closerToCenterThan(player.position(), 8)
                && player.level().getBlockState(table.pos).is(StructureBlocks.ALCHEMY_FURNACE.get());
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Table table = TABLES.get(player.getUUID());
        if (table == null || table.session == null || table.session.outcome() != null) return;
        if (!usable(player, table)) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.alchemy.abandoned");
            TABLES.remove(player.getUUID());
            return;
        }
        if (!table.session.firing()) return;
        if (table.session.tick() != null) {
            finish(player, table);
            send(player, table, false);
        } else if (player.tickCount % 2 == 0) {
            send(player, table, false);
        }
    }

    private static void finish(ServerPlayer player, Table table) {
        AlchemySession session = table.session;
        switch (session.outcome()) {
            case PERFECT, LOW -> {
                boolean low = session.outcome() == AlchemySession.Outcome.LOW;
                ItemStack stack = new ItemStack(pill(session.recipe), low ? 1 : session.recipe.yield);
                if (low) PillItem.markLow(stack);
                if (!player.getInventory().add(stack)) player.drop(stack, false);
                Cultivation.sound(player, SoundEvents.BREWING_STAND_BREW, 1.2f);
            }
            case EXPLODED -> {
                player.serverLevel().sendParticles(ParticleTypes.EXPLOSION, table.pos.getX() + 0.5, table.pos.getY() + 1,
                        table.pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
                Cultivation.sound(player, SoundEvents.GENERIC_EXPLODE, 1f);
                player.hurt(player.damageSources().explosion(null, null), player.getMaxHealth() * 0.4f);
            }
            default -> Cultivation.sound(player, SoundEvents.FIRE_EXTINGUISH, 1f);
        }
    }

    private static void send(ServerPlayer player, Table table, boolean open) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("open", open);
        AlchemySession session = table.session;
        if (session != null) {
            tag.putInt("recipe", session.recipe.ordinal());
            tag.putInt("step", session.step());
            tag.putInt("mistakes", session.mistakes());
            tag.putBoolean("firing", session.firing());
            tag.putFloat("heat", (float) session.heat());
            tag.putFloat("zone", (float) session.zone());
            tag.putInt("remaining", session.remaining());
            if (session.outcome() != null) tag.putString("outcome", session.outcome().name());
        }
        Net.alchemy(player, tag);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        TABLES.remove(event.getEntity().getUUID());
    }
}

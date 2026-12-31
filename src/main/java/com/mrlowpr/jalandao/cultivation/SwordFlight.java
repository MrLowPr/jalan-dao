package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.Set;

/** Terbang di atas pedang: butuh Pembangunan Fondasi dan menguras Qi. */
public final class SwordFlight {
    private static final int DRAIN_PER_SECOND = 6;

    private SwordFlight() {}

    public static void toggle(ServerPlayer player) {
        CultivationData data = CultivationData.get(player);
        if (DuelManager.fighting(player)) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.duel.forbidden");
            return;
        } else if (data.swordFlight) {
            stop(player, data);
        } else if (!data.realm.atLeast(Realm.FOUNDATION)) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.flight_realm");
            return;
        } else if (data.qi < DRAIN_PER_SECOND * 2) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.no_qi");
            return;
        } else if (player.getAbilities().mayfly || player.isPassenger()) {
            return; // creative, atau terbang dari mod lain
        } else {
            if (data.meditating) Cultivation.stopMeditation(player, data, "message.jalandao.meditate_stop");
            data.swordFlight = true;
            // Client mematikan mode terbang begitu menyentuh tanah, jadi angkat sedikit dulu.
            // Posisi harus dikirim sebelum kemampuan terbang.
            if (player.onGround() && player.level().noCollision(player, player.getBoundingBox().move(0, 0.6, 0))) {
                player.teleportTo(player.getX(), player.getY() + 0.6, player.getZ());
            }
            player.fallDistance = 0;
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            Net.flight(player, true);
            Cultivation.sound(player, SoundEvents.TRIDENT_RIPTIDE_1, 1.4f);
        }
        Cultivation.commit(player, data);
    }

    public static void stop(ServerPlayer player, CultivationData data) {
        data.swordFlight = false;
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120));
        }
        Net.flight(player, false);
    }

    static void second(ServerPlayer player, CultivationData data) {
        // pakai jenis item, supaya pedang yang diberi nama atau enchant tetap dikenali
        boolean hasSword = player.getInventory().hasAnyOf(Set.of(ModContent.FLYING_SWORD.get()));
        if (player.getAbilities().flying) data.addQi(-DRAIN_PER_SECOND);
        if (!player.getAbilities().mayfly || !hasSword || !data.realm.atLeast(Realm.FOUNDATION) || data.qi <= 0) {
            stop(player, data);
            if (data.qi <= 0) Cultivation.say(player, ChatFormatting.RED, "message.jalandao.no_qi");
        }
    }
}

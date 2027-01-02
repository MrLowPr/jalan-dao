package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.ModSounds;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;

public final class SwordFlight {
   private static final int DRAIN_PER_SECOND = 6;

   private SwordFlight() {
   }

   public static void toggle(ServerPlayer player) {
      CultivationData data = CultivationData.get(player);
      if (DuelManager.fighting(player)) {
         Cultivation.say(player, ChatFormatting.RED, "message.jalandao.duel.forbidden");
      } else {
         if (data.swordFlight) {
            stop(player, data);
         } else {
            if (!data.realm.atLeast(Realm.FOUNDATION)) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.flight_realm");
               return;
            }

            if (data.qi < 12.0) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.no_qi");
               return;
            }

            if (player.getAbilities().mayfly || player.isPassenger()) {
               return;
            }

            if (data.meditating) {
               Cultivation.stopMeditation(player, data, "message.jalandao.meditate_stop");
            }

            data.swordFlight = true;
            if (player.onGround() && player.level().noCollision(player, player.getBoundingBox().move(0.0, 0.6, 0.0))) {
               player.teleportTo(player.getX(), player.getY() + 0.6, player.getZ());
            }

            player.fallDistance = 0.0F;
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            Net.flight(player, true);
            Cultivation.sound(player, (SoundEvent)ModSounds.FLIGHT.get(), 1.0F);
         }

         Cultivation.commit(player, data);
      }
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
      boolean hasSword = player.getInventory().hasAnyOf(Set.of((Item)ModContent.FLYING_SWORD.get()));
      if (player.getAbilities().flying) {
         data.addQi(-6.0);
      }

      if (!player.getAbilities().mayfly || !hasSword || !data.realm.atLeast(Realm.FOUNDATION) || data.qi <= 0.0) {
         stop(player, data);
         if (data.qi <= 0.0) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.no_qi");
         }
      }
   }
}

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

   public static void toggle(ServerPlayer var0) {
      CultivationData var1 = CultivationData.get(var0);
      if (DuelManager.fighting(var0)) {
         Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.duel.forbidden");
      } else {
         if (var1.swordFlight) {
            stop(var0, var1);
         } else {
            if (!var1.realm.atLeast(Realm.FOUNDATION)) {
               Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.flight_realm");
               return;
            }

            if (var1.qi < 12.0) {
               Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.no_qi");
               return;
            }

            if (var0.getAbilities().mayfly || var0.isPassenger()) {
               return;
            }

            if (var1.meditating) {
               Cultivation.stopMeditation(var0, var1, "message.jalandao.meditate_stop");
            }

            var1.swordFlight = true;
            if (var0.onGround() && var0.level().noCollision(var0, var0.getBoundingBox().move(0.0, 0.6, 0.0))) {
               var0.teleportTo(var0.getX(), var0.getY() + 0.6, var0.getZ());
            }

            var0.fallDistance = 0.0F;
            var0.getAbilities().mayfly = true;
            var0.getAbilities().flying = true;
            var0.onUpdateAbilities();
            Net.flight(var0, true);
            Cultivation.sound(var0, (SoundEvent)ModSounds.FLIGHT.get(), 1.0F);
         }

         Cultivation.commit(var0, var1);
      }
   }

   public static void stop(ServerPlayer var0, CultivationData var1) {
      var1.swordFlight = false;
      if (!var0.isCreative() && !var0.isSpectator()) {
         var0.getAbilities().mayfly = false;
         var0.getAbilities().flying = false;
         var0.onUpdateAbilities();
         var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120));
      }

      Net.flight(var0, false);
   }

   static void second(ServerPlayer var0, CultivationData var1) {
      boolean var2 = var0.getInventory().hasAnyOf(Set.of((Item)ModContent.FLYING_SWORD.get()));
      if (var0.getAbilities().flying) {
         var1.addQi(-6.0);
      }

      if (!var0.getAbilities().mayfly || !var2 || !var1.realm.atLeast(Realm.FOUNDATION) || var1.qi <= 0.0) {
         stop(var0, var1);
         if (var1.qi <= 0.0) {
            Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.no_qi");
         }
      }
   }
}

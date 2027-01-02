package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent.Applicable;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class RealmPassives {
   private static final String FLIGHT = "jalandaoFlight";

   private RealmPassives() {
   }

   @SubscribeEvent
   public static void tick(PlayerTickEvent event) {
      if (event.phase == Phase.END && event.player instanceof ServerPlayer player) {
         if (player.tickCount % 20 == 0 && player.isAlive() && !player.isSpectator()) {
            CultivationData data = CultivationData.get(player);
            flight(player, data.realm.atLeast(Realm.EMPEROR));
            int every = data.realm.atLeast(Realm.NASCENT) ? 40 : 200;
            if (data.realm.atLeast(Realm.CORE) && player.tickCount % every == 0 && player.getFoodData().needsFood()) {
               player.getFoodData().eat(1, 0.5F);
            }

            if (data.realm.atLeast(Realm.HEAVEN_EARTH) && player.getHealth() < player.getMaxHealth()) {
               player.heal(player.getMaxHealth() * 0.01F);
            }

            if (data.realm.atLeast(Realm.SOVEREIGN) && player.tickCount % 40 == 0) {
               for (Monster monster : player.level().getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(8.0))) {
                  monster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), player);
               }
            }
         }
      }
   }

   private static void flight(ServerPlayer player, boolean allowed) {
      if (!player.isCreative()) {
         boolean granted = player.getPersistentData().getBoolean("jalandaoFlight");
         if (allowed && !player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            player.getPersistentData().putBoolean("jalandaoFlight", true);
            Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.free_flight");
         } else if (!allowed && granted) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.getPersistentData().putBoolean("jalandaoFlight", false);
         }
      }
   }

   @SubscribeEvent
   public static void effects(Applicable event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CultivationData var5 = CultivationData.get(player);
         MobEffect effect = event.getEffectInstance().getEffect();
         boolean immune = var5.realm.atLeast(Realm.SAINT)
               && Set.of(MobEffects.BLINDNESS, MobEffects.DARKNESS, MobEffects.CONFUSION, MobEffects.WITHER, MobEffects.POISON).contains(effect)
            || var5.origin == Origin.SWAMP && effect == MobEffects.POISON;
         if (immune) {
            event.setResult(Result.DENY);
         }
      }
   }

   @SubscribeEvent
   public static void attack(LivingAttackEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            CultivationData data = CultivationData.get(player);
            if (CharacterCreation.isProtected(player)) {
               event.setCanceled(true);
            } else if (data.realm.atLeast(Realm.UNITY) && event.getSource().is(DamageTypeTags.IS_FIRE)) {
               player.heal(1.0F);
               player.clearFire();
               event.setCanceled(true);
            } else if (data.origin == Origin.SNOW && event.getSource().is(DamageTypeTags.IS_FREEZING)) {
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void hurt(LivingHurtEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CultivationData data = CultivationData.get(player);
         if (event.getSource().getEntity() != null) {
            event.setAmount(event.getAmount() * data.realm.damageTaken());
         }

         if (data.path == CultivationPath.BUDDHIST) {
            event.setAmount(event.getAmount() * 0.85F);
         }

         if (data.origin == Origin.DESERT && event.getSource().is(DamageTypeTags.IS_FIRE)) {
            event.setAmount(event.getAmount() * 0.5F);
         }
      }

      LivingEntity victim = event.getEntity();
      if (victim instanceof Monster
         && !(victim instanceof BossEntity)
         && victim.getMaxHealth() <= 100.0F
         && event.getSource().getDirectEntity() instanceof ServerPlayer attacker
         && CultivationData.get(attacker).realm.atLeast(Realm.HEAVENLY)) {
         event.setAmount(victim.getMaxHealth() * 10.0F);
      }
   }

   @SubscribeEvent
   public static void damage(LivingDamageEvent event) {
      if (event.getSource().getEntity() instanceof ServerPlayer player && event.getEntity() != player) {
         if (CultivationData.get(player).realm.atLeast(Realm.YIN_YANG)) {
            player.heal(Math.min(event.getAmount(), event.getEntity().getHealth()) * 0.1F);
         }

         return;
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void rebirth(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            CultivationData data = CultivationData.get(player);
            long now = player.level().getGameTime();
            if (data.realm.atLeast(Realm.NASCENT) && data.tribulationLeft <= 0 && (data.rebirthTime == 0L || now - data.rebirthTime >= 24000L)) {
               event.setCanceled(true);
               data.rebirthTime = Math.max(1L, now);
               data.save(player);
               player.setHealth(player.getMaxHealth() * 0.3F);
               player.clearFire();
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100));
               player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100));
               player.serverLevel().sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.4, 0.8, 0.4, 0.05);
               Cultivation.sound(player, SoundEvents.TOTEM_USE, 1.2F);
               Cultivation.say(player, ChatFormatting.LIGHT_PURPLE, "message.jalandao.rebirth");
            }
         }
      }
   }
}

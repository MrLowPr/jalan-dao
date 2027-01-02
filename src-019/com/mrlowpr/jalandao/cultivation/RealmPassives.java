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
   public static void tick(PlayerTickEvent var0) {
      if (var0.phase == Phase.END && var0.player instanceof ServerPlayer var1) {
         if (var1.tickCount % 20 == 0 && var1.isAlive() && !var1.isSpectator()) {
            CultivationData var6 = CultivationData.get(var1);
            flight(var1, var6.realm.atLeast(Realm.EMPEROR));
            int var3 = var6.realm.atLeast(Realm.NASCENT) ? 40 : 200;
            if (var6.realm.atLeast(Realm.CORE) && var1.tickCount % var3 == 0 && var1.getFoodData().needsFood()) {
               var1.getFoodData().eat(1, 0.5F);
            }

            if (var6.realm.atLeast(Realm.HEAVEN_EARTH) && var1.getHealth() < var1.getMaxHealth()) {
               var1.heal(var1.getMaxHealth() * 0.01F);
            }

            if (var6.realm.atLeast(Realm.SOVEREIGN) && var1.tickCount % 40 == 0) {
               for (Monster var5 : var1.level().getEntitiesOfClass(Monster.class, var1.getBoundingBox().inflate(8.0))) {
                  var5.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), var1);
               }
            }
         }
      }
   }

   private static void flight(ServerPlayer var0, boolean var1) {
      if (!var0.isCreative()) {
         boolean var2 = var0.getPersistentData().getBoolean("jalandaoFlight");
         if (var1 && !var0.getAbilities().mayfly) {
            var0.getAbilities().mayfly = true;
            var0.onUpdateAbilities();
            var0.getPersistentData().putBoolean("jalandaoFlight", true);
            Cultivation.say(var0, ChatFormatting.AQUA, "message.jalandao.free_flight");
         } else if (!var1 && var2) {
            var0.getAbilities().mayfly = false;
            var0.getAbilities().flying = false;
            var0.onUpdateAbilities();
            var0.getPersistentData().putBoolean("jalandaoFlight", false);
         }
      }
   }

   @SubscribeEvent
   public static void effects(Applicable var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         CultivationData var5 = CultivationData.get(var1);
         MobEffect var3 = var0.getEffectInstance().getEffect();
         boolean var4 = var5.realm.atLeast(Realm.SAINT)
               && Set.of(MobEffects.BLINDNESS, MobEffects.DARKNESS, MobEffects.CONFUSION, MobEffects.WITHER, MobEffects.POISON).contains(var3)
            || var5.origin == Origin.SWAMP && var3 == MobEffects.POISON;
         if (var4) {
            var0.setResult(Result.DENY);
         }
      }
   }

   @SubscribeEvent
   public static void attack(LivingAttackEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         if (!var0.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            CultivationData var3 = CultivationData.get(var1);
            if (CharacterCreation.isProtected(var1)) {
               var0.setCanceled(true);
            } else if (var3.realm.atLeast(Realm.UNITY) && var0.getSource().is(DamageTypeTags.IS_FIRE)) {
               var1.heal(1.0F);
               var1.clearFire();
               var0.setCanceled(true);
            } else if (var3.origin == Origin.SNOW && var0.getSource().is(DamageTypeTags.IS_FREEZING)) {
               var0.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void hurt(LivingHurtEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         CultivationData var5 = CultivationData.get(var1);
         if (var0.getSource().getEntity() != null) {
            var0.setAmount(var0.getAmount() * var5.realm.damageTaken());
         }

         if (var5.path == CultivationPath.BUDDHIST) {
            var0.setAmount(var0.getAmount() * 0.85F);
         }

         if (var5.origin == Origin.DESERT && var0.getSource().is(DamageTypeTags.IS_FIRE)) {
            var0.setAmount(var0.getAmount() * 0.5F);
         }
      }

      LivingEntity var4 = var0.getEntity();
      if (var4 instanceof Monster
         && !(var4 instanceof BossEntity)
         && var4.getMaxHealth() <= 100.0F
         && var0.getSource().getDirectEntity() instanceof ServerPlayer var6
         && CultivationData.get(var6).realm.atLeast(Realm.HEAVENLY)) {
         var0.setAmount(var4.getMaxHealth() * 10.0F);
      }
   }

   @SubscribeEvent
   public static void damage(LivingDamageEvent var0) {
      if (var0.getSource().getEntity() instanceof ServerPlayer var1 && var0.getEntity() != var1) {
         if (CultivationData.get(var1).realm.atLeast(Realm.YIN_YANG)) {
            var1.heal(Math.min(var0.getAmount(), var0.getEntity().getHealth()) * 0.1F);
         }

         return;
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void rebirth(LivingDeathEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         if (!var0.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            CultivationData var5 = CultivationData.get(var1);
            long var3 = var1.level().getGameTime();
            if (var5.realm.atLeast(Realm.NASCENT) && var5.tribulationLeft <= 0 && (var5.rebirthTime == 0L || var3 - var5.rebirthTime >= 24000L)) {
               var0.setCanceled(true);
               var5.rebirthTime = Math.max(1L, var3);
               var5.save(var1);
               var1.setHealth(var1.getMaxHealth() * 0.3F);
               var1.clearFire();
               var1.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
               var1.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100));
               var1.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100));
               var1.serverLevel().sendParticles(ParticleTypes.SOUL, var1.getX(), var1.getY() + 1.0, var1.getZ(), 60, 0.4, 0.8, 0.4, 0.05);
               Cultivation.sound(var1, SoundEvents.TOTEM_USE, 1.2F);
               Cultivation.say(var1, ChatFormatting.LIGHT_PURPLE, "message.jalandao.rebirth");
            }
         }
      }
   }
}

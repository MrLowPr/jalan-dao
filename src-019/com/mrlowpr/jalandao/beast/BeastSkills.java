package com.mrlowpr.jalandao.beast;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

final class BeastSkills {
   private BeastSkills() {
   }

   static void warn(ServerLevel var0, BeastEntity var1, Skill var2) {
      SimpleParticleType var3 = switch (var2) {
         case LIGHTNING, THUNDERSTORM -> ParticleTypes.ELECTRIC_SPARK;
         case FOXFIRE, FLAME_WING, FIRE_RAIN, DRAGON_BREATH -> ParticleTypes.FLAME;
         case FROST_BREATH, ICE_QUAKE -> ParticleTypes.SNOWFLAKE;
         case TIDAL_WAVE, WATER_SPOUT -> ParticleTypes.SPLASH;
         case HOLY_LIGHT, BLESSING -> ParticleTypes.END_ROD;
         case POISON_MIST -> ParticleTypes.SNEEZE;
         case DEVOUR, CHAOS, ILLUSION -> ParticleTypes.WITCH;
         default -> ParticleTypes.ANGRY_VILLAGER;
      };
      double var4 = (double)var1.getBbWidth() * 0.6;
      var0.sendParticles(var3, var1.getX(), var1.getY() + (double)var1.getBbHeight() * 0.7, var1.getZ(), 8, var4, 0.4, var4, 0.02);
   }

   static void strike(ServerLevel var0, BeastEntity var1, Skill var2, @Nullable LivingEntity var3) {
      float var4 = (float)var1.kind().damage;
      Vec3 var5 = var1.position();
      boolean var6 = var3 != null && var3.isAlive();
      switch (var2) {
         case LIGHTNING:
            if (var6) {
               bolt(var0, var1, var3, var4 * 1.3F);
            }
            break;
         case THUNDERSTORM:
            around(var1, (double)var2.range).stream().limit(6L).forEach(var3x -> bolt(var0, var1, var3x, var4));
            break;
         case FOXFIRE:
            if (!var6) {
               return;
            }

            line(var0, ParticleTypes.SOUL_FIRE_FLAME, var1.getEyePosition(), var3.getEyePosition());
            hit(var1, var3, var4);
            var3.setSecondsOnFire(4);
            sound(var1, SoundEvents.BLAZE_SHOOT);
            break;
         case FLAME_WING:
         case DRAGON_BREATH:
            for (LivingEntity var39 : cone(var1, var3, (double)var2.range, 0.75)) {
               hit(var1, var39, var4 * 0.9F);
               var39.setSecondsOnFire(6);
            }

            breath(var0, ParticleTypes.FLAME, var1, var3, (double)var2.range);
            sound(var1, SoundEvents.BLAZE_SHOOT);
            break;
         case FIRE_RAIN:
            for (LivingEntity var38 : around(var1, (double)var2.range)) {
               column(var0, ParticleTypes.LAVA, var38.position());
               hit(var1, var38, var4 * 0.9F);
               var38.setSecondsOnFire(5);
            }

            sound(var1, SoundEvents.FIRECHARGE_USE);
            break;
         case FROST_BREATH:
            for (LivingEntity var37 : cone(var1, var3, (double)var2.range, 0.8)) {
               hit(var1, var37, var4 * 0.8F);
               effect(var37, MobEffects.MOVEMENT_SLOWDOWN, 120, 2);
               var37.setTicksFrozen(var37.getTicksRequiredToFreeze() + 100);
            }

            breath(var0, ParticleTypes.SNOWFLAKE, var1, var3, (double)var2.range);
            sound(var1, SoundEvents.PLAYER_HURT_FREEZE);
            break;
         case ICE_QUAKE:
         case EARTHQUAKE:
            for (LivingEntity var35 : around(var1, (double)var2.range)) {
               if (var35.onGround()) {
                  hit(var1, var35, var4 * 1.1F);
                  var35.setDeltaMovement(var35.getDeltaMovement().add(0.0, 0.8, 0.0));
                  var35.hurtMarked = true;
                  if (var2 == Skill.ICE_QUAKE) {
                     effect(var35, MobEffects.MOVEMENT_SLOWDOWN, 100, 2);
                  }
               }
            }

            SimpleParticleType var23 = var2 == Skill.ICE_QUAKE ? ParticleTypes.SNOWFLAKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;

            for (byte var36 = 2; var36 <= var2.range; var36 += 2) {
               ring(var0, var23, var5.add(0.0, 0.3, 0.0), (double)var36);
            }

            sound(var1, SoundEvents.GENERIC_EXPLODE);
            break;
         case TIDAL_WAVE:
            for (LivingEntity var34 : around(var1, (double)var2.range)) {
               hit(var1, var34, var4 * 0.9F);
               push(var34, var34.position().subtract(var5).normalize(), 2.0);
               effect(var34, MobEffects.MOVEMENT_SLOWDOWN, 80, 1);
               var34.clearFire();
            }

            for (byte var21 = 2; var21 <= var2.range; var21 += 2) {
               ring(var0, ParticleTypes.SPLASH, var5, (double)var21);
            }

            sound(var1, SoundEvents.PLAYER_SPLASH_HIGH_SPEED);
            break;
         case WATER_SPOUT:
            if (!var6) {
               return;
            }

            column(var0, ParticleTypes.SPLASH, var3.position());
            hit(var1, var3, var4);
            var3.setDeltaMovement(var3.getDeltaMovement().add(0.0, 1.1, 0.0));
            var3.hurtMarked = true;
            break;
         case HOLY_LIGHT:
            if (!var6) {
               return;
            }

            column(var0, ParticleTypes.END_ROD, var3.position());
            hit(var1, var3, var4 * 1.4F);
            effect(var3, MobEffects.GLOWING, 100, 0);
            sound(var1, SoundEvents.BEACON_ACTIVATE);
            break;
         case BLESSING:
            var1.heal(var1.getMaxHealth() * 0.15F);
            burst(var0, ParticleTypes.HAPPY_VILLAGER, var5.add(0.0, 1.0, 0.0), 60, 2.0);
            sound(var1, SoundEvents.AMETHYST_BLOCK_CHIME);
            break;
         case POISON_MIST:
            Vec3 var19 = var6 ? var3.position() : var5;
            AreaEffectCloud var33 = new AreaEffectCloud(var0, var19.x, var19.y, var19.z);
            var33.setOwner(var1);
            var33.setRadius(3.5F);
            var33.setDuration(100);
            var33.setRadiusPerTick(-0.015F);
            var33.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            var0.addFreshEntity(var33);
            sound(var1, SoundEvents.SPLASH_POTION_BREAK);
            break;
         case DEVOUR:
            for (LivingEntity var32 : around(var1, (double)var2.range)) {
               push(var32, var5.subtract(var32.position()).normalize(), 1.4);
               hit(var1, var32, var4 * 0.6F);
               if (var32 instanceof ServerPlayer var41) {
                  CultivationData var10 = CultivationData.get(var41);
                  var10.addQi((double)(-var10.maxQi()) * 0.25);
                  Cultivation.commit(var41, var10);
               }

               var1.heal(var1.getMaxHealth() * 0.03F);
               line(var0, ParticleTypes.SOUL, var32.getEyePosition(), var1.getEyePosition());
            }

            sound(var1, SoundEvents.WARDEN_SONIC_CHARGE);
            break;
         case CHAOS:
            MobEffect[] var17 = new MobEffect[]{
               MobEffects.CONFUSION, MobEffects.LEVITATION, MobEffects.BLINDNESS, MobEffects.DIG_SLOWDOWN, MobEffects.WEAKNESS, MobEffects.WITHER
            };

            for (LivingEntity var40 : around(var1, (double)var2.range)) {
               effect(var40, var17[var1.getRandom().nextInt(var17.length)], 60, 0);
               hit(var1, var40, var4 * 0.7F);
               var40.randomTeleport(
                  var40.getX() + (double)var1.getRandom().nextInt(9) - 4.0,
                  var40.getY(),
                  var40.getZ() + (double)var1.getRandom().nextInt(9) - 4.0,
                  true
               );
            }

            burst(var0, ParticleTypes.REVERSE_PORTAL, var5.add(0.0, 2.0, 0.0), 150, 4.0);
            sound(var1, SoundEvents.ENDERMAN_SCREAM);
            break;
         case ILLUSION:
            if (!var6) {
               return;
            }

            effect(var3, MobEffects.BLINDNESS, 60, 0);
            effect(var3, MobEffects.CONFUSION, 140, 0);
            burst(var0, ParticleTypes.WITCH, var5.add(0.0, 1.0, 0.0), 40, 1.0);
            double var16 = var1.getRandom().nextDouble() * Math.PI * 2.0;
            var1.randomTeleport(var3.getX() + Math.cos(var16) * 5.0, var3.getY(), var3.getZ() + Math.sin(var16) * 5.0, true);
            sound(var1, SoundEvents.ILLUSIONER_MIRROR_MOVE);
            break;
         case LUNGE:
         case DIVE:
            if (!var6) {
               return;
            }

            Vec3 var15 = var3.position().subtract(var5).normalize().scale(var2 == Skill.DIVE ? 1.6 : 1.1);
            var1.setDeltaMovement(var15.x, var2 == Skill.DIVE ? var15.y : 0.4, var15.z);
            var1.hurtMarked = true;
            if (var1.distanceTo(var3) < 5.0F + var1.getBbWidth()) {
               hit(var1, var3, var4);
            }

            sound(var1, SoundEvents.PLAYER_ATTACK_SWEEP);
            break;
         case CHARGE:
            if (!var6) {
               return;
            }

            Vec3 var14 = var3.position().subtract(var5).multiply(1.0, 0.0, 1.0).normalize();
            var1.setDeltaMovement(var14.x * 1.8, 0.2, var14.z * 1.8);
            var1.hurtMarked = true;

            for (LivingEntity var9 : along(var1, var14, (double)Math.min((float)var2.range, var1.distanceTo(var3) + 2.0F), (double)var1.getBbWidth())) {
               hit(var1, var9, var4 * 1.2F);
               push(var9, var14, 1.3);
            }

            sound(var1, SoundEvents.RAVAGER_ROAR);
            break;
         case WIND_BURST:
            for (LivingEntity var29 : around(var1, (double)var2.range)) {
               hit(var1, var29, var4 * 0.8F);
               push(var29, var29.position().subtract(var5).normalize(), 1.6);
            }

            burst(var0, ParticleTypes.CLOUD, var5.add(0.0, 1.0, 0.0), 60, (double)var2.range / 2.0);
            sound(var1, SoundEvents.PHANTOM_FLAP);
            break;
         case ROAR:
            for (LivingEntity var28 : around(var1, (double)var2.range)) {
               effect(var28, MobEffects.WEAKNESS, 160, 0);
               effect(var28, MobEffects.MOVEMENT_SLOWDOWN, 60, 1);
            }

            effect(var1, MobEffects.DAMAGE_BOOST, 160, 0);
            burst(var0, ParticleTypes.SONIC_BOOM, var5.add(0.0, (double)(var1.getBbHeight() / 2.0F), 0.0), 3, 1.0);
            sound(var1, SoundEvents.RAVAGER_ROAR);
            break;
         case WING_BLADES:
            for (LivingEntity var27 : cone(var1, var3, (double)var2.range, 0.7)) {
               hit(var1, var27, var4);
            }

            ring(var0, ParticleTypes.SWEEP_ATTACK, var5.add(0.0, 1.0, 0.0), 3.0);
            sound(var1, SoundEvents.TRIDENT_THROW);
            break;
         case SAND_BURY:
            for (LivingEntity var8 : around(var1, (double)var2.range)) {
               effect(var8, MobEffects.MOVEMENT_SLOWDOWN, 80, 3);
               effect(var8, MobEffects.BLINDNESS, 40, 0);
               hit(var1, var8, var4 * 0.7F);
               burst(var0, ParticleTypes.POOF, var8.position(), 20, 0.5);
            }

            sound(var1, SoundEvents.SAND_BREAK);
            break;
         case SHELL:
            var1.shield(120);
            burst(var0, ParticleTypes.ENCHANTED_HIT, var5.add(0.0, 1.0, 0.0), 60, (double)(var1.getBbWidth() / 2.0F));
            sound(var1, SoundEvents.SHIELD_BLOCK);
      }
   }

   private static boolean prey(BeastEntity var0, LivingEntity var1) {
      if (var1 == var0 || !var1.isAlive() || var1 instanceof BeastEntity) {
         return false;
      } else {
         return var1 instanceof Player var2 ? !var2.isCreative() && !var2.isSpectator() : var1 instanceof CultivatorEntity || var1 == var0.getTarget();
      }
   }

   private static List<LivingEntity> around(BeastEntity var0, double var1) {
      double var3 = var1 + (double)(var0.getBbWidth() / 2.0F);
      return var0.level()
         .getEntitiesOfClass(
            LivingEntity.class,
            var0.getBoundingBox().inflate(var3),
            var3x -> prey(var0, var3x) && (double)var0.distanceTo(var3x) <= var3 + 1.0 && var0.hasLineOfSight(var3x)
         );
   }

   private static List<LivingEntity> cone(BeastEntity var0, @Nullable LivingEntity var1, double var2, double var4) {
      Vec3 var6 = var1 != null ? var1.position().subtract(var0.position()).normalize() : var0.getLookAngle();
      return around(var0, var2).stream().filter(var4x -> var4x.position().subtract(var0.position()).normalize().dot(var6) >= var4).toList();
   }

   private static List<LivingEntity> along(BeastEntity var0, Vec3 var1, double var2, double var4) {
      return around(var0, var2).stream().filter(var4x -> {
         Vec3 var5 = var4x.position().subtract(var0.position());
         double var6 = var5.dot(var1);
         return var6 > 0.0 && var5.subtract(var1.scale(var6)).horizontalDistance() < var4 / 2.0 + 1.0;
      }).toList();
   }

   private static void hit(BeastEntity var0, LivingEntity var1, float var2) {
      var1.hurt(var0.damageSources().mobAttack(var0), var2);
   }

   private static void push(LivingEntity var0, Vec3 var1, double var2) {
      var0.setDeltaMovement(var0.getDeltaMovement().add(var1.x * var2, 0.4, var1.z * var2));
      var0.hurtMarked = true;
   }

   private static void effect(LivingEntity var0, MobEffect var1, int var2, int var3) {
      var0.addEffect(new MobEffectInstance(var1, var2, var3));
   }

   private static void bolt(ServerLevel var0, BeastEntity var1, LivingEntity var2, float var3) {
      LightningBolt var4 = (LightningBolt)EntityType.LIGHTNING_BOLT.create(var0);
      if (var4 != null) {
         var4.moveTo(var2.position());
         var4.setVisualOnly(true);
         var0.addFreshEntity(var4);
      }

      hit(var1, var2, var3);
   }

   private static void sound(BeastEntity var0, SoundEvent var1) {
      var0.playSound(var1, 1.6F, 0.9F);
   }

   private static void burst(ServerLevel var0, ParticleOptions var1, Vec3 var2, int var3, double var4) {
      var0.sendParticles(var1, var2.x, var2.y, var2.z, var3, var4, var4 / 2.0, var4, 0.02);
   }

   private static void ring(ServerLevel var0, ParticleOptions var1, Vec3 var2, double var3) {
      for (int var5 = 0; (double)var5 < var3 * 6.0; var5++) {
         double var6 = (double)var5 / (var3 * 6.0) * Math.PI * 2.0;
         var0.sendParticles(var1, var2.x + Math.cos(var6) * var3, var2.y + 0.2, var2.z + Math.sin(var6) * var3, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   private static void column(ServerLevel var0, ParticleOptions var1, Vec3 var2) {
      for (int var3 = 0; var3 < 8; var3++) {
         var0.sendParticles(var1, var2.x, var2.y + (double)var3 * 0.6, var2.z, 4, 0.25, 0.2, 0.25, 0.0);
      }
   }

   private static void line(ServerLevel var0, ParticleOptions var1, Vec3 var2, Vec3 var3) {
      for (int var4 = 0; var4 <= 20; var4++) {
         Vec3 var5 = var2.lerp(var3, (double)var4 / 20.0);
         var0.sendParticles(var1, var5.x, var5.y, var5.z, 2, 0.1, 0.1, 0.1, 0.0);
      }
   }

   private static void breath(ServerLevel var0, ParticleOptions var1, BeastEntity var2, @Nullable LivingEntity var3, double var4) {
      Vec3 var6 = var2.getEyePosition();
      Vec3 var7 = var3 != null ? var3.getEyePosition().subtract(var6).normalize() : var2.getLookAngle();

      for (int var8 = 1; (double)var8 <= var4; var8++) {
         Vec3 var9 = var6.add(var7.scale((double)var8));
         var0.sendParticles(var1, var9.x, var9.y, var9.z, 6, (double)var8 * 0.08, (double)var8 * 0.08, (double)var8 * 0.08, 0.01);
      }
   }
}

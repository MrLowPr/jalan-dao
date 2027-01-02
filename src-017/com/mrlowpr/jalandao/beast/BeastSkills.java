package com.mrlowpr.jalandao.beast;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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

   static void warn(ServerLevel level, BeastEntity beast, Skill skill) {
      ParticleOptions particle = switch (skill) {
         case LIGHTNING, THUNDERSTORM -> ParticleTypes.ELECTRIC_SPARK;
         case FOXFIRE, FLAME_WING, FIRE_RAIN, DRAGON_BREATH -> ParticleTypes.FLAME;
         case FROST_BREATH, ICE_QUAKE -> ParticleTypes.SNOWFLAKE;
         case TIDAL_WAVE, WATER_SPOUT -> ParticleTypes.SPLASH;
         case HOLY_LIGHT, BLESSING -> ParticleTypes.END_ROD;
         case POISON_MIST -> ParticleTypes.SNEEZE;
         case DEVOUR, CHAOS, ILLUSION -> ParticleTypes.WITCH;
         default -> ParticleTypes.ANGRY_VILLAGER;
      };
      double w = (double)beast.getBbWidth() * 0.6;
      level.sendParticles(particle, beast.getX(), beast.getY() + (double)beast.getBbHeight() * 0.7, beast.getZ(), 8, w, 0.4, w, 0.02);
   }

   static void strike(ServerLevel level, BeastEntity beast, Skill skill, @Nullable LivingEntity target) {
      float power = (float)beast.kind().damage;
      Vec3 at = beast.position();
      boolean seen = target != null && target.isAlive();
      switch (skill) {
         case LIGHTNING:
            if (seen) {
               bolt(level, beast, target, power * 1.3F);
            }
            break;
         case THUNDERSTORM:
            around(beast, (double)skill.range).stream().limit(6L).forEach(v -> bolt(level, beast, v, power));
            break;
         case FOXFIRE:
            if (!seen) {
               return;
            }

            line(level, ParticleTypes.SOUL_FIRE_FLAME, beast.getEyePosition(), target.getEyePosition());
            hit(beast, target, power);
            target.setSecondsOnFire(4);
            sound(beast, SoundEvents.BLAZE_SHOOT);
            break;
         case FLAME_WING:
         case DRAGON_BREATH:
            for (LivingEntity victim : cone(beast, target, (double)skill.range, 0.75)) {
               hit(beast, victim, power * 0.9F);
               victim.setSecondsOnFire(6);
            }

            breath(level, ParticleTypes.FLAME, beast, target, (double)skill.range);
            sound(beast, SoundEvents.BLAZE_SHOOT);
            break;
         case FIRE_RAIN:
            for (LivingEntity victim : around(beast, (double)skill.range)) {
               column(level, ParticleTypes.LAVA, victim.position());
               hit(beast, victim, power * 0.9F);
               victim.setSecondsOnFire(5);
            }

            sound(beast, SoundEvents.FIRECHARGE_USE);
            break;
         case FROST_BREATH:
            for (LivingEntity victimx : cone(beast, target, (double)skill.range, 0.8)) {
               hit(beast, victimx, power * 0.8F);
               effect(victimx, MobEffects.MOVEMENT_SLOWDOWN, 120, 2);
               victimx.setTicksFrozen(victimx.getTicksRequiredToFreeze() + 100);
            }

            breath(level, ParticleTypes.SNOWFLAKE, beast, target, (double)skill.range);
            sound(beast, SoundEvents.PLAYER_HURT_FREEZE);
            break;
         case ICE_QUAKE:
         case EARTHQUAKE:
            for (LivingEntity victim : around(beast, (double)skill.range)) {
               if (victim.onGround()) {
                  hit(beast, victim, power * 1.1F);
                  victim.setDeltaMovement(victim.getDeltaMovement().add(0.0, 0.8, 0.0));
                  victim.hurtMarked = true;
                  if (skill == Skill.ICE_QUAKE) {
                     effect(victim, MobEffects.MOVEMENT_SLOWDOWN, 100, 2);
                  }
               }
            }

            ParticleOptions dust = skill == Skill.ICE_QUAKE ? ParticleTypes.SNOWFLAKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;

            for (int r = 2; r <= skill.range; r += 2) {
               ring(level, dust, at.add(0.0, 0.3, 0.0), (double)r);
            }

            sound(beast, SoundEvents.GENERIC_EXPLODE);
            break;
         case TIDAL_WAVE:
            for (LivingEntity victimx : around(beast, (double)skill.range)) {
               hit(beast, victimx, power * 0.9F);
               push(victimx, victimx.position().subtract(at).normalize(), 2.0);
               effect(victimx, MobEffects.MOVEMENT_SLOWDOWN, 80, 1);
               victimx.clearFire();
            }

            for (int r = 2; r <= skill.range; r += 2) {
               ring(level, ParticleTypes.SPLASH, at, (double)r);
            }

            sound(beast, SoundEvents.PLAYER_SPLASH_HIGH_SPEED);
            break;
         case WATER_SPOUT:
            if (!seen) {
               return;
            }

            column(level, ParticleTypes.SPLASH, target.position());
            hit(beast, target, power);
            target.setDeltaMovement(target.getDeltaMovement().add(0.0, 1.1, 0.0));
            target.hurtMarked = true;
            break;
         case HOLY_LIGHT:
            if (!seen) {
               return;
            }

            column(level, ParticleTypes.END_ROD, target.position());
            hit(beast, target, power * 1.4F);
            effect(target, MobEffects.GLOWING, 100, 0);
            sound(beast, SoundEvents.BEACON_ACTIVATE);
            break;
         case BLESSING:
            beast.heal(beast.getMaxHealth() * 0.15F);
            burst(level, ParticleTypes.HAPPY_VILLAGER, at.add(0.0, 1.0, 0.0), 60, 2.0);
            sound(beast, SoundEvents.AMETHYST_BLOCK_CHIME);
            break;
         case POISON_MIST:
            Vec3 spot = seen ? target.position() : at;
            AreaEffectCloud cloud = new AreaEffectCloud(level, spot.x, spot.y, spot.z);
            cloud.setOwner(beast);
            cloud.setRadius(3.5F);
            cloud.setDuration(100);
            cloud.setRadiusPerTick(-0.015F);
            cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            level.addFreshEntity(cloud);
            sound(beast, SoundEvents.SPLASH_POTION_BREAK);
            break;
         case DEVOUR:
            for (LivingEntity victim : around(beast, (double)skill.range)) {
               push(victim, at.subtract(victim.position()).normalize(), 1.4);
               hit(beast, victim, power * 0.6F);
               if (victim instanceof ServerPlayer player) {
                  CultivationData data = CultivationData.get(player);
                  data.addQi((double)(-data.maxQi()) * 0.25);
                  Cultivation.commit(player, data);
               }

               beast.heal(beast.getMaxHealth() * 0.03F);
               line(level, ParticleTypes.SOUL, victim.getEyePosition(), beast.getEyePosition());
            }

            sound(beast, SoundEvents.WARDEN_SONIC_CHARGE);
            break;
         case CHAOS:
            MobEffect[] curses = new MobEffect[]{
               MobEffects.CONFUSION, MobEffects.LEVITATION, MobEffects.BLINDNESS, MobEffects.DIG_SLOWDOWN, MobEffects.WEAKNESS, MobEffects.WITHER
            };

            for (LivingEntity victim : around(beast, (double)skill.range)) {
               effect(victim, curses[beast.getRandom().nextInt(curses.length)], 60, 0);
               hit(beast, victim, power * 0.7F);
               victim.randomTeleport(
                  victim.getX() + (double)beast.getRandom().nextInt(9) - 4.0,
                  victim.getY(),
                  victim.getZ() + (double)beast.getRandom().nextInt(9) - 4.0,
                  true
               );
            }

            burst(level, ParticleTypes.REVERSE_PORTAL, at.add(0.0, 2.0, 0.0), 150, 4.0);
            sound(beast, SoundEvents.ENDERMAN_SCREAM);
            break;
         case ILLUSION:
            if (!seen) {
               return;
            }

            effect(target, MobEffects.BLINDNESS, 60, 0);
            effect(target, MobEffects.CONFUSION, 140, 0);
            burst(level, ParticleTypes.WITCH, at.add(0.0, 1.0, 0.0), 40, 1.0);
            double angle = beast.getRandom().nextDouble() * Math.PI * 2.0;
            beast.randomTeleport(target.getX() + Math.cos(angle) * 5.0, target.getY(), target.getZ() + Math.sin(angle) * 5.0, true);
            sound(beast, SoundEvents.ILLUSIONER_MIRROR_MOVE);
            break;
         case LUNGE:
         case DIVE:
            if (!seen) {
               return;
            }

            Vec3 to = target.position().subtract(at).normalize().scale(skill == Skill.DIVE ? 1.6 : 1.1);
            beast.setDeltaMovement(to.x, skill == Skill.DIVE ? to.y : 0.4, to.z);
            beast.hurtMarked = true;
            if (beast.distanceTo(target) < 5.0F + beast.getBbWidth()) {
               hit(beast, target, power);
            }

            sound(beast, SoundEvents.PLAYER_ATTACK_SWEEP);
            break;
         case CHARGE:
            if (!seen) {
               return;
            }

            Vec3 to = target.position().subtract(at).multiply(1.0, 0.0, 1.0).normalize();
            beast.setDeltaMovement(to.x * 1.8, 0.2, to.z * 1.8);
            beast.hurtMarked = true;

            for (LivingEntity victimx : along(beast, to, (double)Math.min((float)skill.range, beast.distanceTo(target) + 2.0F), (double)beast.getBbWidth())) {
               hit(beast, victimx, power * 1.2F);
               push(victimx, to, 1.3);
            }

            sound(beast, SoundEvents.RAVAGER_ROAR);
            break;
         case WIND_BURST:
            for (LivingEntity victimx : around(beast, (double)skill.range)) {
               hit(beast, victimx, power * 0.8F);
               push(victimx, victimx.position().subtract(at).normalize(), 1.6);
            }

            burst(level, ParticleTypes.CLOUD, at.add(0.0, 1.0, 0.0), 60, (double)skill.range / 2.0);
            sound(beast, SoundEvents.PHANTOM_FLAP);
            break;
         case ROAR:
            for (LivingEntity victimx : around(beast, (double)skill.range)) {
               effect(victimx, MobEffects.WEAKNESS, 160, 0);
               effect(victimx, MobEffects.MOVEMENT_SLOWDOWN, 60, 1);
            }

            effect(beast, MobEffects.DAMAGE_BOOST, 160, 0);
            burst(level, ParticleTypes.SONIC_BOOM, at.add(0.0, (double)(beast.getBbHeight() / 2.0F), 0.0), 3, 1.0);
            sound(beast, SoundEvents.RAVAGER_ROAR);
            break;
         case WING_BLADES:
            for (LivingEntity victimx : cone(beast, target, (double)skill.range, 0.7)) {
               hit(beast, victimx, power);
            }

            ring(level, ParticleTypes.SWEEP_ATTACK, at.add(0.0, 1.0, 0.0), 3.0);
            sound(beast, SoundEvents.TRIDENT_THROW);
            break;
         case SAND_BURY:
            for (LivingEntity victimx : around(beast, (double)skill.range)) {
               effect(victimx, MobEffects.MOVEMENT_SLOWDOWN, 80, 3);
               effect(victimx, MobEffects.BLINDNESS, 40, 0);
               hit(beast, victimx, power * 0.7F);
               burst(level, ParticleTypes.POOF, victimx.position(), 20, 0.5);
            }

            sound(beast, SoundEvents.SAND_BREAK);
            break;
         case SHELL:
            beast.shield(120);
            burst(level, ParticleTypes.ENCHANTED_HIT, at.add(0.0, 1.0, 0.0), 60, (double)(beast.getBbWidth() / 2.0F));
            sound(beast, SoundEvents.SHIELD_BLOCK);
      }
   }

   private static boolean prey(BeastEntity beast, LivingEntity entity) {
      if (entity == beast || !entity.isAlive() || entity instanceof BeastEntity) {
         return false;
      } else {
         return entity instanceof Player player ? !player.isCreative() && !player.isSpectator() : entity instanceof CultivatorEntity || entity == beast.getTarget();
      }
   }

   private static List<LivingEntity> around(BeastEntity beast, double radius) {
      double reach = radius + (double)(beast.getBbWidth() / 2.0F);
      return beast.level()
         .getEntitiesOfClass(LivingEntity.class, beast.getBoundingBox().inflate(reach), e -> prey(beast, e) && (double)beast.distanceTo(e) <= reach + 1.0 && beast.hasLineOfSight(e));
   }

   private static List<LivingEntity> cone(BeastEntity beast, @Nullable LivingEntity target, double range, double minDot) {
      Vec3 aim = target != null ? target.position().subtract(beast.position()).normalize() : beast.getLookAngle();
      return around(beast, range).stream().filter(e -> e.position().subtract(beast.position()).normalize().dot(aim) >= minDot).toList();
   }

   private static List<LivingEntity> along(BeastEntity beast, Vec3 direction, double length, double width) {
      return around(beast, length).stream().filter(e -> {
         Vec3 to = e.position().subtract(beast.position());
         double forward = to.dot(direction);
         return forward > 0.0 && to.subtract(direction.scale(forward)).horizontalDistance() < width / 2.0 + 1.0;
      }).toList();
   }

   private static void hit(BeastEntity beast, LivingEntity victim, float amount) {
      victim.hurt(beast.damageSources().mobAttack(beast), amount);
   }

   private static void push(LivingEntity victim, Vec3 direction, double strength) {
      victim.setDeltaMovement(victim.getDeltaMovement().add(direction.x * strength, 0.4, direction.z * strength));
      victim.hurtMarked = true;
   }

   private static void effect(LivingEntity victim, MobEffect effect, int ticks, int level) {
      victim.addEffect(new MobEffectInstance(effect, ticks, level));
   }

   private static void bolt(ServerLevel level, BeastEntity beast, LivingEntity victim, float amount) {
      LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
      if (bolt != null) {
         bolt.moveTo(victim.position());
         bolt.setVisualOnly(true);
         level.addFreshEntity(bolt);
      }

      hit(beast, victim, amount);
   }

   private static void sound(BeastEntity beast, SoundEvent sound) {
      beast.playSound(sound, 1.6F, 0.9F);
   }

   private static void burst(ServerLevel level, ParticleOptions particle, Vec3 at, int count, double spread) {
      level.sendParticles(particle, at.x, at.y, at.z, count, spread, spread / 2.0, spread, 0.02);
   }

   private static void ring(ServerLevel level, ParticleOptions particle, Vec3 center, double radius) {
      for (int i = 0; (double)i < radius * 6.0; i++) {
         double a = (double)i / (radius * 6.0) * Math.PI * 2.0;
         level.sendParticles(particle, center.x + Math.cos(a) * radius, center.y + 0.2, center.z + Math.sin(a) * radius, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   private static void column(ServerLevel level, ParticleOptions particle, Vec3 at) {
      for (int y = 0; y < 8; y++) {
         level.sendParticles(particle, at.x, at.y + (double)y * 0.6, at.z, 4, 0.25, 0.2, 0.25, 0.0);
      }
   }

   private static void line(ServerLevel level, ParticleOptions particle, Vec3 from, Vec3 to) {
      for (int i = 0; i <= 20; i++) {
         Vec3 p = from.lerp(to, (double)i / 20.0);
         level.sendParticles(particle, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.0);
      }
   }

   private static void breath(ServerLevel level, ParticleOptions particle, BeastEntity beast, @Nullable LivingEntity target, double range) {
      Vec3 from = beast.getEyePosition();
      Vec3 aim = target != null ? target.getEyePosition().subtract(from).normalize() : beast.getLookAngle();

      for (int i = 1; (double)i <= range; i++) {
         Vec3 p = from.add(aim.scale((double)i));
         level.sendParticles(particle, p.x, p.y, p.z, 6, (double)i * 0.08, (double)i * 0.08, (double)i * 0.08, 0.01);
      }
   }
}

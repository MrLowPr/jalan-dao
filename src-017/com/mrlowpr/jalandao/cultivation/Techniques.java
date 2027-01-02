package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.npc.CultivatorEntity;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Techniques {
   private static final Map<UUID, Map<Technique, Long>> COOLDOWNS = new HashMap<>();

   private Techniques() {
   }

   public static void clearCooldowns() {
      COOLDOWNS.clear();
   }

   public static void cycle(ServerPlayer player) {
      CultivationData data = CultivationData.get(player);
      List<Technique> list = data.techniques();
      if (list.isEmpty()) {
         Cultivation.say(player, ChatFormatting.RED, "message.jalandao.no_technique");
      } else {
         data.technique = Math.floorMod(data.technique + 1, list.size());
         player.displayClientMessage(Component.translatable(data.selectedTechnique().key()).withStyle(ChatFormatting.AQUA), true);
         Cultivation.commit(player, data);
      }
   }

   public static void cast(ServerPlayer player) {
      CultivationData data = CultivationData.get(player);
      Technique technique = data.selectedTechnique();
      if (technique == null) {
         Cultivation.say(player, ChatFormatting.RED, "message.jalandao.no_technique");
      } else {
         long now = player.level().getGameTime();
         Map<Technique, Long> cooldowns = COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new HashMap<>());
         long readyAt = cooldowns.getOrDefault(technique, 0L);
         if (now < readyAt && readyAt - now <= (long)technique.cooldown) {
            player.displayClientMessage(Component.translatable("message.jalandao.cooldown", new Object[]{(readyAt - now) / 20L + 1L}), true);
         } else {
            boolean free = player.getAbilities().instabuild;
            if (!free && data.qi < (double)technique.cost) {
               player.displayClientMessage(Component.translatable("message.jalandao.no_qi").withStyle(ChatFormatting.RED), true);
            } else {
               if (!free) {
                  data.addQi((double)(-technique.cost));
               }

               cooldowns.put(technique, now + (long)(data.realm.atLeast(Realm.SUPREME) ? technique.cooldown / 2 : technique.cooldown));
               perform(player, data, technique);
               Cultivation.commit(player, data);
            }
         }
      }
   }

   public static boolean useArtifact(ServerPlayer player, Techniques.Artifact artifact) {
      CultivationData data = CultivationData.get(player);
      boolean free = player.getAbilities().instabuild;
      if (!free && data.qi < (double)artifact.cost) {
         player.displayClientMessage(Component.translatable("message.jalandao.no_qi").withStyle(ChatFormatting.RED), true);
         return false;
      } else {
         if (!free) {
            data.addQi((double)(-artifact.cost));
         }

         ServerLevel level = (ServerLevel)player.level();
         float power = (float)(4.0 + data.realm.power(data.stage) * 4.0);
         switch (artifact) {
            case CLAW:
               Vec3 look = player.getLookAngle();
               beam(player, 7.0, 1.2, ParticleTypes.SWEEP_ATTACK, targetx -> hit(player, targetx, power + 3.0F));
               player.setDeltaMovement(look.x * 1.6, Math.max(0.2, look.y), look.z * 1.6);
               player.hurtMarked = true;
               player.fallDistance = 0.0F;
               Cultivation.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F);
               break;
            case SOUL:
               beam(player, 16.0, 0.8, ParticleTypes.SOUL_FIRE_FLAME, targetx -> hit(player, targetx, power * 1.3F + 4.0F));
               Cultivation.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F);
               break;
            case PEARL:
               float healed = 0.0F;

               for (LivingEntity target : around(player, 6.0)) {
                  hit(player, target, power);
                  healed += power * 0.3F;
                  level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(), 12, 0.3, 0.4, 0.3, 0.1);
               }

               if (healed > 0.0F) {
                  player.heal(Math.min(healed, player.getMaxHealth() * 0.4F));
               }

               ring(level, player, 4.0, ParticleTypes.CRIMSON_SPORE);
               Cultivation.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5F);
         }

         Cultivation.commit(player, data);
         return true;
      }
   }

   private static void perform(ServerPlayer player, CultivationData data, Technique technique) {
      ServerLevel level = (ServerLevel)player.level();
      float power = (float)(4.0 + data.realm.power(data.stage) * 4.0);
      switch (technique) {
         case SWORD_QI:
            beam(player, 14.0, 0.9, ParticleTypes.SWEEP_ATTACK, targetx -> hit(player, targetx, power + 2.0F));
            Cultivation.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F);
            break;
         case CLOUD_STEP:
            dash(player, 2.2, 0.25);
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60));
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 30, 0.3, 0.3, 0.3, 0.05);
            Cultivation.sound(player, SoundEvents.PHANTOM_FLAP, 1.5F);
            break;
         case TRIGRAM:
            for (LivingEntity targetx : around(player, 7.0)) {
               hit(player, targetx, power);
               push(player, targetx, 1.8);
            }

            for (LivingEntity friend : friends(player, 7.0)) {
               friend.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
               friend.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
            }

            ring(level, player, 3.0, ParticleTypes.END_ROD);
            ring(level, player, 6.0, ParticleTypes.ENCHANT);
            Cultivation.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F);
            break;
         case QI_BARRIER:
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(data)));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 0));
            ring(level, player, 1.2, ParticleTypes.END_ROD);
            Cultivation.sound(player, SoundEvents.BEACON_ACTIVATE, 1.4F);
            break;
         case SUN_SWORD:
            beam(player, 24.0, 1.6, ParticleTypes.END_ROD, targetx -> {
               targetx.setSecondsOnFire(4);
               hit(player, targetx, power * (targetx.getMobType() == MobType.UNDEAD ? 3.0F : 2.0F));
            });
            Cultivation.sound(player, SoundEvents.BEACON_DEACTIVATE, 1.6F);
            break;
         case BLOOD_CLAW:
            float drained = 0.0F;

            for (LivingEntity target : cone(player, 5.0, 0.6)) {
               hit(player, target, power + 1.0F);
               drained += power * 0.35F;
               level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(), 10, 0.3, 0.4, 0.3, 0.1);
            }

            if (drained > 0.0F) {
               player.heal(Math.min(drained, player.getMaxHealth() * 0.2F));
            }

            beam(player, 4.0, 0.5, ParticleTypes.CRIMSON_SPORE, targetx -> {
            });
            Cultivation.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F);
            break;
         case SHADOW_STEP:
            level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.3, 0.6, 0.3, 0.02);
            LivingEntity prey = cone(player, 16.0, 0.96).stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
            Vec3 to = null;
            if (prey != null) {
               Vec3 behind = Vec3.directionFromRotation(0.0F, prey.getYRot()).scale(-1.6);
               to = free(player, prey.position().add(behind));
            }

            for (double d = 8.0; to == null && d >= 2.0; d--) {
               to = free(player, player.position().add(player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize().scale(d)));
            }

            if (to != null) {
               player.teleportTo(to.x, to.y, to.z);
               player.fallDistance = 0.0F;
            }

            Cultivation.sound(player, SoundEvents.ENDERMAN_TELEPORT, 0.7F);
            break;
         case CORPSE_MIST:
            for (LivingEntity targetx : around(player, 7.0)) {
               hit(player, targetx, power * 0.5F);
               targetx.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 1), player);
               targetx.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), player);
            }

            ring(level, player, 3.0, ParticleTypes.SQUID_INK);
            ring(level, player, 5.0, ParticleTypes.WARPED_SPORE);
            Cultivation.sound(player, SoundEvents.WITHER_AMBIENT, 1.4F);
            break;
         case BLOOD_BODY:
            player.setHealth(Math.max(1.0F, player.getHealth() - player.getMaxHealth() * 0.2F));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 1));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.4, 0.8, 0.4, 0.0);
            Cultivation.sound(player, SoundEvents.RAVAGER_ROAR, 1.4F);
            break;
         case SOUL_DEVOUR:
            int eaten = 0;

            for (LivingEntity target : around(player, 8.0)) {
               hit(player, target, power * 1.4F);
               eaten++;
               level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY(0.5), target.getZ(), 15, 0.3, 0.5, 0.3, 0.05);
            }

            if (eaten > 0) {
               player.heal(Math.min((float)eaten * power * 0.4F, player.getMaxHealth() * 0.5F));
               data.addQi((double)(eaten * 15));
            }

            ring(level, player, 6.0, ParticleTypes.SOUL_FIRE_FLAME);
            Cultivation.sound(player, SoundEvents.WARDEN_SONIC_CHARGE, 1.3F);
            break;
         case VENOM_NEEDLE:
            beam(player, 18.0, 0.6, ParticleTypes.CRIT, targetx -> {
               hit(player, targetx, power);
               targetx.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), player);
            });
            Cultivation.sound(player, SoundEvents.ARROW_SHOOT, 1.8F);
            break;
         case EEL_LEAP: {
            Vec3 look = player.getLookAngle();
            player.setDeltaMovement(look.x * 1.3, 0.95, look.z * 1.3);
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100));
            level.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY(), player.getZ(), 40, 0.4, 0.1, 0.4, 0.1);
            Cultivation.sound(player, SoundEvents.FISH_SWIM, 1.0F);
            break;
         }
         case TREASURE_EYE:
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600));
            int found = revealChests(player, 32);

            for (LivingEntity targetx : around(player, 24.0)) {
               targetx.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200), player);
            }

            player.displayClientMessage(Component.translatable("message.jalandao.treasure", new Object[]{found}), true);
            Cultivation.sound(player, SoundEvents.ENDER_EYE_DEATH, 1.2F);
            break;
         case SMOKE_VEIL:
            for (LivingEntity target : around(player, 8.0)) {
               target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100), player);
               target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), player);
               if (target instanceof Mob mob) {
                  mob.setTarget(null);
               }
            }

            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 160));
            level.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 120, 2.5, 1.0, 2.5, 0.02);
            Cultivation.sound(player, SoundEvents.FIRE_EXTINGUISH, 0.8F);
            break;
         case CICADA_SHELL:
            level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.3, 0.6, 0.3, 0.05);
            Vec3 back = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize().scale(-1.0);

            for (double d = 8.0; d >= 2.0; d--) {
               Vec3 tox = free(player, player.position().add(back.scale(d)));
               if (tox != null) {
                  player.teleportTo(tox.x, tox.y, tox.z);
                  break;
               }
            }

            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 3));
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 80));
            player.clearFire();
            Cultivation.sound(player, SoundEvents.CHORUS_FRUIT_TELEPORT, 1.4F);
            break;
         case VAJRA_PALM:
            for (LivingEntity target : cone(player, 7.0, 0.7)) {
               hit(player, target, power);
               push(player, target, 2.4);
            }

            beam(player, 6.0, 0.5, ParticleTypes.WAX_ON, targetx -> {
            });
            Cultivation.sound(player, SoundEvents.IRON_GOLEM_ATTACK, 0.8F);
            break;
         case LOTUS_STEP:
            dash(player, 1.4, 0.5);
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, player.getX(), player.getY() + 0.2, player.getZ(), 40, 0.8, 0.2, 0.8, 0.0);
            Cultivation.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F);
            break;
         case LION_ROAR:
            for (LivingEntity target : around(player, 8.0)) {
               hit(player, target, power * (target.getMobType() == MobType.UNDEAD ? 1.6F : 0.8F));
               target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5), player);
               target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1), player);
            }

            level.sendParticles(ParticleTypes.SONIC_BOOM, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            ring(level, player, 5.0, ParticleTypes.WAX_ON);
            Cultivation.sound(player, SoundEvents.RAVAGER_ROAR, 0.7F);
            break;
         case COMPASSION:
            for (LivingEntity friend : friends(player, 8.0)) {
               friend.heal(friend.getMaxHealth() * 0.3F);
               friend.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
               friend.removeEffect(MobEffects.POISON);
               friend.removeEffect(MobEffects.WITHER);
               level.sendParticles(ParticleTypes.HEART, friend.getX(), friend.getY() + 2.0, friend.getZ(), 6, 0.4, 0.3, 0.4, 0.0);
            }

            Cultivation.sound(player, SoundEvents.BEACON_POWER_SELECT, 1.3F);
            break;
         case GOLDEN_BELL:
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 3));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(data)));

            for (LivingEntity target : around(player, 4.0)) {
               push(player, target, 1.5);
            }

            ring(level, player, 1.5, ParticleTypes.WAX_ON);
            Cultivation.sound(player, SoundEvents.BELL_BLOCK, 0.6F);
            break;
         case GOLD_NEEDLES:
            for (LivingEntity target : cone(player, 12.0, 0.85)) {
               hit(player, target, power + 1.0F);
               level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(), 25, 0.2, 0.4, 0.2, 0.3);
            }

            Cultivation.sound(player, SoundEvents.ARROW_SHOOT, 1.6F);
            break;
         case LIFE_SPRING:
            player.heal(player.getMaxHealth() * 0.3F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.8, 0.5, 0.0);
            Cultivation.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F);
            break;
         case TIDE_WAVE:
            for (LivingEntity target : around(player, 6.0)) {
               hit(player, target, power * 0.6F);
               target.knockback(1.6, player.getX() - target.getX(), player.getZ() - target.getZ());
               target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), player);
            }

            player.clearFire();
            ring(level, player, 4.0, ParticleTypes.SPLASH);
            Cultivation.sound(player, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.0F);
            break;
         case FLAME_PALM: {
            Vec3 look = player.getLookAngle();

            for (double d = 1.0; d <= 7.0; d += 0.5) {
               Vec3 p = player.getEyePosition().add(look.scale(d));
               level.sendParticles(ParticleTypes.FLAME, p.x, p.y - 0.3, p.z, 8, d * 0.08, d * 0.08, d * 0.08, 0.01);
            }

            for (LivingEntity target : cone(player, 7.0, 0.75)) {
               target.setSecondsOnFire(5);
               hit(player, target, power + 2.0F);
            }

            Cultivation.sound(player, SoundEvents.BLAZE_SHOOT, 0.8F);
            break;
         }
         case EARTH_SHIELD:
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(data)));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1));
            ring(level, player, 1.2, ParticleTypes.CRIT);
            Cultivation.sound(player, SoundEvents.ANVIL_PLACE, 0.5F);
            break;
         case HEAVEN_THUNDER:
            HitResult hitResult = player.pick(32.0, 1.0F, false);
            Vec3 at = hitResult.getLocation();
            beam(player, player.getEyePosition().distanceTo(at), 0.6, ParticleTypes.ELECTRIC_SPARK, targetx -> {
            });
            LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
               bolt.moveTo(at);
               bolt.setVisualOnly(true);
               level.addFreshEntity(bolt);
            }

            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(3.0), e -> isEnemy(player, e))) {
               hit(player, target, power * 1.8F);
            }
            break;
         case FROST_DOMAIN:
            for (LivingEntity target : around(player, 7.0)) {
               hit(player, target, power * 0.8F);
               target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 4), player);
               target.setTicksFrozen(target.getTicksRequiredToFreeze() + 140);
            }

            ring(level, player, 5.0, ParticleTypes.SNOWFLAKE);
            Cultivation.sound(player, SoundEvents.GLASS_BREAK, 0.7F);
      }
   }

   private static int shield(CultivationData data) {
      return Math.min(9, Math.max(1, data.realm.ordinal()));
   }

   private static void dash(ServerPlayer player, double speed, double lift) {
      Vec3 look = player.getLookAngle();
      player.setDeltaMovement(look.x * speed, Math.max(lift, look.y * speed * 0.5), look.z * speed);
      player.hurtMarked = true;
      player.fallDistance = 0.0F;
   }

   private static void push(ServerPlayer player, LivingEntity target, double strength) {
      target.knockback(strength, player.getX() - target.getX(), player.getZ() - target.getZ());
      target.hurtMarked = true;
   }

   private static Vec3 free(ServerPlayer player, Vec3 at) {
      for (int dy = 0; dy <= 2; dy++) {
         Vec3 to = at.add(0.0, (double)dy, 0.0);
         AABB box = player.getBoundingBox().move(to.subtract(player.position()));
         if (player.level().noCollision(player, box) && !player.level().containsAnyLiquid(box)) {
            return to;
         }
      }

      return null;
   }

   private static List<LivingEntity> friends(ServerPlayer player, double radius) {
      return player.level()
         .getEntitiesOfClass(
            LivingEntity.class,
            player.getBoundingBox().inflate(radius),
            e -> e.isAlive() && (e instanceof Player || e instanceof CultivatorEntity npc && !npc.kind().hostile())
         );
   }

   private static int revealChests(ServerPlayer player, int radius) {
      ServerLevel level = (ServerLevel)player.level();
      int found = 0;
      BlockPos center = player.blockPosition();

      for (int cx = center.getX() - radius >> 4; cx <= center.getX() + radius >> 4; cx++) {
         for (int cz = center.getZ() - radius >> 4; cz <= center.getZ() + radius >> 4; cz++) {
            if (level.hasChunk(cx, cz)) {
               for (Entry<BlockPos, BlockEntity> entry : level.getChunk(cx, cz).getBlockEntities().entrySet()) {
                  BlockPos pos = entry.getKey();
                  if (entry.getValue() instanceof RandomizableContainerBlockEntity && pos.closerThan(center, (double)radius)) {
                     found++;

                     for (int i = 0; i < 12; i++) {
                        level.sendParticles(
                           player,
                           ParticleTypes.END_ROD,
                           true,
                           (double)pos.getX() + 0.5,
                           (double)(pos.getY() + 1) + (double)i * 0.5,
                           (double)pos.getZ() + 0.5,
                           1,
                           0.0,
                           0.0,
                           0.0,
                           0.0
                        );
                     }
                  }
               }
            }
         }
      }

      return found;
   }

   private static boolean isEnemy(ServerPlayer player, LivingEntity target) {
      if (target != player && target.isAlive() && !target.isAlliedTo(player)) {
         if (target instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID())) {
            return false;
         }

         if (target instanceof Player other && !player.canHarmPlayer(other)) {
            return false;
         }

         return true;
      } else {
         return false;
      }
   }

   private static void hit(ServerPlayer player, LivingEntity target, float amount) {
      target.hurt(player.damageSources().indirectMagic(player, player), amount);
   }

   private static List<LivingEntity> around(ServerPlayer player, double radius) {
      return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), e -> isEnemy(player, e));
   }

   private static List<LivingEntity> cone(ServerPlayer player, double range, double minDot) {
      Vec3 look = player.getLookAngle();
      return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range), e -> {
         if (isEnemy(player, e) && player.hasLineOfSight(e)) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(player.getEyePosition());
            return to.length() <= range && to.normalize().dot(look) >= minDot;
         } else {
            return false;
         }
      });
   }

   private static void beam(ServerPlayer player, double range, double width, ParticleOptions particle, Techniques.Hit onHit) {
      ServerLevel level = (ServerLevel)player.level();
      Vec3 start = player.getEyePosition();
      Vec3 wanted = start.add(player.getLookAngle().scale(range));
      Vec3 end = level.clip(new ClipContext(start, wanted, Block.COLLIDER, Fluid.NONE, player)).getLocation();
      Vec3 step = end.subtract(start);
      int points = (int)(step.length() / 1.2) + 1;

      for (int i = 1; i <= points; i++) {
         Vec3 p = start.add(step.scale((double)i / (double)points));
         level.sendParticles(particle, p.x, p.y - 0.25, p.z, 1, 0.0, 0.0, 0.0, 0.0);
      }

      for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(width + 1.0), e -> isEnemy(player, e))) {
         if (target.getBoundingBox().inflate(width).clip(start, end).isPresent()) {
            onHit.on(target);
         }
      }
   }

   private static void ring(ServerLevel level, ServerPlayer player, double radius, ParticleOptions particle) {
      for (int i = 0; i < 48; i++) {
         double a = (double)i * Math.PI * 2.0 / 48.0;
         level.sendParticles(
            particle, player.getX() + Math.cos(a) * radius, player.getY() + 0.4, player.getZ() + Math.sin(a) * radius, 3, 0.1, 0.1, 0.1, 0.0
         );
      }
   }

   public static enum Artifact {
      CLAW(20, 100),
      SOUL(30, 60),
      PEARL(60, 200);

      public final int cost;
      public final int cooldown;

      private Artifact(int cost, int cooldown) {
         this.cost = cost;
         this.cooldown = cooldown;
      }
   }

   private interface Hit {
      void on(LivingEntity var1);
   }
}

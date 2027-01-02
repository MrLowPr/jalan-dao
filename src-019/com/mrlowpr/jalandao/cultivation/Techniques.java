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

   public static void cycle(ServerPlayer var0) {
      CultivationData var1 = CultivationData.get(var0);
      List var2 = var1.techniques();
      if (var2.isEmpty()) {
         Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.no_technique");
      } else {
         var1.technique = Math.floorMod(var1.technique + 1, var2.size());
         var0.displayClientMessage(Component.translatable(var1.selectedTechnique().key()).withStyle(ChatFormatting.AQUA), true);
         Cultivation.commit(var0, var1);
      }
   }

   public static void cast(ServerPlayer var0) {
      CultivationData var1 = CultivationData.get(var0);
      Technique var2 = var1.selectedTechnique();
      if (var2 == null) {
         Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.no_technique");
      } else {
         long var3 = var0.level().getGameTime();
         Map var5 = COOLDOWNS.computeIfAbsent(var0.getUUID(), var0x -> new HashMap<>());
         long var6 = var5.getOrDefault(var2, 0L);
         if (var3 < var6 && var6 - var3 <= (long)var2.cooldown) {
            var0.displayClientMessage(Component.translatable("message.jalandao.cooldown", new Object[]{(var6 - var3) / 20L + 1L}), true);
         } else {
            boolean var8 = var0.getAbilities().instabuild;
            if (!var8 && var1.qi < (double)var2.cost) {
               var0.displayClientMessage(Component.translatable("message.jalandao.no_qi").withStyle(ChatFormatting.RED), true);
            } else {
               if (!var8) {
                  var1.addQi((double)(-var2.cost));
               }

               var5.put(var2, var3 + (long)(var1.realm.atLeast(Realm.SUPREME) ? var2.cooldown / 2 : var2.cooldown));
               perform(var0, var1, var2);
               Cultivation.commit(var0, var1);
            }
         }
      }
   }

   public static boolean useArtifact(ServerPlayer var0, Techniques.Artifact var1) {
      CultivationData var2 = CultivationData.get(var0);
      boolean var3 = var0.getAbilities().instabuild;
      if (!var3 && var2.qi < (double)var1.cost) {
         var0.displayClientMessage(Component.translatable("message.jalandao.no_qi").withStyle(ChatFormatting.RED), true);
         return false;
      } else {
         if (!var3) {
            var2.addQi((double)(-var1.cost));
         }

         ServerLevel var4 = (ServerLevel)var0.level();
         float var5 = (float)(4.0 + var2.realm.power(var2.stage) * 4.0);
         switch (var1) {
            case CLAW:
               Vec3 var9 = var0.getLookAngle();
               beam(var0, 7.0, 1.2, ParticleTypes.SWEEP_ATTACK, var2x -> hit(var0, var2x, var5 + 3.0F));
               var0.setDeltaMovement(var9.x * 1.6, Math.max(0.2, var9.y), var9.z * 1.6);
               var0.hurtMarked = true;
               var0.fallDistance = 0.0F;
               Cultivation.sound(var0, SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F);
               break;
            case SOUL:
               beam(var0, 16.0, 0.8, ParticleTypes.SOUL_FIRE_FLAME, var2x -> hit(var0, var2x, var5 * 1.3F + 4.0F));
               Cultivation.sound(var0, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F);
               break;
            case PEARL:
               float var6 = 0.0F;

               for (LivingEntity var8 : around(var0, 6.0)) {
                  hit(var0, var8, var5);
                  var6 += var5 * 0.3F;
                  var4.sendParticles(ParticleTypes.DAMAGE_INDICATOR, var8.getX(), var8.getY(0.5), var8.getZ(), 12, 0.3, 0.4, 0.3, 0.1);
               }

               if (var6 > 0.0F) {
                  var0.heal(Math.min(var6, var0.getMaxHealth() * 0.4F));
               }

               ring(var4, var0, 4.0, ParticleTypes.CRIMSON_SPORE);
               Cultivation.sound(var0, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5F);
         }

         Cultivation.commit(var0, var2);
         return true;
      }
   }

   private static void perform(ServerPlayer var0, CultivationData var1, Technique var2) {
      ServerLevel var3 = (ServerLevel)var0.level();
      float var4 = (float)(4.0 + var1.realm.power(var1.stage) * 4.0);
      switch (var2) {
         case SWORD_QI:
            beam(var0, 14.0, 0.9, ParticleTypes.SWEEP_ATTACK, var2x -> hit(var0, var2x, var4 + 2.0F));
            Cultivation.sound(var0, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F);
            break;
         case CLOUD_STEP:
            dash(var0, 2.2, 0.25);
            var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60));
            var3.sendParticles(ParticleTypes.CLOUD, var0.getX(), var0.getY() + 0.5, var0.getZ(), 30, 0.3, 0.3, 0.3, 0.05);
            Cultivation.sound(var0, SoundEvents.PHANTOM_FLAP, 1.5F);
            break;
         case TRIGRAM:
            for (LivingEntity var44 : around(var0, 7.0)) {
               hit(var0, var44, var4);
               push(var0, var44, 1.8);
            }

            for (LivingEntity var45 : friends(var0, 7.0)) {
               var45.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
               var45.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
            }

            ring(var3, var0, 3.0, ParticleTypes.END_ROD);
            ring(var3, var0, 6.0, ParticleTypes.ENCHANT);
            Cultivation.sound(var0, SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F);
            break;
         case QI_BARRIER:
            var0.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(var1)));
            var0.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 0));
            ring(var3, var0, 1.2, ParticleTypes.END_ROD);
            Cultivation.sound(var0, SoundEvents.BEACON_ACTIVATE, 1.4F);
            break;
         case SUN_SWORD:
            beam(var0, 24.0, 1.6, ParticleTypes.END_ROD, var2x -> {
               var2x.setSecondsOnFire(4);
               hit(var0, var2x, var4 * (var2x.getMobType() == MobType.UNDEAD ? 3.0F : 2.0F));
            });
            Cultivation.sound(var0, SoundEvents.BEACON_DEACTIVATE, 1.6F);
            break;
         case BLOOD_CLAW:
            float var25 = 0.0F;

            for (LivingEntity var52 : cone(var0, 5.0, 0.6)) {
               hit(var0, var52, var4 + 1.0F);
               var25 += var4 * 0.35F;
               var3.sendParticles(ParticleTypes.DAMAGE_INDICATOR, var52.getX(), var52.getY(0.5), var52.getZ(), 10, 0.3, 0.4, 0.3, 0.1);
            }

            if (var25 > 0.0F) {
               var0.heal(Math.min(var25, var0.getMaxHealth() * 0.2F));
            }

            beam(var0, 4.0, 0.5, ParticleTypes.CRIMSON_SPORE, var0x -> {
            });
            Cultivation.sound(var0, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F);
            break;
         case SHADOW_STEP:
            var3.sendParticles(ParticleTypes.SQUID_INK, var0.getX(), var0.getY() + 1.0, var0.getZ(), 30, 0.3, 0.6, 0.3, 0.02);
            LivingEntity var24 = cone(var0, 16.0, 0.96).stream().min(Comparator.comparingDouble(var0::distanceToSqr)).orElse(null);
            Vec3 var42 = null;
            if (var24 != null) {
               Vec3 var50 = Vec3.directionFromRotation(0.0F, var24.getYRot()).scale(-1.6);
               var42 = free(var0, var24.position().add(var50));
            }

            for (double var51 = 8.0; var42 == null && var51 >= 2.0; var51--) {
               var42 = free(var0, var0.position().add(var0.getLookAngle().multiply(1.0, 0.0, 1.0).normalize().scale(var51)));
            }

            if (var42 != null) {
               var0.teleportTo(var42.x, var42.y, var42.z);
               var0.fallDistance = 0.0F;
            }

            Cultivation.sound(var0, SoundEvents.ENDERMAN_TELEPORT, 0.7F);
            break;
         case CORPSE_MIST:
            for (LivingEntity var41 : around(var0, 7.0)) {
               hit(var0, var41, var4 * 0.5F);
               var41.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 1), var0);
               var41.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), var0);
            }

            ring(var3, var0, 3.0, ParticleTypes.SQUID_INK);
            ring(var3, var0, 5.0, ParticleTypes.WARPED_SPORE);
            Cultivation.sound(var0, SoundEvents.WITHER_AMBIENT, 1.4F);
            break;
         case BLOOD_BODY:
            var0.setHealth(Math.max(1.0F, var0.getHealth() - var0.getMaxHealth() * 0.2F));
            var0.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 1));
            var0.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
            var3.sendParticles(ParticleTypes.CRIMSON_SPORE, var0.getX(), var0.getY() + 1.0, var0.getZ(), 60, 0.4, 0.8, 0.4, 0.0);
            Cultivation.sound(var0, SoundEvents.RAVAGER_ROAR, 1.4F);
            break;
         case SOUL_DEVOUR:
            int var22 = 0;

            for (LivingEntity var49 : around(var0, 8.0)) {
               hit(var0, var49, var4 * 1.4F);
               var22++;
               var3.sendParticles(ParticleTypes.SOUL, var49.getX(), var49.getY(0.5), var49.getZ(), 15, 0.3, 0.5, 0.3, 0.05);
            }

            if (var22 > 0) {
               var0.heal(Math.min((float)var22 * var4 * 0.4F, var0.getMaxHealth() * 0.5F));
               var1.addQi((double)(var22 * 15));
            }

            ring(var3, var0, 6.0, ParticleTypes.SOUL_FIRE_FLAME);
            Cultivation.sound(var0, SoundEvents.WARDEN_SONIC_CHARGE, 1.3F);
            break;
         case VENOM_NEEDLE:
            beam(var0, 18.0, 0.6, ParticleTypes.CRIT, var2x -> {
               hit(var0, var2x, var4);
               var2x.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), var0);
            });
            Cultivation.sound(var0, SoundEvents.ARROW_SHOOT, 1.8F);
            break;
         case EEL_LEAP:
            Vec3 var21 = var0.getLookAngle();
            var0.setDeltaMovement(var21.x * 1.3, 0.95, var21.z * 1.3);
            var0.hurtMarked = true;
            var0.fallDistance = 0.0F;
            var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100));
            var3.sendParticles(ParticleTypes.SPLASH, var0.getX(), var0.getY(), var0.getZ(), 40, 0.4, 0.1, 0.4, 0.1);
            Cultivation.sound(var0, SoundEvents.FISH_SWIM, 1.0F);
            break;
         case TREASURE_EYE:
            var0.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600));
            int var20 = revealChests(var0, 32);

            for (LivingEntity var48 : around(var0, 24.0)) {
               var48.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200), var0);
            }

            var0.displayClientMessage(Component.translatable("message.jalandao.treasure", new Object[]{var20}), true);
            Cultivation.sound(var0, SoundEvents.ENDER_EYE_DEATH, 1.2F);
            break;
         case SMOKE_VEIL:
            for (LivingEntity var38 : around(var0, 8.0)) {
               var38.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100), var0);
               var38.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), var0);
               if (var38 instanceof Mob var47) {
                  var47.setTarget(null);
               }
            }

            var0.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 160));
            var3.sendParticles(ParticleTypes.LARGE_SMOKE, var0.getX(), var0.getY() + 1.0, var0.getZ(), 120, 2.5, 1.0, 2.5, 0.02);
            Cultivation.sound(var0, SoundEvents.FIRE_EXTINGUISH, 0.8F);
            break;
         case CICADA_SHELL:
            var3.sendParticles(ParticleTypes.POOF, var0.getX(), var0.getY() + 1.0, var0.getZ(), 30, 0.3, 0.6, 0.3, 0.05);
            Vec3 var18 = var0.getLookAngle().multiply(1.0, 0.0, 1.0).normalize().scale(-1.0);

            for (double var37 = 8.0; var37 >= 2.0; var37--) {
               Vec3 var54 = free(var0, var0.position().add(var18.scale(var37)));
               if (var54 != null) {
                  var0.teleportTo(var54.x, var54.y, var54.z);
                  break;
               }
            }

            var0.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 3));
            var0.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 80));
            var0.clearFire();
            Cultivation.sound(var0, SoundEvents.CHORUS_FRUIT_TELEPORT, 1.4F);
            break;
         case VAJRA_PALM:
            for (LivingEntity var36 : cone(var0, 7.0, 0.7)) {
               hit(var0, var36, var4);
               push(var0, var36, 2.4);
            }

            beam(var0, 6.0, 0.5, ParticleTypes.WAX_ON, var0x -> {
            });
            Cultivation.sound(var0, SoundEvents.IRON_GOLEM_ATTACK, 0.8F);
            break;
         case LOTUS_STEP:
            dash(var0, 1.4, 0.5);
            var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120));
            var0.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
            var3.sendParticles(ParticleTypes.CHERRY_LEAVES, var0.getX(), var0.getY() + 0.2, var0.getZ(), 40, 0.8, 0.2, 0.8, 0.0);
            Cultivation.sound(var0, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F);
            break;
         case LION_ROAR:
            for (LivingEntity var35 : around(var0, 8.0)) {
               hit(var0, var35, var4 * (var35.getMobType() == MobType.UNDEAD ? 1.6F : 0.8F));
               var35.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5), var0);
               var35.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1), var0);
            }

            var3.sendParticles(ParticleTypes.SONIC_BOOM, var0.getX(), var0.getY() + 1.0, var0.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            ring(var3, var0, 5.0, ParticleTypes.WAX_ON);
            Cultivation.sound(var0, SoundEvents.RAVAGER_ROAR, 0.7F);
            break;
         case COMPASSION:
            for (LivingEntity var34 : friends(var0, 8.0)) {
               var34.heal(var34.getMaxHealth() * 0.3F);
               var34.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
               var34.removeEffect(MobEffects.POISON);
               var34.removeEffect(MobEffects.WITHER);
               var3.sendParticles(ParticleTypes.HEART, var34.getX(), var34.getY() + 2.0, var34.getZ(), 6, 0.4, 0.3, 0.4, 0.0);
            }

            Cultivation.sound(var0, SoundEvents.BEACON_POWER_SELECT, 1.3F);
            break;
         case GOLDEN_BELL:
            var0.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 3));
            var0.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(var1)));

            for (LivingEntity var33 : around(var0, 4.0)) {
               push(var0, var33, 1.5);
            }

            ring(var3, var0, 1.5, ParticleTypes.WAX_ON);
            Cultivation.sound(var0, SoundEvents.BELL_BLOCK, 0.6F);
            break;
         case GOLD_NEEDLES:
            for (LivingEntity var32 : cone(var0, 12.0, 0.85)) {
               hit(var0, var32, var4 + 1.0F);
               var3.sendParticles(ParticleTypes.CRIT, var32.getX(), var32.getY(0.5), var32.getZ(), 25, 0.2, 0.4, 0.2, 0.3);
            }

            Cultivation.sound(var0, SoundEvents.ARROW_SHOOT, 1.6F);
            break;
         case LIFE_SPRING:
            var0.heal(var0.getMaxHealth() * 0.3F);
            var0.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            var3.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.0, var0.getZ(), 30, 0.5, 0.8, 0.5, 0.0);
            Cultivation.sound(var0, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F);
            break;
         case TIDE_WAVE:
            for (LivingEntity var31 : around(var0, 6.0)) {
               hit(var0, var31, var4 * 0.6F);
               var31.knockback(1.6, var0.getX() - var31.getX(), var0.getZ() - var31.getZ());
               var31.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), var0);
            }

            var0.clearFire();
            ring(var3, var0, 4.0, ParticleTypes.SPLASH);
            Cultivation.sound(var0, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.0F);
            break;
         case FLAME_PALM:
            Vec3 var11 = var0.getLookAngle();

            for (double var29 = 1.0; var29 <= 7.0; var29 += 0.5) {
               Vec3 var53 = var0.getEyePosition().add(var11.scale(var29));
               var3.sendParticles(ParticleTypes.FLAME, var53.x, var53.y - 0.3, var53.z, 8, var29 * 0.08, var29 * 0.08, var29 * 0.08, 0.01);
            }

            for (LivingEntity var46 : cone(var0, 7.0, 0.75)) {
               var46.setSecondsOnFire(5);
               hit(var0, var46, var4 + 2.0F);
            }

            Cultivation.sound(var0, SoundEvents.BLAZE_SHOOT, 0.8F);
            break;
         case EARTH_SHIELD:
            var0.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(var1)));
            var0.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1));
            ring(var3, var0, 1.2, ParticleTypes.CRIT);
            Cultivation.sound(var0, SoundEvents.ANVIL_PLACE, 0.5F);
            break;
         case HEAVEN_THUNDER:
            HitResult var10 = var0.pick(32.0, 1.0F, false);
            Vec3 var28 = var10.getLocation();
            beam(var0, var0.getEyePosition().distanceTo(var28), 0.6, ParticleTypes.ELECTRIC_SPARK, var0x -> {
            });
            LightningBolt var7 = (LightningBolt)EntityType.LIGHTNING_BOLT.create(var3);
            if (var7 != null) {
               var7.moveTo(var28);
               var7.setVisualOnly(true);
               var3.addFreshEntity(var7);
            }

            for (LivingEntity var9 : var3.getEntitiesOfClass(LivingEntity.class, new AABB(var28, var28).inflate(3.0), var1x -> isEnemy(var0, var1x))) {
               hit(var0, var9, var4 * 1.8F);
            }
            break;
         case FROST_DOMAIN:
            for (LivingEntity var6 : around(var0, 7.0)) {
               hit(var0, var6, var4 * 0.8F);
               var6.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 4), var0);
               var6.setTicksFrozen(var6.getTicksRequiredToFreeze() + 140);
            }

            ring(var3, var0, 5.0, ParticleTypes.SNOWFLAKE);
            Cultivation.sound(var0, SoundEvents.GLASS_BREAK, 0.7F);
      }
   }

   private static int shield(CultivationData var0) {
      return Math.min(9, Math.max(1, var0.realm.ordinal()));
   }

   private static void dash(ServerPlayer var0, double var1, double var3) {
      Vec3 var5 = var0.getLookAngle();
      var0.setDeltaMovement(var5.x * var1, Math.max(var3, var5.y * var1 * 0.5), var5.z * var1);
      var0.hurtMarked = true;
      var0.fallDistance = 0.0F;
   }

   private static void push(ServerPlayer var0, LivingEntity var1, double var2) {
      var1.knockback(var2, var0.getX() - var1.getX(), var0.getZ() - var1.getZ());
      var1.hurtMarked = true;
   }

   private static Vec3 free(ServerPlayer var0, Vec3 var1) {
      for (int var2 = 0; var2 <= 2; var2++) {
         Vec3 var3 = var1.add(0.0, (double)var2, 0.0);
         AABB var4 = var0.getBoundingBox().move(var3.subtract(var0.position()));
         if (var0.level().noCollision(var0, var4) && !var0.level().containsAnyLiquid(var4)) {
            return var3;
         }
      }

      return null;
   }

   private static List<LivingEntity> friends(ServerPlayer var0, double var1) {
      return var0.level()
         .getEntitiesOfClass(
            LivingEntity.class,
            var0.getBoundingBox().inflate(var1),
            var0x -> var0x.isAlive() && (var0x instanceof Player || var0x instanceof CultivatorEntity var1x && !var1x.kind().hostile())
         );
   }

   private static int revealChests(ServerPlayer var0, int var1) {
      ServerLevel var2 = (ServerLevel)var0.level();
      int var3 = 0;
      BlockPos var4 = var0.blockPosition();

      for (int var5 = var4.getX() - var1 >> 4; var5 <= var4.getX() + var1 >> 4; var5++) {
         for (int var6 = var4.getZ() - var1 >> 4; var6 <= var4.getZ() + var1 >> 4; var6++) {
            if (var2.hasChunk(var5, var6)) {
               for (Entry var8 : var2.getChunk(var5, var6).getBlockEntities().entrySet()) {
                  BlockPos var9 = (BlockPos)var8.getKey();
                  if (var8.getValue() instanceof RandomizableContainerBlockEntity && var9.closerThan(var4, (double)var1)) {
                     var3++;

                     for (int var10 = 0; var10 < 12; var10++) {
                        var2.sendParticles(
                           var0,
                           ParticleTypes.END_ROD,
                           true,
                           (double)var9.getX() + 0.5,
                           (double)(var9.getY() + 1) + (double)var10 * 0.5,
                           (double)var9.getZ() + 0.5,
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

      return var3;
   }

   private static boolean isEnemy(ServerPlayer var0, LivingEntity var1) {
      if (var1 != var0 && var1.isAlive() && !var1.isAlliedTo(var0)) {
         if (var1 instanceof OwnableEntity var2 && var0.getUUID().equals(var2.getOwnerUUID())) {
            return false;
         }

         if (var1 instanceof Player var3 && !var0.canHarmPlayer(var3)) {
            return false;
         }

         return true;
      } else {
         return false;
      }
   }

   private static void hit(ServerPlayer var0, LivingEntity var1, float var2) {
      var1.hurt(var0.damageSources().indirectMagic(var0, var0), var2);
   }

   private static List<LivingEntity> around(ServerPlayer var0, double var1) {
      return var0.level().getEntitiesOfClass(LivingEntity.class, var0.getBoundingBox().inflate(var1), var1x -> isEnemy(var0, var1x));
   }

   private static List<LivingEntity> cone(ServerPlayer var0, double var1, double var3) {
      Vec3 var5 = var0.getLookAngle();
      return var0.level().getEntitiesOfClass(LivingEntity.class, var0.getBoundingBox().inflate(var1), var6 -> {
         if (isEnemy(var0, var6) && var0.hasLineOfSight(var6)) {
            Vec3 var7 = var6.getBoundingBox().getCenter().subtract(var0.getEyePosition());
            return var7.length() <= var1 && var7.normalize().dot(var5) >= var3;
         } else {
            return false;
         }
      });
   }

   private static void beam(ServerPlayer var0, double var1, double var3, ParticleOptions var5, Techniques.Hit var6) {
      ServerLevel var7 = (ServerLevel)var0.level();
      Vec3 var8 = var0.getEyePosition();
      Vec3 var9 = var8.add(var0.getLookAngle().scale(var1));
      Vec3 var10 = var7.clip(new ClipContext(var8, var9, Block.COLLIDER, Fluid.NONE, var0)).getLocation();
      Vec3 var11 = var10.subtract(var8);
      int var12 = (int)(var11.length() / 1.2) + 1;

      for (int var13 = 1; var13 <= var12; var13++) {
         Vec3 var14 = var8.add(var11.scale((double)var13 / (double)var12));
         var7.sendParticles(var5, var14.x, var14.y - 0.25, var14.z, 1, 0.0, 0.0, 0.0, 0.0);
      }

      for (LivingEntity var16 : var7.getEntitiesOfClass(LivingEntity.class, new AABB(var8, var10).inflate(var3 + 1.0), var1x -> isEnemy(var0, var1x))) {
         if (var16.getBoundingBox().inflate(var3).clip(var8, var10).isPresent()) {
            var6.on(var16);
         }
      }
   }

   private static void ring(ServerLevel var0, ServerPlayer var1, double var2, ParticleOptions var4) {
      for (int var5 = 0; var5 < 48; var5++) {
         double var6 = (double)var5 * Math.PI * 2.0 / 48.0;
         var0.sendParticles(var4, var1.getX() + Math.cos(var6) * var2, var1.getY() + 0.4, var1.getZ() + Math.sin(var6) * var2, 3, 0.1, 0.1, 0.1, 0.0);
      }
   }

   public static enum Artifact {
      CLAW(20, 100),
      SOUL(30, 60),
      PEARL(60, 200);

      public final int cost;
      public final int cooldown;

      private Artifact(int var3, int var4) {
         this.cost = var3;
         this.cooldown = var4;
      }
   }

   private interface Hit {
      void on(LivingEntity var1);
   }
}

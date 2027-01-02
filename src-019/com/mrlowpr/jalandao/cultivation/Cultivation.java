package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.SectDuties;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

public final class Cultivation {
   private static final UUID HEALTH = UUID.fromString("5b0f4c1e-0a51-4c53-9d55-6a1f0f1c0a01");
   private static final UUID DAMAGE = UUID.fromString("5b0f4c1e-0a51-4c53-9d55-6a1f0f1c0a02");
   private static final UUID SPEED = UUID.fromString("5b0f4c1e-0a51-4c53-9d55-6a1f0f1c0a03");
   private static final UUID ARMOR = UUID.fromString("5b0f4c1e-0a51-4c53-9d55-6a1f0f1c0a04");
   private static final UUID KNOCKBACK = UUID.fromString("5b0f4c1e-0a51-4c53-9d55-6a1f0f1c0a05");
   private static final Map<UUID, Vec3> MEDITATION_SPOT = new HashMap<>();
   private static final Map<UUID, Long> NEXT_STRIKE = new HashMap<>();

   private Cultivation() {
   }

   public static void clearTransient() {
      MEDITATION_SPOT.clear();
      NEXT_STRIKE.clear();
   }

   public static void commit(ServerPlayer var0, CultivationData var1) {
      var1.save(var0);
      Net.sync(var0, var1);
   }

   public static void say(ServerPlayer var0, ChatFormatting var1, String var2, Object... var3) {
      var0.displayClientMessage(Component.translatable(var2, var3).withStyle(var1), false);
   }

   public static MutableComponent realmName(Realm var0, int var1) {
      MutableComponent var2 = Component.translatable(var0.key());
      if (var0 == Realm.QI) {
         var2.append(" ").append(Component.translatable("stage.jalandao.layer", new Object[]{var1 + 1}));
      } else if (var0 != Realm.MORTAL) {
         var2.append(" ").append(Component.translatable("stage.jalandao." + var1));
      }

      return var2;
   }

   public static MutableComponent rootName(SpiritRoot var0) {
      MutableComponent var1 = Component.translatable(var0.gradeKey()).append(" (");
      boolean var2 = true;

      for (Element var4 : var0.elements()) {
         if (!var2) {
            var1.append(", ");
         }

         var1.append(Component.translatable(var4.key()));
         var2 = false;
      }

      return var1.append(")");
   }

   public static void applyAttributes(ServerPlayer var0, CultivationData var1) {
      double var2 = var1.realm.power(var1.stage);
      int var4 = var1.realm.maxHearts(var1.stage) + var1.markCount() * 2;
      if (var1.realm != Realm.MORTAL) {
         var4 = Math.min(var4, var1.realm.tierHearts());
      }

      set(var0, Attributes.MAX_HEALTH, HEALTH, (double)(var4 * 2 - 20), Operation.ADDITION);
      set(var0, Attributes.ATTACK_DAMAGE, DAMAGE, var2 * 2.0, Operation.ADDITION);
      set(var0, Attributes.MOVEMENT_SPEED, SPEED, Math.min(var2, 6.0) * 0.07, Operation.MULTIPLY_TOTAL);
      set(var0, Attributes.ARMOR, ARMOR, var2 * 1.5, Operation.ADDITION);
      set(var0, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK, var2 * 0.12, Operation.ADDITION);
      if (var0.getHealth() > var0.getMaxHealth()) {
         var0.setHealth(var0.getMaxHealth());
      }
   }

   private static void set(ServerPlayer var0, Attribute var1, UUID var2, double var3, Operation var5) {
      AttributeInstance var6 = var0.getAttribute(var1);
      if (var6 != null) {
         var6.removeModifier(var2);
         if (var3 != 0.0) {
            var6.addTransientModifier(new AttributeModifier(var2, "jalandao", var3, var5));
         }
      }
   }

   public static void awaken(ServerPlayer var0, CultivationData var1) {
      var1.root = SpiritRoot.roll(new Random(var0.getRandom().nextLong()));
      var1.technique = 0;
      say(var0, ChatFormatting.GOLD, "message.jalandao.awaken", rootName(var1.root));
   }

   public static void toggleMeditation(ServerPlayer var0) {
      if (DuelManager.fighting(var0)) {
         say(var0, ChatFormatting.RED, "message.jalandao.duel.forbidden");
      } else {
         CultivationData var1 = CultivationData.get(var0);
         if (var1.meditating) {
            stopMeditation(var0, var1, "message.jalandao.meditate_stop");
         } else {
            if (!var0.onGround() || var0.isPassenger() || var1.swordFlight || var1.tribulationLeft > 0) {
               say(var0, ChatFormatting.RED, "message.jalandao.meditate_ground");
               return;
            }

            var1.meditating = true;
            var1.boost = 1.0;
            if (var1.origin != null && !var1.originRevealed) {
               var1.originRevealed = true;
               say(var0, ChatFormatting.LIGHT_PURPLE, "message.jalandao.origin_reveal", Component.translatable(var1.origin.key() + ".gift"));
            }

            MEDITATION_SPOT.put(var0.getUUID(), var0.position());
            Net.meditation(var0, true);
            say(var0, ChatFormatting.AQUA, "message.jalandao.meditate_start");
            sound(var0, (SoundEvent)ModSounds.MEDITATE.get(), 1.0F);
         }

         commit(var0, var1);
      }
   }

   public static void stopMeditation(ServerPlayer var0, CultivationData var1, String var2) {
      var1.meditating = false;
      MEDITATION_SPOT.remove(var0.getUUID());
      Net.meditation(var0, false);
      say(var0, ChatFormatting.GRAY, var2);
   }

   private static void meditateSecond(ServerPlayer var0, CultivationData var1) {
      double var2 = 4.0 * var1.root.speed() * var1.realm.gain;
      boolean var4 = var0.level().getBlockState(var0.blockPosition()).is((Block)ModContent.MEDITATION_MAT.get());
      if (var4) {
         var2 *= 2.0;
      }

      boolean var5 = nearSpiritVein(var0);
      if (var5) {
         var2 *= 2.0;
      }

      var1.boost = (double)((var4 ? 2 : 1) * (var5 ? 2 : 1));
      double var6 = 1.0;
      if (var1.path != null) {
         ServerLevel var8 = var0.serverLevel();
         BlockPos var9 = var0.blockPosition();
         boolean var10 = var8.isDay();
         boolean var11 = var8.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(16.0)).isEmpty();
         var6 *= var1.path
            .breathing(var10 && var8.canSeeSky(var9.above()), var8.dimensionType().hasSkyLight() && !var10, var9.getY() < 50, var11, var0.getRandom().nextDouble());
         if (var1.path == CultivationPath.BUDDHIST) {
            var0.heal(1.0F);
         }
      }

      if (var1.origin == Origin.BAMBOO && pos(var1).closerThan(var0.blockPosition(), 64.0)) {
         var6 *= 1.2;
      }

      var6 *= SectDuties.meditationBonus(var1, var0.level().getGameTime());
      var6 *= PlayerProfile.from(var1).title().meditationMultiplier();
      var2 *= var6;
      var1.boost *= var6;
      ItemStack var15 = var0.getOffhandItem();
      if (var15.is((Item)ModContent.SPIRIT_STONE.get()) && var1.progress < (double)var1.needed()) {
         var2 *= 2.0;
         if (var0.getRandom().nextInt(20) == 0 && !var0.getAbilities().instabuild) {
            var15.shrink(1);
         }
      }

      boolean var16 = var1.progress >= (double)var1.needed();
      var1.addProgress(var2);
      var1.addQi((double)var1.maxQi() * 0.05 + 2.0);
      var1.gainInsight((var4 ? 1.5 : 1.0) * (var5 ? 1.5 : 1.0));
      if (!var16 && var1.progress >= (double)var1.needed() && !var1.atPeak()) {
         say(var0, ChatFormatting.YELLOW, "message.jalandao.ready");
      }
   }

   private static BlockPos pos(CultivationData var0) {
      return BlockPos.of(var0.home);
   }

   private static boolean nearSpiritVein(ServerPlayer var0) {
      for (BlockPos var2 : BlockPos.betweenClosed(var0.blockPosition().offset(-5, -3, -5), var0.blockPosition().offset(5, 3, 5))) {
         if (var0.level().getBlockState(var2).is((Block)ModContent.SPIRIT_VEIN_CORE.get())) {
            return true;
         }
      }

      return false;
   }

   public static void breakthrough(ServerPlayer var0) {
      if (DuelManager.fighting(var0)) {
         say(var0, ChatFormatting.RED, "message.jalandao.duel.forbidden");
      } else {
         CultivationData var1 = CultivationData.get(var0);
         if (var1.tribulationLeft <= 0) {
            if (var1.atPeak()) {
               say(var0, ChatFormatting.GOLD, "message.jalandao.peak");
            } else if (var1.progress < (double)var1.needed()) {
               say(var0, ChatFormatting.RED, "message.jalandao.not_ready", (int)var1.progress, var1.needed());
            } else {
               if (var1.meditating) {
                  stopMeditation(var0, var1, "message.jalandao.meditate_stop");
               }

               boolean var2 = var0.getRandom().nextDouble() < var1.successChance();
               if (var2 && var1.isMajorStep() && var1.realm.tribulationStrikes() > 0) {
                  var1.tribulationLeft = var1.realm.tribulationStrikes();
                  NEXT_STRIKE.put(var0.getUUID(), var0.level().getGameTime() + 100L);
                  say(var0, ChatFormatting.LIGHT_PURPLE, "message.jalandao.tribulation_start", var1.tribulationLeft);
                  if (var1.realm == Realm.SPIRIT) {
                     say(var0, ChatFormatting.DARK_PURPLE, "message.jalandao.heart_demon");
                  }

                  sound(var0, SoundEvents.WITHER_SPAWN, 0.6F);
               } else {
                  if (!var2) {
                     boolean var3 = var1.path == CultivationPath.DEMONIC;
                     var1.progress *= var3 ? 0.5 : 0.7;
                     var1.pillBonus = 0.0;
                     var1.insight *= 0.5;
                     var1.save(var0);
                     var0.hurt(var0.damageSources().magic(), var0.getMaxHealth() * (var3 ? 0.6F : 0.4F));
                     var0.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160));
                     var0.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600));
                     say(var0, ChatFormatting.DARK_RED, "message.jalandao.deviation");
                     Net.sync(var0, CultivationData.get(var0));
                     return;
                  }

                  succeed(var0, var1);
               }

               commit(var0, var1);
            }
         }
      }
   }

   private static void succeed(ServerPlayer var0, CultivationData var1) {
      var1.advance();
      applyAttributes(var0, var1);
      var0.setHealth(var0.getMaxHealth());
      ((ServerLevel)var0.level()).sendParticles(ParticleTypes.END_ROD, var0.getX(), var0.getY() + 1.0, var0.getZ(), 80, 0.4, 1.0, 0.4, 0.15);
      sound(var0, (SoundEvent)ModSounds.BREAKTHROUGH.get(), 1.0F);
      say(var0, ChatFormatting.GREEN, "message.jalandao.breakthrough", realmName(var1.realm, var1.stage));
      if (var1.stage == 0) {
         say(var0, ChatFormatting.GRAY, var1.realm.key() + ".power");
      }
   }

   public static void tickTribulation(ServerPlayer var0, CultivationData var1) {
      long var2 = var0.level().getGameTime();
      long var4 = NEXT_STRIKE.computeIfAbsent(var0.getUUID(), var2x -> var2 + 100L);
      ServerLevel var6 = (ServerLevel)var0.level();
      if (var2 % 10L == 0L) {
         var6.sendParticles(ParticleTypes.ELECTRIC_SPARK, var0.getX(), var0.getY() + 2.5, var0.getZ(), 20, 0.8, 0.3, 0.8, 0.05);
      }

      if (var2 >= var4) {
         NEXT_STRIKE.put(var0.getUUID(), var2 + 60L);
         LightningBolt var7 = (LightningBolt)EntityType.LIGHTNING_BOLT.create(var6);
         if (var7 != null) {
            var7.moveTo(var0.position());
            var7.setVisualOnly(true);
            var6.addFreshEntity(var7);
         }

         var1.save(var0);
         float var8 = var0.getMaxHealth() * var1.realm.strikeFraction();
         if (var1.root.has(Element.LIGHTNING)) {
            var8 *= 0.5F;
         }

         if (var1.path == CultivationPath.BUDDHIST) {
            var8 *= 0.6F;
         }

         if (var1.origin == Origin.DESERT) {
            var8 *= 0.75F;
         }

         if (var1.realm == Realm.SPIRIT && var1.tribulationLeft % 4 == 0) {
            int var9 = 3 - var1.tribulationLeft / 4;
            say(var0, ChatFormatting.DARK_PURPLE, "message.jalandao.sever." + Math.max(0, Math.min(2, var9)));
            var0.addEffect(new MobEffectInstance(var9 == 0 ? MobEffects.CONFUSION : (var9 == 1 ? MobEffects.MOVEMENT_SLOWDOWN : MobEffects.DARKNESS), 160));
         }

         var0.hurt(var0.damageSources().lightningBolt(), var8);
         if (var0.isAlive()) {
            var1 = CultivationData.get(var0);
            var1.tribulationLeft--;
            if (var1.tribulationLeft <= 0) {
               NEXT_STRIKE.remove(var0.getUUID());
               say(var0, ChatFormatting.GOLD, "message.jalandao.tribulation_pass");
               succeed(var0, var1);
            }

            commit(var0, var1);
         }
      }
   }

   public static void tick(ServerPlayer var0) {
      if (var0.isAlive() && !var0.isSpectator()) {
         boolean var1 = var0.tickCount % 20 == 0;
         CultivationData var2 = CultivationData.get(var0);
         if (var2.meditating) {
            Vec3 var3 = MEDITATION_SPOT.get(var0.getUUID());
            if (var3 == null || var3.distanceToSqr(var0.position()) > 0.04) {
               stopMeditation(var0, var2, "message.jalandao.meditate_broken");
               commit(var0, var2);
               return;
            }

            if (var0.tickCount % 4 == 0) {
               double var4 = (double)var0.tickCount * 0.2;
               ((ServerLevel)var0.level())
                  .sendParticles(
                     ParticleTypes.ENCHANT,
                     var0.getX() + Math.cos(var4),
                     var0.getY() + 1.2,
                     var0.getZ() + Math.sin(var4),
                     2,
                     0.05,
                     0.1,
                     0.05,
                     0.0
                  );
            }
         }

         if (var2.tribulationLeft > 0) {
            tickTribulation(var0, var2);
         } else if (var1) {
            if (var2.swordFlight) {
               SwordFlight.second(var0, var2);
            }

            if (var2.meditating) {
               meditateSecond(var0, var2);
            } else if (!var2.swordFlight) {
               var2.addQi((double)var2.maxQi() * 0.01 + 0.5);
            }

            commit(var0, var2);
         }
      }
   }

   public static void resetTransient(ServerPlayer var0, CultivationData var1) {
      if (var1.meditating) {
         Net.meditation(var0, false);
      }

      var1.meditating = false;
      var1.tribulationLeft = 0;
      MEDITATION_SPOT.remove(var0.getUUID());
      NEXT_STRIKE.remove(var0.getUUID());
      if (var1.swordFlight) {
         SwordFlight.stop(var0, var1);
      }
   }

   public static void sound(ServerPlayer var0, SoundEvent var1, float var2) {
      var0.level().playSound(null, var0.blockPosition(), var1, SoundSource.PLAYERS, 1.0F, var2);
   }
}

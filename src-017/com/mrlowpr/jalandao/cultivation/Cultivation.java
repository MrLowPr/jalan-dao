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

   public static void commit(ServerPlayer player, CultivationData data) {
      data.save(player);
      Net.sync(player, data);
   }

   public static void say(ServerPlayer player, ChatFormatting color, String key, Object... args) {
      player.displayClientMessage(Component.translatable(key, args).withStyle(color), false);
   }

   public static MutableComponent realmName(Realm realm, int stage) {
      MutableComponent name = Component.translatable(realm.key());
      if (realm == Realm.QI) {
         name.append(" ").append(Component.translatable("stage.jalandao.layer", new Object[]{stage + 1}));
      } else if (realm != Realm.MORTAL) {
         name.append(" ").append(Component.translatable("stage.jalandao." + stage));
      }

      return name;
   }

   public static MutableComponent rootName(SpiritRoot root) {
      MutableComponent name = Component.translatable(root.gradeKey()).append(" (");
      boolean first = true;

      for (Element e : root.elements()) {
         if (!first) {
            name.append(", ");
         }

         name.append(Component.translatable(e.key()));
         first = false;
      }

      return name.append(")");
   }

   public static void applyAttributes(ServerPlayer player, CultivationData data) {
      double p = data.realm.power(data.stage);
      int hearts = data.realm.maxHearts(data.stage) + data.markCount() * 2;
      if (data.realm != Realm.MORTAL) {
         hearts = Math.min(hearts, data.realm.tierHearts());
      }

      set(player, Attributes.MAX_HEALTH, HEALTH, (double)(hearts * 2 - 20), Operation.ADDITION);
      set(player, Attributes.ATTACK_DAMAGE, DAMAGE, p * 2.0, Operation.ADDITION);
      set(player, Attributes.MOVEMENT_SPEED, SPEED, Math.min(p, 6.0) * 0.07, Operation.MULTIPLY_TOTAL);
      set(player, Attributes.ARMOR, ARMOR, p * 1.5, Operation.ADDITION);
      set(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK, p * 0.12, Operation.ADDITION);
      if (player.getHealth() > player.getMaxHealth()) {
         player.setHealth(player.getMaxHealth());
      }
   }

   private static void set(ServerPlayer player, Attribute attribute, UUID id, double value, Operation op) {
      AttributeInstance instance = player.getAttribute(attribute);
      if (instance != null) {
         instance.removeModifier(id);
         if (value != 0.0) {
            instance.addTransientModifier(new AttributeModifier(id, "jalandao", value, op));
         }
      }
   }

   public static void awaken(ServerPlayer player, CultivationData data) {
      data.root = SpiritRoot.roll(new Random(player.getRandom().nextLong()));
      data.technique = 0;
      say(player, ChatFormatting.GOLD, "message.jalandao.awaken", rootName(data.root));
   }

   public static void toggleMeditation(ServerPlayer player) {
      if (DuelManager.fighting(player)) {
         say(player, ChatFormatting.RED, "message.jalandao.duel.forbidden");
      } else {
         CultivationData data = CultivationData.get(player);
         if (data.meditating) {
            stopMeditation(player, data, "message.jalandao.meditate_stop");
         } else {
            if (!player.onGround() || player.isPassenger() || data.swordFlight || data.tribulationLeft > 0) {
               say(player, ChatFormatting.RED, "message.jalandao.meditate_ground");
               return;
            }

            data.meditating = true;
            data.boost = 1.0;
            if (data.origin != null && !data.originRevealed) {
               data.originRevealed = true;
               say(player, ChatFormatting.LIGHT_PURPLE, "message.jalandao.origin_reveal", Component.translatable(data.origin.key() + ".gift"));
            }

            MEDITATION_SPOT.put(player.getUUID(), player.position());
            Net.meditation(player, true);
            say(player, ChatFormatting.AQUA, "message.jalandao.meditate_start");
            sound(player, (SoundEvent)ModSounds.MEDITATE.get(), 1.0F);
         }

         commit(player, data);
      }
   }

   public static void stopMeditation(ServerPlayer player, CultivationData data, String reason) {
      data.meditating = false;
      MEDITATION_SPOT.remove(player.getUUID());
      Net.meditation(player, false);
      say(player, ChatFormatting.GRAY, reason);
   }

   private static void meditateSecond(ServerPlayer player, CultivationData data) {
      double gain = 4.0 * data.root.speed() * data.realm.gain;
      boolean onMat = player.level().getBlockState(player.blockPosition()).is((Block)ModContent.MEDITATION_MAT.get());
      if (onMat) {
         gain *= 2.0;
      }

      boolean nearVein = nearSpiritVein(player);
      if (nearVein) {
         gain *= 2.0;
      }

      data.boost = (double)((onMat ? 2 : 1) * (nearVein ? 2 : 1));
      double extra = 1.0;
      if (data.path != null) {
         ServerLevel level = player.serverLevel();
         BlockPos pos = player.blockPosition();
         boolean day = level.isDay();
         boolean calm = level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(16.0)).isEmpty();
         extra *= data.path
            .breathing(day && level.canSeeSky(pos.above()), level.dimensionType().hasSkyLight() && !day, pos.getY() < 50, calm, player.getRandom().nextDouble());
         if (data.path == CultivationPath.BUDDHIST) {
            player.heal(1.0F);
         }
      }

      if (data.origin == Origin.BAMBOO && pos(data).closerThan(player.blockPosition(), 64.0)) {
         extra *= 1.2;
      }

      extra *= SectDuties.meditationBonus(data, player.level().getGameTime());
      gain *= extra;
      data.boost *= extra;
      ItemStack offhand = player.getOffhandItem();
      if (offhand.is((Item)ModContent.SPIRIT_STONE.get()) && data.progress < (double)data.needed()) {
         gain *= 2.0;
         if (player.getRandom().nextInt(20) == 0 && !player.getAbilities().instabuild) {
            offhand.shrink(1);
         }
      }

      boolean wasFull = data.progress >= (double)data.needed();
      data.addProgress(gain);
      data.addQi((double)data.maxQi() * 0.05 + 2.0);
      data.gainInsight((onMat ? 1.5 : 1.0) * (nearVein ? 1.5 : 1.0));
      if (!wasFull && data.progress >= (double)data.needed() && !data.atPeak()) {
         say(player, ChatFormatting.YELLOW, "message.jalandao.ready");
      }
   }

   private static BlockPos pos(CultivationData data) {
      return BlockPos.of(data.home);
   }

   private static boolean nearSpiritVein(ServerPlayer player) {
      for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-5, -3, -5), player.blockPosition().offset(5, 3, 5))) {
         if (player.level().getBlockState(pos).is((Block)ModContent.SPIRIT_VEIN_CORE.get())) {
            return true;
         }
      }

      return false;
   }

   public static void breakthrough(ServerPlayer player) {
      if (DuelManager.fighting(player)) {
         say(player, ChatFormatting.RED, "message.jalandao.duel.forbidden");
      } else {
         CultivationData data = CultivationData.get(player);
         if (data.tribulationLeft <= 0) {
            if (data.atPeak()) {
               say(player, ChatFormatting.GOLD, "message.jalandao.peak");
            } else if (data.progress < (double)data.needed()) {
               say(player, ChatFormatting.RED, "message.jalandao.not_ready", (int)data.progress, data.needed());
            } else {
               if (data.meditating) {
                  stopMeditation(player, data, "message.jalandao.meditate_stop");
               }

               boolean passed = player.getRandom().nextDouble() < data.successChance();
               if (passed && data.isMajorStep() && data.realm.tribulationStrikes() > 0) {
                  data.tribulationLeft = data.realm.tribulationStrikes();
                  NEXT_STRIKE.put(player.getUUID(), player.level().getGameTime() + 100L);
                  say(player, ChatFormatting.LIGHT_PURPLE, "message.jalandao.tribulation_start", data.tribulationLeft);
                  if (data.realm == Realm.SPIRIT) {
                     say(player, ChatFormatting.DARK_PURPLE, "message.jalandao.heart_demon");
                  }

                  sound(player, SoundEvents.WITHER_SPAWN, 0.6F);
               } else {
                  if (!passed) {
                     boolean demonic = data.path == CultivationPath.DEMONIC;
                     data.progress *= demonic ? 0.5 : 0.7;
                     data.pillBonus = 0.0;
                     data.insight *= 0.5;
                     data.save(player);
                     player.hurt(player.damageSources().magic(), player.getMaxHealth() * (demonic ? 0.6F : 0.4F));
                     player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160));
                     player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600));
                     say(player, ChatFormatting.DARK_RED, "message.jalandao.deviation");
                     Net.sync(player, CultivationData.get(player));
                     return;
                  }

                  succeed(player, data);
               }

               commit(player, data);
            }
         }
      }
   }

   private static void succeed(ServerPlayer player, CultivationData data) {
      data.advance();
      applyAttributes(player, data);
      player.setHealth(player.getMaxHealth());
      ((ServerLevel)player.level()).sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 80, 0.4, 1.0, 0.4, 0.15);
      sound(player, (SoundEvent)ModSounds.BREAKTHROUGH.get(), 1.0F);
      say(player, ChatFormatting.GREEN, "message.jalandao.breakthrough", realmName(data.realm, data.stage));
      if (data.stage == 0) {
         say(player, ChatFormatting.GRAY, data.realm.key() + ".power");
      }
   }

   public static void tickTribulation(ServerPlayer player, CultivationData data) {
      long now = player.level().getGameTime();
      long next = NEXT_STRIKE.computeIfAbsent(player.getUUID(), id -> now + 100L);
      ServerLevel level = (ServerLevel)player.level();
      if (now % 10L == 0L) {
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 2.5, player.getZ(), 20, 0.8, 0.3, 0.8, 0.05);
      }

      if (now >= next) {
         NEXT_STRIKE.put(player.getUUID(), now + 60L);
         LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
         if (bolt != null) {
            bolt.moveTo(player.position());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
         }

         data.save(player);
         float damage = player.getMaxHealth() * data.realm.strikeFraction();
         if (data.root.has(Element.LIGHTNING)) {
            damage *= 0.5F;
         }

         if (data.path == CultivationPath.BUDDHIST) {
            damage *= 0.6F;
         }

         if (data.origin == Origin.DESERT) {
            damage *= 0.75F;
         }

         if (data.realm == Realm.SPIRIT && data.tribulationLeft % 4 == 0) {
            int tie = 3 - data.tribulationLeft / 4;
            say(player, ChatFormatting.DARK_PURPLE, "message.jalandao.sever." + Math.max(0, Math.min(2, tie)));
            player.addEffect(new MobEffectInstance(tie == 0 ? MobEffects.CONFUSION : (tie == 1 ? MobEffects.MOVEMENT_SLOWDOWN : MobEffects.DARKNESS), 160));
         }

         player.hurt(player.damageSources().lightningBolt(), damage);
         if (player.isAlive()) {
            data = CultivationData.get(player);
            data.tribulationLeft--;
            if (data.tribulationLeft <= 0) {
               NEXT_STRIKE.remove(player.getUUID());
               say(player, ChatFormatting.GOLD, "message.jalandao.tribulation_pass");
               succeed(player, data);
            }

            commit(player, data);
         }
      }
   }

   public static void tick(ServerPlayer player) {
      if (player.isAlive() && !player.isSpectator()) {
         boolean second = player.tickCount % 20 == 0;
         CultivationData data = CultivationData.get(player);
         if (data.meditating) {
            Vec3 spot = MEDITATION_SPOT.get(player.getUUID());
            if (spot == null || spot.distanceToSqr(player.position()) > 0.04) {
               stopMeditation(player, data, "message.jalandao.meditate_broken");
               commit(player, data);
               return;
            }

            if (player.tickCount % 4 == 0) {
               double a = (double)player.tickCount * 0.2;
               ((ServerLevel)player.level())
                  .sendParticles(
                     ParticleTypes.ENCHANT,
                     player.getX() + Math.cos(a),
                     player.getY() + 1.2,
                     player.getZ() + Math.sin(a),
                     2,
                     0.05,
                     0.1,
                     0.05,
                     0.0
                  );
            }
         }

         if (data.tribulationLeft > 0) {
            tickTribulation(player, data);
         } else if (second) {
            if (data.swordFlight) {
               SwordFlight.second(player, data);
            }

            if (data.meditating) {
               meditateSecond(player, data);
            } else if (!data.swordFlight) {
               data.addQi((double)data.maxQi() * 0.01 + 0.5);
            }

            commit(player, data);
         }
      }
   }

   public static void resetTransient(ServerPlayer player, CultivationData data) {
      if (data.meditating) {
         Net.meditation(player, false);
      }

      data.meditating = false;
      data.tribulationLeft = 0;
      MEDITATION_SPOT.remove(player.getUUID());
      NEXT_STRIKE.remove(player.getUUID());
      if (data.swordFlight) {
         SwordFlight.stop(player, data);
      }
   }

   public static void sound(ServerPlayer player, SoundEvent sound, float pitch) {
      player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.0F, pitch);
   }
}

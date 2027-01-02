package com.mrlowpr.jalandao.boss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class BloodElderEntity extends BossEntity {
   public BloodElderEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level, BossKind.DEMON);
   }

   public static Builder attributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 600.0)
         .add(Attributes.ATTACK_DAMAGE, 12.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.ARMOR, 12.0)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
   }

   @Override
   protected BossEntity.Cast chooseCast(LivingEntity target) {
      int choice = this.random.nextInt(this.getPhase() + 1);
      if (this.distanceTo(target) > 9.0F && choice < 2) {
         choice = 0;
      }
      return switch (choice) {
         case 1 -> this.slam();
         case 2 -> this.bloodDrain();
         case 3 -> this.demonThunder();
         default -> this.bloodPalm(target);
      };
   }

   private BossEntity.Cast bloodPalm(LivingEntity target) {
      Vec3 from = this.position();
      Vec3 flat = target.position().subtract(from).multiply(1.0, 0.0, 1.0);
      Vec3 dir = flat.lengthSqr() < 0.01 ? new Vec3(0.0, 0.0, 1.0) : flat.normalize();
      double range = 10.0;
      return new BossEntity.Cast(
         "blood_palm",
         22,
         () -> {
            this.warnLine(from, from.add(dir.yRot(0.6F).scale(range)));
            this.warnLine(from, from.add(dir.yRot(-0.6F).scale(range)));

            for (float a = -0.6F; a <= 0.6F; a += 0.1F) {
               this.burst(ParticleTypes.DAMAGE_INDICATOR, from.add(dir.yRot(a).scale(range)), 1, 0.0);
            }
         },
         () -> {
            this.playSound(SoundEvents.BLAZE_SHOOT, 1.5F, 0.5F);

            for (int i = 2; i <= 9; i++) {
               this.burst(ParticleTypes.CRIMSON_SPORE, from.add(dir.scale((double)i)).add(0.0, 1.0, 0.0), 20, (double)i * 0.12);
            }

            for (Player p : this.victims(this.getBoundingBox().inflate(range))) {
               Vec3 to = p.position().subtract(from);
               if (!(to.length() > range)
                  && (!(to.length() > 1.5) || !(to.multiply(1.0, 0.0, 1.0).normalize().dot(dir) < Math.cos(0.65)))
                  && this.hasLineOfSight(p)
                  && p.hurt(this.damageSources().mobAttack(this), this.power() * 1.2F)) {
                  p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
               }
            }
         }
      );
   }

   private BossEntity.Cast slam() {
      Vec3 center = this.position();
      return new BossEntity.Cast("slam", 24, () -> this.warnCircle(center, 6.0), () -> {
         this.playSound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.8F);
         this.burst(ParticleTypes.EXPLOSION, center.add(0.0, 0.5, 0.0), 14, 3.0);
         this.strikeCircle(center, 6.0, this.power() * 1.3F, p -> launch(p, 0.0, 0.9, 0.0));
      });
   }

   private BossEntity.Cast bloodDrain() {
      Vec3 center = this.position();
      return new BossEntity.Cast("blood_drain", 40, () -> {
         this.warnCircle(center, 9.0);
         this.burst(ParticleTypes.DAMAGE_INDICATOR, center.add(0.0, 2.5, 0.0), 6, 0.8);
      }, () -> {
         this.playSound(SoundEvents.EVOKER_CAST_SPELL, 2.0F, 0.6F);

         for (Player p : this.victims(this.getBoundingBox().inflate(9.0))) {
            if (!(p.distanceToSqr(center) > 81.0) && this.hasLineOfSight(p) && p.hurt(this.damageSources().indirectMagic(this, this), this.power() * 0.8F)) {
               this.heal(this.getMaxHealth() * 0.03F);
               this.burst(ParticleTypes.DAMAGE_INDICATOR, p.position().add(0.0, 1.0, 0.0), 20, 0.5);
            }
         }
      });
   }

   private BossEntity.Cast demonThunder() {
      List<Vec3> marks = new ArrayList<>();

      for (Player p : this.victims(this.getBoundingBox().inflate(24.0))) {
         marks.add(p.position());

         for (int i = 0; i < 2; i++) {
            marks.add(p.position().add((double)(this.random.nextInt(11) - 5), 0.0, (double)(this.random.nextInt(11) - 5)));
         }
      }

      return marks.isEmpty() ? null : new BossEntity.Cast("demon_thunder", 30, () -> marks.forEach(m -> this.warnCircle(m, 2.0)), () -> {
         for (Vec3 m : marks) {
            LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(this.level());
            if (bolt != null) {
               bolt.moveTo(m);
               bolt.setVisualOnly(true);
               this.level().addFreshEntity(bolt);
            }

            this.strikeCircle(m, 2.0, this.power() * 1.6F, px -> {
            });
         }
      });
   }

   @Override
   protected void onPhase(int phase) {
      if (phase == 3) {
         this.speedUp();
      }
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.EVOKER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.EVOKER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.EVOKER_DEATH;
   }
}

package com.mrlowpr.jalandao.boss;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class JadeTigerEntity extends BossEntity {
   public JadeTigerEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level, BossKind.TIGER);
   }

   public static Builder attributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 180.0)
         .add(Attributes.ATTACK_DAMAGE, 7.0)
         .add(Attributes.MOVEMENT_SPEED, 0.32)
         .add(Attributes.ARMOR, 6.0)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
   }

   @Override
   protected BossEntity.Cast chooseCast(LivingEntity target) {
      int choice = this.random.nextInt(this.getPhase());
      if (this.distanceTo(target) > 6.0F) {
         choice = choice == 2 ? 2 : 0;
      }
      return switch (choice) {
         case 1 -> this.roar();
         case 2 -> this.spikes();
         default -> this.pounce(target);
      };
   }

   private BossEntity.Cast pounce(LivingEntity target) {
      Vec3 from = this.position();
      Vec3 to = target.position();
      return new BossEntity.Cast("pounce", 20, () -> {
         this.warnLine(from, to);
         this.warnCircle(to, 2.8);
      }, () -> {
         this.blinkTo(to);
         this.strikeCircle(to, 2.8, this.power() * 1.4F, p -> {
         });
         this.burst(ParticleTypes.SWEEP_ATTACK, to.add(0.0, 0.5, 0.0), 12, 1.2);
         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
      });
   }

   private BossEntity.Cast roar() {
      Vec3 center = this.position();
      return new BossEntity.Cast("roar", 26, () -> this.warnCircle(center, 7.0), () -> {
         this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 1.2F);
         this.burst(ParticleTypes.CLOUD, center.add(0.0, 1.0, 0.0), 80, 3.5);
         this.strikeCircle(center, 7.0, this.power() * 0.8F, p -> {
            Vec3 away = p.position().subtract(center).normalize();
            launch(p, away.x * 1.4, 0.45, away.z * 1.4);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
         });
      });
   }

   private BossEntity.Cast spikes() {
      List<Vec3> marks = this.victims(this.getBoundingBox().inflate(20.0)).stream().<Vec3>map(Entity::position).toList();
      return marks.isEmpty() ? this.roar() : new BossEntity.Cast("spikes", 24, () -> marks.forEach(m -> this.warnCircle(m, 2.0)), () -> {
         this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.5F);

         for (Vec3 m : marks) {
            for (int i = 0; i < 8; i++) {
               this.burst(ParticleTypes.HAPPY_VILLAGER, m.add(0.0, (double)i * 0.3, 0.0), 6, 0.6);
            }

            this.strikeCircle(m, 2.0, this.power() * 1.5F, p -> launch(p, 0.0, 0.8, 0.0));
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
      return SoundEvents.RAVAGER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.RAVAGER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.RAVAGER_DEATH;
   }
}

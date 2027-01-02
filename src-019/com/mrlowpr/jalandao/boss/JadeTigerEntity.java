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
   public JadeTigerEntity(EntityType<? extends Monster> var1, Level var2) {
      super(var1, var2, BossKind.TIGER);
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
   protected BossEntity.Cast chooseCast(LivingEntity var1) {
      int var2 = this.random.nextInt(this.getPhase());
      if (this.distanceTo(var1) > 6.0F) {
         var2 = var2 == 2 ? 2 : 0;
      }
      return switch (var2) {
         case 1 -> this.roar();
         case 2 -> this.spikes();
         default -> this.pounce(var1);
      };
   }

   private BossEntity.Cast pounce(LivingEntity var1) {
      Vec3 var2 = this.position();
      Vec3 var3 = var1.position();
      return new BossEntity.Cast("pounce", 20, () -> {
         this.warnLine(var2, var3);
         this.warnCircle(var3, 2.8);
      }, () -> {
         this.blinkTo(var3);
         this.strikeCircle(var3, 2.8, this.power() * 1.4F, var0 -> {
         });
         this.burst(ParticleTypes.SWEEP_ATTACK, var3.add(0.0, 0.5, 0.0), 12, 1.2);
         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
      });
   }

   private BossEntity.Cast roar() {
      Vec3 var1 = this.position();
      return new BossEntity.Cast("roar", 26, () -> this.warnCircle(var1, 7.0), () -> {
         this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 1.2F);
         this.burst(ParticleTypes.CLOUD, var1.add(0.0, 1.0, 0.0), 80, 3.5);
         this.strikeCircle(var1, 7.0, this.power() * 0.8F, var1xx -> {
            Vec3 var2 = var1xx.position().subtract(var1).normalize();
            launch(var1xx, var2.x * 1.4, 0.45, var2.z * 1.4);
            var1xx.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
         });
      });
   }

   private BossEntity.Cast spikes() {
      List var1 = this.victims(this.getBoundingBox().inflate(20.0)).stream().map(Entity::position).toList();
      return var1.isEmpty() ? this.roar() : new BossEntity.Cast("spikes", 24, () -> var1.forEach(var1xx -> this.warnCircle(var1xx, 2.0)), () -> {
         this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.5F);

         for (Vec3 var3 : var1) {
            for (int var4 = 0; var4 < 8; var4++) {
               this.burst(ParticleTypes.HAPPY_VILLAGER, var3.add(0.0, (double)var4 * 0.3, 0.0), 6, 0.6);
            }

            this.strikeCircle(var3, 2.0, this.power() * 1.5F, var0 -> launch(var0, 0.0, 0.8, 0.0));
         }
      });
   }

   @Override
   protected void onPhase(int var1) {
      if (var1 == 3) {
         this.speedUp();
      }
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.RAVAGER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource var1) {
      return SoundEvents.RAVAGER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.RAVAGER_DEATH;
   }
}

package com.mrlowpr.jalandao.boss;

import java.util.ArrayList;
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
   public BloodElderEntity(EntityType<? extends Monster> var1, Level var2) {
      super(var1, var2, BossKind.DEMON);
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
   protected BossEntity.Cast chooseCast(LivingEntity var1) {
      int var2 = this.random.nextInt(this.getPhase() + 1);
      if (this.distanceTo(var1) > 9.0F && var2 < 2) {
         var2 = 0;
      }
      return switch (var2) {
         case 1 -> this.slam();
         case 2 -> this.bloodDrain();
         case 3 -> this.demonThunder();
         default -> this.bloodPalm(var1);
      };
   }

   private BossEntity.Cast bloodPalm(LivingEntity var1) {
      Vec3 var2 = this.position();
      Vec3 var3 = var1.position().subtract(var2).multiply(1.0, 0.0, 1.0);
      Vec3 var4 = var3.lengthSqr() < 0.01 ? new Vec3(0.0, 0.0, 1.0) : var3.normalize();
      double var5 = 10.0;
      return new BossEntity.Cast(
         "blood_palm",
         22,
         () -> {
            this.warnLine(var2, var2.add(var4.yRot(0.6F).scale(var5)));
            this.warnLine(var2, var2.add(var4.yRot(-0.6F).scale(var5)));

            for (float var5x = -0.6F; var5x <= 0.6F; var5x += 0.1F) {
               this.burst(ParticleTypes.DAMAGE_INDICATOR, var2.add(var4.yRot(var5x).scale(var5)), 1, 0.0);
            }
         },
         () -> {
            this.playSound(SoundEvents.BLAZE_SHOOT, 1.5F, 0.5F);

            for (int var5x = 2; var5x <= 9; var5x++) {
               this.burst(ParticleTypes.CRIMSON_SPORE, var2.add(var4.scale((double)var5x)).add(0.0, 1.0, 0.0), 20, (double)var5x * 0.12);
            }

            for (Player var6 : this.victims(this.getBoundingBox().inflate(var5))) {
               Vec3 var7 = var6.position().subtract(var2);
               if (!(var7.length() > var5)
                  && (!(var7.length() > 1.5) || !(var7.multiply(1.0, 0.0, 1.0).normalize().dot(var4) < Math.cos(0.65)))
                  && this.hasLineOfSight(var6)
                  && var6.hurt(this.damageSources().mobAttack(this), this.power() * 1.2F)) {
                  var6.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
               }
            }
         }
      );
   }

   private BossEntity.Cast slam() {
      Vec3 var1 = this.position();
      return new BossEntity.Cast("slam", 24, () -> this.warnCircle(var1, 6.0), () -> {
         this.playSound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.8F);
         this.burst(ParticleTypes.EXPLOSION, var1.add(0.0, 0.5, 0.0), 14, 3.0);
         this.strikeCircle(var1, 6.0, this.power() * 1.3F, var0 -> launch(var0, 0.0, 0.9, 0.0));
      });
   }

   private BossEntity.Cast bloodDrain() {
      Vec3 var1 = this.position();
      return new BossEntity.Cast("blood_drain", 40, () -> {
         this.warnCircle(var1, 9.0);
         this.burst(ParticleTypes.DAMAGE_INDICATOR, var1.add(0.0, 2.5, 0.0), 6, 0.8);
      }, () -> {
         this.playSound(SoundEvents.EVOKER_CAST_SPELL, 2.0F, 0.6F);

         for (Player var3 : this.victims(this.getBoundingBox().inflate(9.0))) {
            if (!(var3.distanceToSqr(var1) > 81.0) && this.hasLineOfSight(var3) && var3.hurt(this.damageSources().indirectMagic(this, this), this.power() * 0.8F)) {
               this.heal(this.getMaxHealth() * 0.03F);
               this.burst(ParticleTypes.DAMAGE_INDICATOR, var3.position().add(0.0, 1.0, 0.0), 20, 0.5);
            }
         }
      });
   }

   private BossEntity.Cast demonThunder() {
      ArrayList var1 = new ArrayList();

      for (Player var3 : this.victims(this.getBoundingBox().inflate(24.0))) {
         var1.add(var3.position());

         for (int var4 = 0; var4 < 2; var4++) {
            var1.add(var3.position().add((double)(this.random.nextInt(11) - 5), 0.0, (double)(this.random.nextInt(11) - 5)));
         }
      }

      return var1.isEmpty() ? null : new BossEntity.Cast("demon_thunder", 30, () -> var1.forEach(var1xx -> this.warnCircle(var1xx, 2.0)), () -> {
         for (Vec3 var3x : var1) {
            LightningBolt var4x = (LightningBolt)EntityType.LIGHTNING_BOLT.create(this.level());
            if (var4x != null) {
               var4x.moveTo(var3x);
               var4x.setVisualOnly(true);
               this.level().addFreshEntity(var4x);
            }

            this.strikeCircle(var3x, 2.0, this.power() * 1.6F, var0 -> {
            });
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
      return SoundEvents.EVOKER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource var1) {
      return SoundEvents.EVOKER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.EVOKER_DEATH;
   }
}

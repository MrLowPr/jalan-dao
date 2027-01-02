package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.registry.ModContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TombRemnantEntity extends BossEntity {
   public static final String SERVANT = "jalandao_servant";

   public TombRemnantEntity(EntityType<? extends Monster> var1, Level var2) {
      super(var1, var2, BossKind.REMNANT);
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack((ItemLike)ModContent.SOUL_SWORD.get()));
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
   }

   public static Builder attributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 320.0)
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.MOVEMENT_SPEED, 0.28)
         .add(Attributes.ARMOR, 10.0)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
   }

   @Override
   protected BossEntity.Cast chooseCast(LivingEntity var1) {
      if (this.distanceTo(var1) > 7.0F && this.random.nextBoolean()) {
         return this.shadowStep(var1);
      } else {
         int var2 = this.random.nextInt(this.getPhase() + 1);

         return switch (var2) {
            case 1 -> this.shadowStep(var1);
            case 2 -> this.servants().size() < 3 ? this.callServants() : this.swordSlash(var1);
            case 3 -> this.swordRain();
            default -> this.swordSlash(var1);
         };
      }
   }

   private BossEntity.Cast swordSlash(LivingEntity var1) {
      Vec3 var2 = this.position();
      Vec3 var3 = var1.position().subtract(var2).multiply(1.0, 0.0, 1.0);
      Vec3 var4 = var3.lengthSqr() < 0.01 ? new Vec3(0.0, 0.0, 1.0) : var3.normalize();
      Vec3 var5 = var2.add(var4.scale(14.0));
      return new BossEntity.Cast("sword_slash", 20, () -> this.warnLine(var2, var5), () -> {
         for (int var4x = 1; var4x <= 12; var4x++) {
            this.burst(ParticleTypes.SWEEP_ATTACK, var2.add(var4.scale((double)var4x)).add(0.0, 1.0, 0.0), 2, 0.3);
         }

         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.8F);
         this.strikeLine(var2, var5, 1.1, 10.0F + this.power());
      });
   }

   private BossEntity.Cast shadowStep(LivingEntity var1) {
      Vec3 var2 = var1.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
      Vec3 var3 = var1.position().subtract(var2.scale(1.8));
      return new BossEntity.Cast("shadow_step", 14, () -> this.warnCircle(var3, 1.6), () -> {
         this.blinkTo(var3);
         this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 0.7F);
         this.strikeCircle(this.position(), 2.8, this.power(), var0 -> {
         });
      });
   }

   private List<Skeleton> servants() {
      return this.level().getEntitiesOfClass(Skeleton.class, this.getBoundingBox().inflate(20.0), var0 -> var0.isAlive() && var0.getTags().contains("jalandao_servant"));
   }

   private BossEntity.Cast callServants() {
      List var1 = List.of(this.position().add(2.0, 0.0, 0.0), this.position().add(-2.0, 0.0, 0.0));
      return new BossEntity.Cast(
         "servants", 30, () -> var1.forEach(var1xx -> this.burst(ParticleTypes.SOUL, var1xx.add(0.0, 0.5, 0.0), 8, 0.4)), () -> {
            for (Vec3 var3 : var1) {
               Skeleton var4 = (Skeleton)EntityType.SKELETON.create(this.level());
               if (var4 != null) {
                  var4.moveTo(var3.x, var3.y, var3.z, this.getYRot(), 0.0F);
                  if (!this.level().noCollision(var4)) {
                     var4.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                  }

                  var4.addTag("jalandao_servant");
                  var4.setCustomName(Component.translatable("entity.jalandao.tomb_servant"));
                  var4.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
                  var4.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
                  var4.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
                  var4.setDropChance(EquipmentSlot.HEAD, 0.0F);
                  var4.setTarget(this.getTarget());
                  this.level().addFreshEntity(var4);
               }
            }

            this.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, 0.6F);
         }
      );
   }

   private BossEntity.Cast swordRain() {
      ArrayList var1 = new ArrayList();

      for (Player var3 : this.victims(this.getBoundingBox().inflate(20.0))) {
         var1.add(var3.position());

         for (int var4 = 0; var4 < 4; var4++) {
            var1.add(var3.position().add((double)(this.random.nextInt(9) - 4), 0.0, (double)(this.random.nextInt(9) - 4)));
         }
      }

      return var1.isEmpty() ? null : new BossEntity.Cast("sword_rain", 30, () -> var1.forEach(var1xx -> this.warnCircle(var1xx, 1.6)), () -> {
         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 1.4F);

         for (Vec3 var3x : var1) {
            for (int var4x = 0; var4x < 10; var4x++) {
               this.burst(ParticleTypes.END_ROD, var3x.add(0.0, (double)var4x * 0.4, 0.0), 2, 0.1);
            }

            this.strikeCircle(var3x, 1.6, 9.0F + this.power(), var0 -> {
            });
         }
      });
   }

   @Override
   protected void onDefeat() {
      this.servants().forEach(var0 -> var0.kill());
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.WITHER_SKELETON_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource var1) {
      return SoundEvents.WITHER_SKELETON_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.WITHER_SKELETON_DEATH;
   }
}

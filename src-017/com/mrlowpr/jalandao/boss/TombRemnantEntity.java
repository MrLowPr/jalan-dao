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

   public TombRemnantEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level, BossKind.REMNANT);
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
   protected BossEntity.Cast chooseCast(LivingEntity target) {
      if (this.distanceTo(target) > 7.0F && this.random.nextBoolean()) {
         return this.shadowStep(target);
      } else {
         int choice = this.random.nextInt(this.getPhase() + 1);

         return switch (choice) {
            case 1 -> this.shadowStep(target);
            case 2 -> this.servants().size() < 3 ? this.callServants() : this.swordSlash(target);
            case 3 -> this.swordRain();
            default -> this.swordSlash(target);
         };
      }
   }

   private BossEntity.Cast swordSlash(LivingEntity target) {
      Vec3 from = this.position();
      Vec3 flat = target.position().subtract(from).multiply(1.0, 0.0, 1.0);
      Vec3 dir = flat.lengthSqr() < 0.01 ? new Vec3(0.0, 0.0, 1.0) : flat.normalize();
      Vec3 to = from.add(dir.scale(14.0));
      return new BossEntity.Cast("sword_slash", 20, () -> this.warnLine(from, to), () -> {
         for (int i = 1; i <= 12; i++) {
            this.burst(ParticleTypes.SWEEP_ATTACK, from.add(dir.scale((double)i)).add(0.0, 1.0, 0.0), 2, 0.3);
         }

         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.8F);
         this.strikeLine(from, to, 1.1, 10.0F + this.power());
      });
   }

   private BossEntity.Cast shadowStep(LivingEntity target) {
      Vec3 look = target.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
      Vec3 spot = target.position().subtract(look.scale(1.8));
      return new BossEntity.Cast("shadow_step", 14, () -> this.warnCircle(spot, 1.6), () -> {
         this.blinkTo(spot);
         this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 0.7F);
         this.strikeCircle(this.position(), 2.8, this.power(), p -> {
         });
      });
   }

   private List<Skeleton> servants() {
      return this.level().getEntitiesOfClass(Skeleton.class, this.getBoundingBox().inflate(20.0), s -> s.isAlive() && s.getTags().contains("jalandao_servant"));
   }

   private BossEntity.Cast callServants() {
      List<Vec3> spots = List.of(this.position().add(2.0, 0.0, 0.0), this.position().add(-2.0, 0.0, 0.0));
      return new BossEntity.Cast("servants", 30, () -> spots.forEach(s -> this.burst(ParticleTypes.SOUL, s.add(0.0, 0.5, 0.0), 8, 0.4)), () -> {
         for (Vec3 spot : spots) {
            Skeleton servant = (Skeleton)EntityType.SKELETON.create(this.level());
            if (servant != null) {
               servant.moveTo(spot.x, spot.y, spot.z, this.getYRot(), 0.0F);
               if (!this.level().noCollision(servant)) {
                  servant.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
               }

               servant.addTag("jalandao_servant");
               servant.setCustomName(Component.translatable("entity.jalandao.tomb_servant"));
               servant.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
               servant.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
               servant.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
               servant.setDropChance(EquipmentSlot.HEAD, 0.0F);
               servant.setTarget(this.getTarget());
               this.level().addFreshEntity(servant);
            }
         }

         this.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, 0.6F);
      });
   }

   private BossEntity.Cast swordRain() {
      List<Vec3> marks = new ArrayList<>();

      for (Player p : this.victims(this.getBoundingBox().inflate(20.0))) {
         marks.add(p.position());

         for (int i = 0; i < 4; i++) {
            marks.add(p.position().add((double)(this.random.nextInt(9) - 4), 0.0, (double)(this.random.nextInt(9) - 4)));
         }
      }

      return marks.isEmpty() ? null : new BossEntity.Cast("sword_rain", 30, () -> marks.forEach(m -> this.warnCircle(m, 1.6)), () -> {
         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 1.4F);

         for (Vec3 m : marks) {
            for (int ix = 0; ix < 10; ix++) {
               this.burst(ParticleTypes.END_ROD, m.add(0.0, (double)ix * 0.4, 0.0), 2, 0.1);
            }

            this.strikeCircle(m, 1.6, 9.0F + this.power(), px -> {
            });
         }
      });
   }

   @Override
   protected void onDefeat() {
      this.servants().forEach(s -> s.kill());
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.WITHER_SKELETON_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.WITHER_SKELETON_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.WITHER_SKELETON_DEATH;
   }
}

package com.mrlowpr.jalandao.beast;

import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class BeastEntity extends Monster {
   private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(BeastEntity.class, EntityDataSerializers.BOOLEAN);
   private static final float MAX_HIT_FRACTION = 0.2F;
   private final BeastKind kind;
   @Nullable
   private final ServerBossEvent bar;
   private final int[] cooldowns;
   @Nullable
   private Skill casting;
   private int castTicks;
   private int pause = 40;
   private int shield;
   private int bite;
   private boolean reborn;

   public BeastEntity(EntityType<? extends Monster> var1, Level var2, BeastKind var3) {
      super(var1, var2);
      this.kind = var3;
      this.cooldowns = new int[var3.skills.length];
      this.bar = var3.tier == BeastKind.Tier.COMMON
         ? null
         : new ServerBossEvent(Component.translatable("entity.jalandao." + var3.id), barColor(var3), BossBarOverlay.PROGRESS);

      this.xpReward = switch (var3.tier) {
         case COMMON -> 8;
         case RULER -> 60;
         default -> 200;
      };
      if (var2 != null && !var2.isClientSide) {
         this.addGoals();
      }
   }

   private static BossBarColor barColor(BeastKind var0) {
      return switch (var0.tier) {
         case LEGEND -> BossBarColor.YELLOW;
         case FIEND -> BossBarColor.PURPLE;
         default -> BossBarColor.RED;
      };
   }

   private void addGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      if (!this.kind.flies) {
         this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
      }

      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      if (this.kind != BeastKind.QILIN) {
         this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      }
   }

   public static Builder attributes(BeastKind var0) {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, var0.health)
         .add(Attributes.ATTACK_DAMAGE, var0.damage)
         .add(Attributes.MOVEMENT_SPEED, var0.speed)
         .add(Attributes.FOLLOW_RANGE, var0.tier == BeastKind.Tier.COMMON ? 24.0 : 48.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, var0.tier == BeastKind.Tier.COMMON ? 0.1 : 0.8);
   }

   public BeastKind kind() {
      return this.kind;
   }

   public boolean isCasting() {
      return (Boolean)this.entityData.get(CASTING);
   }

   void shield(int var1) {
      this.shield = var1;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CASTING, false);
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.bar != null) {
         this.bar.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));
      }

      if (this.shield > 0) {
         this.shield--;
      }

      if (this.bite > 0) {
         this.bite--;
      }

      if (this.pause > 0) {
         this.pause--;
      }

      for (int var1 = 0; var1 < this.cooldowns.length; var1++) {
         if (this.cooldowns[var1] > 0) {
            this.cooldowns[var1]--;
         }
      }

      LivingEntity var3 = this.getTarget();
      if (this.kind.flies) {
         this.fly(var3);
      }

      if (this.casting != null) {
         ServerLevel var2 = (ServerLevel)this.level();
         if (--this.castTicks > 0) {
            if (this.castTicks % 4 == 0) {
               BeastSkills.warn(var2, this, this.casting);
            }

            return;
         }

         BeastSkills.strike(var2, this, this.casting, var3);
         this.casting = null;
         this.entityData.set(CASTING, false);
         this.pause = this.kind.tier == BeastKind.Tier.COMMON ? 40 : 20;
      } else if (var3 != null && var3.isAlive() && this.pause == 0) {
         this.choose(var3);
      }
   }

   private void choose(LivingEntity var1) {
      double var2 = (double)this.distanceTo(var1);
      ArrayList var4 = new ArrayList();

      for (int var5 = 0; var5 < this.kind.skills.length; var5++) {
         Skill var6 = this.kind.skills[var5];
         if (this.cooldowns[var5] <= 0
            && !(var2 > (double)((float)var6.range + this.getBbWidth() / 2.0F))
            && (var6 != Skill.BLESSING || !(this.getHealth() > this.getMaxHealth() * 0.6F))
            && (var6 != Skill.SHELL || !(this.getHealth() > this.getMaxHealth() * 0.7F))
            && this.hasLineOfSight(var1)) {
            var4.add(var5);
         }
      }

      if (!var4.isEmpty()) {
         int var7 = (Integer)var4.get(this.random.nextInt(var4.size()));
         this.casting = this.kind.skills[var7];
         this.cooldowns[var7] = this.casting.cooldown;
         this.castTicks = this.casting.windup;
         this.entityData.set(CASTING, true);
      }
   }

   private void fly(@Nullable LivingEntity var1) {
      if (var1 != null && var1.isAlive()) {
         this.setNoGravity(true);
         this.getNavigation().stop();
         boolean var7 = this.tickCount % 90 > 60;
         Vec3 var3 = var1.position().add(0.0, var7 ? 0.2 : 5.0, 0.0);
         Vec3 var4 = var3.subtract(this.position());
         if (!var7 && var4.horizontalDistance() < 6.0) {
            var4 = new Vec3(-var4.z * 0.3, var4.y, var4.x * 0.3);
         }

         Vec3 var5 = var4.lengthSqr() < 1.0 ? Vec3.ZERO : var4.normalize().scale(this.kind.speed * (var7 ? 1.8 : 1.1));
         this.setDeltaMovement(this.getDeltaMovement().scale(0.85).add(var5.scale(0.15)));
         float var6 = (float)(Mth.atan2(var1.getZ() - this.getZ(), var1.getX() - this.getX()) * 180.0F / (float)Math.PI) - 90.0F;
         this.setYRot(var6);
         this.yBodyRot = var6;
         this.yHeadRot = var6;
         if (this.bite == 0 && this.getBoundingBox().inflate(1.0).intersects(var1.getBoundingBox())) {
            this.doHurtTarget(var1);
            this.bite = 25;
         }
      } else {
         this.setNoGravity(false);
         Vec3 var2 = this.getDeltaMovement();
         if (var2.y < -0.15) {
            this.setDeltaMovement(var2.x, -0.15, var2.z);
         }
      }
   }

   public boolean doHurtTarget(Entity var1) {
      if (!super.doHurtTarget(var1)) {
         return false;
      } else {
         if (var1 instanceof LivingEntity var2) {
            switch (this.kind.onHit) {
               case POISON:
                  var2.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this);
                  break;
               case WITHER:
                  var2.addEffect(new MobEffectInstance(MobEffects.WITHER, 80), this);
                  break;
               case FROST:
                  var2.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
                  var2.setTicksFrozen(var2.getTicksRequiredToFreeze() + 60);
                  break;
               case FIRE:
                  var2.setSecondsOnFire(5);
               case NONE:
            }
         }

         return true;
      }
   }

   public boolean hurt(DamageSource var1, float var2) {
      if (!var1.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (this.kind.tier != BeastKind.Tier.COMMON) {
            var2 = Math.min(var2, this.getMaxHealth() * 0.2F);
         }

         if (this.shield > 0) {
            var2 *= 0.25F;
         }

         if (this.kind == BeastKind.FENGHUANG && !this.reborn && var2 >= this.getHealth() && this.level() instanceof ServerLevel var3) {
            this.reborn = true;
            this.setHealth(this.getMaxHealth() * 0.5F);
            var3.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 120, 1.5, 1.5, 1.5, 0.15);
            this.playSound(SoundEvents.TOTEM_USE, 2.0F, 1.0F);
            return false;
         }
      }

      return super.hurt(var1, var2);
   }

   public boolean causeFallDamage(float var1, float var2, DamageSource var3) {
      return !this.kind.flies && super.causeFallDamage(var1, var2, var3);
   }

   public boolean canBreatheUnderwater() {
      return this.kind == BeastKind.JIALONG || this.kind == BeastKind.XUANWU || this.kind == BeastKind.ZHENLONG || this.kind == BeastKind.QINGLONG;
   }

   public void startSeenByPlayer(ServerPlayer var1) {
      super.startSeenByPlayer(var1);
      if (this.bar != null) {
         this.bar.addPlayer(var1);
      }
   }

   public void stopSeenByPlayer(ServerPlayer var1) {
      super.stopSeenByPlayer(var1);
      if (this.bar != null) {
         this.bar.removePlayer(var1);
      }
   }

   public void addAdditionalSaveData(CompoundTag var1) {
      super.addAdditionalSaveData(var1);
      var1.putBoolean("Reborn", this.reborn);
   }

   public void readAdditionalSaveData(CompoundTag var1) {
      super.readAdditionalSaveData(var1);
      this.reborn = var1.getBoolean("Reborn");
   }

   protected SoundEvent getAmbientSound() {
      return switch (this.kind) {
         case FENGLAN -> SoundEvents.WOLF_GROWL;
         case DUWU_MANG -> SoundEvents.CAT_HISS;
         case XIANGYA_ZHU -> SoundEvents.PIG_AMBIENT;
         case ZILEI_DIAO, FENGHUANG, ZHUQUE -> SoundEvents.PARROT_AMBIENT;
         case JIUWEI_YAOHU -> SoundEvents.FOX_SCREECH;
         case XUANBING_XIONG -> SoundEvents.POLAR_BEAR_WARNING;
         case JIALONG, ZHENLONG, QINGLONG -> SoundEvents.ENDER_DRAGON_GROWL;
         case XUANWU -> SoundEvents.TURTLE_AMBIENT_LAND;
         case BAIHU -> SoundEvents.CAT_HISS;
         case QILIN -> SoundEvents.AMETHYST_BLOCK_CHIME;
         case JINSHA_XIE -> SoundEvents.SILVERFISH_AMBIENT;
         default -> SoundEvents.RAVAGER_AMBIENT;
      };
   }

   protected SoundEvent getHurtSound(DamageSource var1) {
      return SoundEvents.RAVAGER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.RAVAGER_DEATH;
   }

   public int getAmbientSoundInterval() {
      return this.kind.tier == BeastKind.Tier.COMMON ? 160 : 300;
   }
}

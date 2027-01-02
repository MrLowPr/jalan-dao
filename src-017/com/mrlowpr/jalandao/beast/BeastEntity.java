package com.mrlowpr.jalandao.beast;

import java.util.ArrayList;
import java.util.List;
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

   public BeastEntity(EntityType<? extends Monster> type, Level level, BeastKind kind) {
      super(type, level);
      this.kind = kind;
      this.cooldowns = new int[kind.skills.length];
      this.bar = kind.tier == BeastKind.Tier.COMMON
         ? null
         : new ServerBossEvent(Component.translatable("entity.jalandao." + kind.id), barColor(kind), BossBarOverlay.PROGRESS);

      this.xpReward = switch (kind.tier) {
         case COMMON -> 8;
         case RULER -> 60;
         default -> 200;
      };
      if (level != null && !level.isClientSide) {
         this.addGoals();
      }
   }

   private static BossBarColor barColor(BeastKind kind) {
      return switch (kind.tier) {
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

   public static Builder attributes(BeastKind kind) {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, kind.health)
         .add(Attributes.ATTACK_DAMAGE, kind.damage)
         .add(Attributes.MOVEMENT_SPEED, kind.speed)
         .add(Attributes.FOLLOW_RANGE, kind.tier == BeastKind.Tier.COMMON ? 24.0 : 48.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, kind.tier == BeastKind.Tier.COMMON ? 0.1 : 0.8);
   }

   public BeastKind kind() {
      return this.kind;
   }

   public boolean isCasting() {
      return (Boolean)this.entityData.get(CASTING);
   }

   void shield(int ticks) {
      this.shield = ticks;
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

      for (int i = 0; i < this.cooldowns.length; i++) {
         if (this.cooldowns[i] > 0) {
            this.cooldowns[i]--;
         }
      }

      LivingEntity target = this.getTarget();
      if (this.kind.flies) {
         this.fly(target);
      }

      if (this.casting != null) {
         ServerLevel level = (ServerLevel)this.level();
         if (--this.castTicks > 0) {
            if (this.castTicks % 4 == 0) {
               BeastSkills.warn(level, this, this.casting);
            }

            return;
         }

         BeastSkills.strike(level, this, this.casting, target);
         this.casting = null;
         this.entityData.set(CASTING, false);
         this.pause = this.kind.tier == BeastKind.Tier.COMMON ? 40 : 20;
      } else if (target != null && target.isAlive() && this.pause == 0) {
         this.choose(target);
      }
   }

   private void choose(LivingEntity target) {
      double distance = (double)this.distanceTo(target);
      List<Integer> ready = new ArrayList<>();

      for (int i = 0; i < this.kind.skills.length; i++) {
         Skill skill = this.kind.skills[i];
         if (this.cooldowns[i] <= 0
            && !(distance > (double)((float)skill.range + this.getBbWidth() / 2.0F))
            && (skill != Skill.BLESSING || !(this.getHealth() > this.getMaxHealth() * 0.6F))
            && (skill != Skill.SHELL || !(this.getHealth() > this.getMaxHealth() * 0.7F))
            && this.hasLineOfSight(target)) {
            ready.add(i);
         }
      }

      if (!ready.isEmpty()) {
         int pick = ready.get(this.random.nextInt(ready.size()));
         this.casting = this.kind.skills[pick];
         this.cooldowns[pick] = this.casting.cooldown;
         this.castTicks = this.casting.windup;
         this.entityData.set(CASTING, true);
      }
   }

   private void fly(@Nullable LivingEntity target) {
      if (target != null && target.isAlive()) {
         this.setNoGravity(true);
         this.getNavigation().stop();
         boolean swoop = this.tickCount % 90 > 60;
         Vec3 goal = target.position().add(0.0, swoop ? 0.2 : 5.0, 0.0);
         Vec3 to = goal.subtract(this.position());
         if (!swoop && to.horizontalDistance() < 6.0) {
            to = new Vec3(-to.z * 0.3, to.y, to.x * 0.3);
         }

         Vec3 wanted = to.lengthSqr() < 1.0 ? Vec3.ZERO : to.normalize().scale(this.kind.speed * (swoop ? 1.8 : 1.1));
         this.setDeltaMovement(this.getDeltaMovement().scale(0.85).add(wanted.scale(0.15)));
         float yaw = (float)(Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * 180.0F / (float)Math.PI) - 90.0F;
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.yHeadRot = yaw;
         if (this.bite == 0 && this.getBoundingBox().inflate(1.0).intersects(target.getBoundingBox())) {
            this.doHurtTarget(target);
            this.bite = 25;
         }
      } else {
         this.setNoGravity(false);
         Vec3 motion = this.getDeltaMovement();
         if (motion.y < -0.15) {
            this.setDeltaMovement(motion.x, -0.15, motion.z);
         }
      }
   }

   public boolean doHurtTarget(Entity target) {
      if (!super.doHurtTarget(target)) {
         return false;
      } else {
         if (target instanceof LivingEntity living) {
            switch (this.kind.onHit) {
               case POISON:
                  living.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this);
                  break;
               case WITHER:
                  living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80), this);
                  break;
               case FROST:
                  living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
                  living.setTicksFrozen(living.getTicksRequiredToFreeze() + 60);
                  break;
               case FIRE:
                  living.setSecondsOnFire(5);
               case NONE:
            }
         }

         return true;
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (this.kind.tier != BeastKind.Tier.COMMON) {
            amount = Math.min(amount, this.getMaxHealth() * 0.2F);
         }

         if (this.shield > 0) {
            amount *= 0.25F;
         }

         if (this.kind == BeastKind.FENGHUANG && !this.reborn && amount >= this.getHealth() && this.level() instanceof ServerLevel level) {
            this.reborn = true;
            this.setHealth(this.getMaxHealth() * 0.5F);
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 120, 1.5, 1.5, 1.5, 0.15);
            this.playSound(SoundEvents.TOTEM_USE, 2.0F, 1.0F);
            return false;
         }
      }

      return super.hurt(source, amount);
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return !this.kind.flies && super.causeFallDamage(distance, multiplier, source);
   }

   public boolean canBreatheUnderwater() {
      return this.kind == BeastKind.JIALONG || this.kind == BeastKind.XUANWU || this.kind == BeastKind.ZHENLONG;
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      if (this.bar != null) {
         this.bar.addPlayer(player);
      }
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      if (this.bar != null) {
         this.bar.removePlayer(player);
      }
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Reborn", this.reborn);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.reborn = tag.getBoolean("Reborn");
   }

   protected SoundEvent getAmbientSound() {
      return switch (this.kind) {
         case FENGLAN -> SoundEvents.WOLF_GROWL;
         case DUWU_MANG -> SoundEvents.CAT_HISS;
         case XIANGYA_ZHU -> SoundEvents.PIG_AMBIENT;
         case ZILEI_DIAO, FENGHUANG -> SoundEvents.PARROT_AMBIENT;
         case JIUWEI_YAOHU -> SoundEvents.FOX_SCREECH;
         case XUANBING_XIONG -> SoundEvents.POLAR_BEAR_WARNING;
         case JIALONG, ZHENLONG -> SoundEvents.ENDER_DRAGON_GROWL;
         case XUANWU -> SoundEvents.TURTLE_AMBIENT_LAND;
         case QILIN -> SoundEvents.AMETHYST_BLOCK_CHIME;
         case JINSHA_XIE -> SoundEvents.SILVERFISH_AMBIENT;
         default -> SoundEvents.RAVAGER_AMBIENT;
      };
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.RAVAGER_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.RAVAGER_DEATH;
   }

   public int getAmbientSoundInterval() {
      return this.kind.tier == BeastKind.Tier.COMMON ? 160 : 300;
   }
}

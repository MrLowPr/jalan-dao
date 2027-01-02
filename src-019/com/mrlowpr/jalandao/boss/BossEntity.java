package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public abstract class BossEntity extends Monster {
   private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(BossEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(BossEntity.class, EntityDataSerializers.BOOLEAN);
   private static final UUID PLAYER_SCALING = UUID.fromString("5b0f4c1e-0a51-4c53-9d55-6a1f0f1c0b01");
   private static final DustParticleOptions DANGER = new DustParticleOptions(new Vector3f(1.0F, 0.12F, 0.08F), 1.6F);
   private static final int ARENA = 24;
   private static final int ABANDON_SECONDS = 30;
   public static final float MAX_HIT_FRACTION = 0.15F;
   private final BossKind kind;
   private final ServerBossEvent bar;
   private final Set<UUID> participants = new HashSet<>();
   private final Set<UUID> suppressed = new HashSet<>();
   private BlockPos home;
   private BlockPos seal;
   private BossEntity.Cast cast;
   private int castTicks;
   private int castCooldown = 60;
   private int shield;
   private int lonely;
   private int idle;

   protected BossEntity(EntityType<? extends Monster> var1, Level var2, BossKind var3) {
      super(var1, var2);
      this.kind = var3;
      this.bar = new ServerBossEvent(this.getDisplayName(), var3.barColor, BossBarOverlay.NOTCHED_10);
      this.xpReward = var3.xp;
      this.setPersistenceRequired();
   }

   public BossKind kind() {
      return this.kind;
   }

   public int getPhase() {
      return (Integer)this.entityData.get(PHASE);
   }

   public boolean isCasting() {
      return (Boolean)this.entityData.get(CASTING);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(PHASE, 1);
      this.entityData.define(CASTING, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true) {
         public boolean canUse() {
            return BossEntity.this.cast == null && super.canUse();
         }

         public boolean canContinueToUse() {
            return BossEntity.this.cast == null && super.canContinueToUse();
         }
      });
      this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, false));
   }

   public void awaken(BlockPos var1, @Nullable BlockPos var2, int var3) {
      this.home = var1.immutable();
      this.seal = var2 == null ? null : var2.immutable();
      AttributeInstance var4 = this.getAttribute(Attributes.MAX_HEALTH);
      if (var4 != null && var3 > 1) {
         var4.addPermanentModifier(new AttributeModifier(PLAYER_SCALING, "jalandao_players", 0.5 * (double)(var3 - 1), Operation.MULTIPLY_BASE));
      }

      this.setHealth(this.getMaxHealth());
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.home == null) {
         this.home = this.blockPosition();
      }

      if (this.shield > 0) {
         this.shield--;
      }

      this.updatePhase();
      this.bar.setProgress(this.getHealth() / this.getMaxHealth());
      if (this.tickCount % 20 == 0) {
         this.guardArena();
      }

      if (!this.isRemoved()) {
         this.updateCast();
      }
   }

   private void updatePhase() {
      float var1 = this.getHealth() / this.getMaxHealth();
      int var2 = var1 <= 0.33333334F ? 3 : (var1 <= 0.6666667F ? 2 : 1);
      if (var2 > this.getPhase()) {
         this.entityData.set(PHASE, var2);
         this.shield = 40;
         this.stopCast();
         this.castCooldown = 40;
         this.burst(ParticleTypes.EXPLOSION, this.position().add(0.0, 1.0, 0.0), 6, 1.2);
         this.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, var2 == 3 ? 0.7F : 1.0F);
         this.announce(
            Component.translatable(
                  "message.jalandao.boss.phase", new Object[]{this.getDisplayName(), Component.translatable("boss.jalandao." + this.kind.id + ".phase" + var2)}
               )
               .withStyle(ChatFormatting.LIGHT_PURPLE)
         );
         this.onPhase(var2);
      }
   }

   private void guardArena() {
      if (this.distanceToSqr(Vec3.atBottomCenterOf(this.home)) > 576.0) {
         this.teleportTo((double)this.home.getX() + 0.5, (double)this.home.getY(), (double)this.home.getZ() + 0.5);
         this.getNavigation().stop();
      }

      boolean var1 = !this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0), var0 -> var0.isAlive() && !var0.isSpectator()).isEmpty();
      this.lonely = var1 ? 0 : this.lonely + 1;
      if (this.lonely >= 30) {
         this.releaseSeal();
         this.discard();
      } else {
         this.idle = this.getTarget() == null ? this.idle + 1 : 0;
         if (this.idle > 10 && this.getHealth() < this.getMaxHealth()) {
            this.heal(this.getMaxHealth() * 0.02F);
            if (this.getHealth() >= this.getMaxHealth()) {
               this.entityData.set(PHASE, 1);
               this.participants.clear();
               this.removeAllEffects();
            }
         }
      }
   }

   private void updateCast() {
      if (this.cast != null) {
         this.getNavigation().stop();
         if (this.castTicks % 4 == 0) {
            this.cast.warn().run();
         }

         if (--this.castTicks <= 0) {
            BossEntity.Cast var5 = this.cast;
            this.stopCast();
            var5.strike().run();
            this.castCooldown = 120 - this.getPhase() * 20;
         }
      } else {
         LivingEntity var1 = this.getTarget();
         if (var1 != null && var1.isAlive() && --this.castCooldown <= 0) {
            BossEntity.Cast var2 = this.chooseCast(var1);
            if (var2 == null) {
               this.castCooldown = 20;
            } else {
               this.cast = var2;
               this.castTicks = var2.windup();
               this.entityData.set(CASTING, true);
               this.getLookControl().setLookAt(var1, 60.0F, 60.0F);

               for (Player var4 : this.victims(this.getBoundingBox().inflate(24.0))) {
                  var4.displayClientMessage(Component.translatable("boss.jalandao.skill." + var2.name()).withStyle(ChatFormatting.RED), true);
               }
            }
         }
      }
   }

   private void stopCast() {
      this.cast = null;
      this.entityData.set(CASTING, false);
   }

   @Nullable
   protected abstract BossEntity.Cast chooseCast(LivingEntity var1);

   protected void onPhase(int var1) {
   }

   protected void speedUp() {
      this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, -1, 0));
   }

   protected float power() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   protected ServerLevel serverLevel() {
      return (ServerLevel)this.level();
   }

   protected List<Player> victims(AABB var1) {
      return this.level().getEntitiesOfClass(Player.class, var1, var0 -> var0.isAlive() && !var0.isSpectator() && !var0.isCreative());
   }

   protected void strikeCircle(Vec3 var1, double var2, float var4, Consumer<Player> var5) {
      for (Player var7 : this.victims(new AABB(var1, var1).inflate(var2 + 1.0, 3.0, var2 + 1.0))) {
         double var8 = var7.getX() - var1.x;
         double var10 = var7.getZ() - var1.z;
         if (!(Math.sqrt(var8 * var8 + var10 * var10) > var2 + 0.3) && var7.hurt(this.damageSources().mobAttack(this), var4)) {
            var5.accept(var7);
         }
      }
   }

   protected void strikeLine(Vec3 var1, Vec3 var2, double var3, float var5) {
      Vec3 var6 = var1.add(0.0, 1.0, 0.0);
      Vec3 var7 = this.level().clip(new ClipContext(var6, var2.add(0.0, 1.0, 0.0), Block.COLLIDER, Fluid.NONE, this)).getLocation();

      for (Player var9 : this.victims(new AABB(var6, var7).inflate(var3 + 1.0))) {
         if (var9.getBoundingBox().inflate(var3).clip(var6, var7).isPresent() || var9.getBoundingBox().inflate(var3).contains(var6)) {
            var9.hurt(this.damageSources().mobAttack(this), var5);
         }
      }
   }

   protected void warnCircle(Vec3 var1, double var2) {
      int var4 = (int)(var2 * 10.0) + 8;

      for (int var5 = 0; var5 < var4; var5++) {
         double var6 = (double)var5 * Math.PI * 2.0 / (double)var4;
         this.serverLevel()
            .sendParticles(DANGER, var1.x + Math.cos(var6) * var2, var1.y + 0.2, var1.z + Math.sin(var6) * var2, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   protected void warnLine(Vec3 var1, Vec3 var2) {
      Vec3 var3 = var2.subtract(var1);
      int var4 = (int)(var3.length() * 2.0) + 1;

      for (int var5 = 0; var5 <= var4; var5++) {
         Vec3 var6 = var1.add(var3.scale((double)var5 / (double)var4));
         this.serverLevel().sendParticles(DANGER, var6.x, var6.y + 0.2, var6.z, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   protected void burst(ParticleOptions var1, Vec3 var2, int var3, double var4) {
      this.serverLevel().sendParticles(var1, var2.x, var2.y, var2.z, var3, var4, var4 * 0.5, var4, 0.02);
   }

   protected boolean blinkTo(Vec3 var1) {
      if (!this.level().noCollision(this, this.getBoundingBox().move(var1.subtract(this.position())))) {
         return false;
      } else {
         this.burst(ParticleTypes.POOF, this.position().add(0.0, 1.0, 0.0), 15, 0.5);
         this.teleportTo(var1.x, var1.y, var1.z);
         this.burst(ParticleTypes.POOF, var1.add(0.0, 1.0, 0.0), 15, 0.5);
         return true;
      }
   }

   protected static void launch(Player var0, double var1, double var3, double var5) {
      var0.setDeltaMovement(var1, var3, var5);
      var0.hurtMarked = true;
   }

   protected void announce(Component var1) {
      for (Player var3 : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0))) {
         var3.displayClientMessage(var1, false);
      }
   }

   public float suppression(CultivationData var1) {
      int var2 = this.kind.realm.ordinal() - var1.realm.ordinal();
      return var2 <= 0 ? 1.0F : Math.max(0.25F, 1.0F - 0.3F * (float)var2);
   }

   public boolean hurt(DamageSource var1, float var2) {
      if (this.level().isClientSide) {
         return false;
      } else {
         if (!var1.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (this.shield > 0
               || var1.is(DamageTypeTags.IS_FALL)
               || var1.is(DamageTypeTags.IS_DROWNING)
               || var1.is(DamageTypes.IN_WALL)) {
               return false;
            }

            if (var1.getEntity() instanceof ServerPlayer var3) {
               float var6 = this.suppression(CultivationData.get(var3));
               var2 *= var6;
               if (var6 < 1.0F && this.suppressed.add(var3.getUUID())) {
                  var3.displayClientMessage(Component.translatable("message.jalandao.boss.suppressed", new Object[]{this.getDisplayName()}).withStyle(ChatFormatting.DARK_RED), false);
               }
            }

            var2 = Math.min(var2, this.getMaxHealth() * 0.15F);
         }

         if (var1.getEntity() instanceof ServerPlayer var5) {
            this.participants.add(var5.getUUID());
         }

         return super.hurt(var1, var2);
      }
   }

   public void die(DamageSource var1) {
      boolean var2 = !this.dead;
      super.die(var1);
      if (var2 && this.dead && !this.level().isClientSide) {
         this.bar.setProgress(0.0F);
         this.onDefeat();
         boolean var3 = false;

         for (UUID var5 : this.participants) {
            ServerPlayer var6 = this.serverLevel().getServer().getPlayerList().getPlayer(var5);
            if (var6 != null && var6.level() == this.level() && !(var6.distanceToSqr(this) > 4096.0)) {
               BossRewards.grant(var6, this.kind);
               var3 = true;
            }
         }

         if (var3) {
            this.serverLevel()
               .getServer()
               .getPlayerList()
               .broadcastSystemMessage(Component.translatable("message.jalandao.boss.slain", new Object[]{this.getDisplayName()}).withStyle(ChatFormatting.GOLD), false);
         }
      }
   }

   protected void onDefeat() {
   }

   private void releaseSeal() {
      if (this.seal != null && this.level().isLoaded(this.seal)) {
         BlockState var1 = this.level().getBlockState(this.seal);
         if (var1.getBlock() instanceof BossSealBlock && (Boolean)var1.getValue(BossSealBlock.DORMANT)) {
            this.level().setBlock(this.seal, (BlockState)var1.setValue(BossSealBlock.DORMANT, false), 3);
         }
      }
   }

   public boolean removeWhenFarAway(double var1) {
      return false;
   }

   public boolean canChangeDimensions() {
      return false;
   }

   protected boolean canRide(Entity var1) {
      return false;
   }

   public boolean canFreeze() {
      return false;
   }

   public boolean canBeAffected(MobEffectInstance var1) {
      return var1.getEffect() == MobEffects.MOVEMENT_SLOWDOWN && var1.getAmplifier() > 1 ? false : super.canBeAffected(var1);
   }

   public void startSeenByPlayer(ServerPlayer var1) {
      super.startSeenByPlayer(var1);
      this.bar.addPlayer(var1);
   }

   public void stopSeenByPlayer(ServerPlayer var1) {
      super.stopSeenByPlayer(var1);
      this.bar.removePlayer(var1);
   }

   public void addAdditionalSaveData(CompoundTag var1) {
      super.addAdditionalSaveData(var1);
      var1.putInt("Phase", this.getPhase());
      if (this.home != null) {
         var1.put("Home", NbtUtils.writeBlockPos(this.home));
      }

      if (this.seal != null) {
         var1.put("Seal", NbtUtils.writeBlockPos(this.seal));
      }

      ListTag var2 = new ListTag();

      for (UUID var4 : this.participants) {
         var2.add(NbtUtils.createUUID(var4));
      }

      var1.put("Participants", var2);
   }

   public void readAdditionalSaveData(CompoundTag var1) {
      super.readAdditionalSaveData(var1);
      this.entityData.set(PHASE, Math.max(1, var1.getInt("Phase")));
      if (var1.contains("Home")) {
         this.home = NbtUtils.readBlockPos(var1.getCompound("Home"));
      }

      if (var1.contains("Seal")) {
         this.seal = NbtUtils.readBlockPos(var1.getCompound("Seal"));
      }

      for (Tag var3 : var1.getList("Participants", 11)) {
         this.participants.add(NbtUtils.loadUUID(var3));
      }

      this.bar.setName(this.getDisplayName());
   }

   protected static record Cast(String name, int windup, Runnable warn, Runnable strike) {
   }
}

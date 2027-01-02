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

   protected BossEntity(EntityType<? extends Monster> type, Level level, BossKind kind) {
      super(type, level);
      this.kind = kind;
      this.bar = new ServerBossEvent(this.getDisplayName(), kind.barColor, BossBarOverlay.NOTCHED_10);
      this.xpReward = kind.xp;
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

   public void awaken(BlockPos home, @Nullable BlockPos seal, int players) {
      this.home = home.immutable();
      this.seal = seal == null ? null : seal.immutable();
      AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
      if (health != null && players > 1) {
         health.addPermanentModifier(new AttributeModifier(PLAYER_SCALING, "jalandao_players", 0.5 * (double)(players - 1), Operation.MULTIPLY_BASE));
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
      float left = this.getHealth() / this.getMaxHealth();
      int wanted = left <= 0.33333334F ? 3 : (left <= 0.6666667F ? 2 : 1);
      if (wanted > this.getPhase()) {
         this.entityData.set(PHASE, wanted);
         this.shield = 40;
         this.stopCast();
         this.castCooldown = 40;
         this.burst(ParticleTypes.EXPLOSION, this.position().add(0.0, 1.0, 0.0), 6, 1.2);
         this.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, wanted == 3 ? 0.7F : 1.0F);
         this.announce(
            Component.translatable(
                  "message.jalandao.boss.phase", new Object[]{this.getDisplayName(), Component.translatable("boss.jalandao." + this.kind.id + ".phase" + wanted)}
               )
               .withStyle(ChatFormatting.LIGHT_PURPLE)
         );
         this.onPhase(wanted);
      }
   }

   private void guardArena() {
      if (this.distanceToSqr(Vec3.atBottomCenterOf(this.home)) > 576.0) {
         this.teleportTo((double)this.home.getX() + 0.5, (double)this.home.getY(), (double)this.home.getZ() + 0.5);
         this.getNavigation().stop();
      }

      boolean someone = !this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0), p -> p.isAlive() && !p.isSpectator()).isEmpty();
      this.lonely = someone ? 0 : this.lonely + 1;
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
            BossEntity.Cast done = this.cast;
            this.stopCast();
            done.strike().run();
            this.castCooldown = 120 - this.getPhase() * 20;
         }
      } else {
         LivingEntity target = this.getTarget();
         if (target != null && target.isAlive() && --this.castCooldown <= 0) {
            BossEntity.Cast next = this.chooseCast(target);
            if (next == null) {
               this.castCooldown = 20;
            } else {
               this.cast = next;
               this.castTicks = next.windup();
               this.entityData.set(CASTING, true);
               this.getLookControl().setLookAt(target, 60.0F, 60.0F);

               for (Player p : this.victims(this.getBoundingBox().inflate(24.0))) {
                  p.displayClientMessage(Component.translatable("boss.jalandao.skill." + next.name()).withStyle(ChatFormatting.RED), true);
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

   protected void onPhase(int phase) {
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

   protected List<Player> victims(AABB box) {
      return this.level().getEntitiesOfClass(Player.class, box, p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
   }

   protected void strikeCircle(Vec3 center, double radius, float damage, Consumer<Player> after) {
      for (Player p : this.victims(new AABB(center, center).inflate(radius + 1.0, 3.0, radius + 1.0))) {
         double dx = p.getX() - center.x;
         double dz = p.getZ() - center.z;
         if (!(Math.sqrt(dx * dx + dz * dz) > radius + 0.3) && p.hurt(this.damageSources().mobAttack(this), damage)) {
            after.accept(p);
         }
      }
   }

   protected void strikeLine(Vec3 from, Vec3 to, double width, float damage) {
      Vec3 a = from.add(0.0, 1.0, 0.0);
      Vec3 b = this.level().clip(new ClipContext(a, to.add(0.0, 1.0, 0.0), Block.COLLIDER, Fluid.NONE, this)).getLocation();

      for (Player p : this.victims(new AABB(a, b).inflate(width + 1.0))) {
         if (p.getBoundingBox().inflate(width).clip(a, b).isPresent() || p.getBoundingBox().inflate(width).contains(a)) {
            p.hurt(this.damageSources().mobAttack(this), damage);
         }
      }
   }

   protected void warnCircle(Vec3 center, double radius) {
      int points = (int)(radius * 10.0) + 8;

      for (int i = 0; i < points; i++) {
         double a = (double)i * Math.PI * 2.0 / (double)points;
         this.serverLevel()
            .sendParticles(DANGER, center.x + Math.cos(a) * radius, center.y + 0.2, center.z + Math.sin(a) * radius, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   protected void warnLine(Vec3 from, Vec3 to) {
      Vec3 step = to.subtract(from);
      int points = (int)(step.length() * 2.0) + 1;

      for (int i = 0; i <= points; i++) {
         Vec3 p = from.add(step.scale((double)i / (double)points));
         this.serverLevel().sendParticles(DANGER, p.x, p.y + 0.2, p.z, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   protected void burst(ParticleOptions particle, Vec3 at, int count, double spread) {
      this.serverLevel().sendParticles(particle, at.x, at.y, at.z, count, spread, spread * 0.5, spread, 0.02);
   }

   protected boolean blinkTo(Vec3 spot) {
      if (!this.level().noCollision(this, this.getBoundingBox().move(spot.subtract(this.position())))) {
         return false;
      } else {
         this.burst(ParticleTypes.POOF, this.position().add(0.0, 1.0, 0.0), 15, 0.5);
         this.teleportTo(spot.x, spot.y, spot.z);
         this.burst(ParticleTypes.POOF, spot.add(0.0, 1.0, 0.0), 15, 0.5);
         return true;
      }
   }

   protected static void launch(Player player, double x, double y, double z) {
      player.setDeltaMovement(x, y, z);
      player.hurtMarked = true;
   }

   protected void announce(Component message) {
      for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0))) {
         p.displayClientMessage(message, false);
      }
   }

   public float suppression(CultivationData data) {
      int gap = this.kind.realm.ordinal() - data.realm.ordinal();
      return gap <= 0 ? 1.0F : Math.max(0.25F, 1.0F - 0.3F * (float)gap);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide) {
         return false;
      } else {
         if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (this.shield > 0
               || source.is(DamageTypeTags.IS_FALL)
               || source.is(DamageTypeTags.IS_DROWNING)
               || source.is(DamageTypes.IN_WALL)) {
               return false;
            }

            if (source.getEntity() instanceof ServerPlayer player) {
               float factor = this.suppression(CultivationData.get(player));
               amount *= factor;
               if (factor < 1.0F && this.suppressed.add(player.getUUID())) {
                  player.displayClientMessage(
                     Component.translatable("message.jalandao.boss.suppressed", new Object[]{this.getDisplayName()}).withStyle(ChatFormatting.DARK_RED), false
                  );
               }
            }

            amount = Math.min(amount, this.getMaxHealth() * 0.15F);
         }

         if (source.getEntity() instanceof ServerPlayer playerx) {
            this.participants.add(playerx.getUUID());
         }

         return super.hurt(source, amount);
      }
   }

   public void die(DamageSource source) {
      boolean first = !this.dead;
      super.die(source);
      if (first && this.dead && !this.level().isClientSide) {
         this.bar.setProgress(0.0F);
         this.onDefeat();
         boolean rewarded = false;

         for (UUID id : this.participants) {
            ServerPlayer player = this.serverLevel().getServer().getPlayerList().getPlayer(id);
            if (player != null && player.level() == this.level() && !(player.distanceToSqr(this) > 4096.0)) {
               BossRewards.grant(player, this.kind);
               rewarded = true;
            }
         }

         if (rewarded) {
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
         BlockState state = this.level().getBlockState(this.seal);
         if (state.getBlock() instanceof BossSealBlock && (Boolean)state.getValue(BossSealBlock.DORMANT)) {
            this.level().setBlock(this.seal, (BlockState)state.setValue(BossSealBlock.DORMANT, false), 3);
         }
      }
   }

   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   public boolean canChangeDimensions() {
      return false;
   }

   protected boolean canRide(Entity vehicle) {
      return false;
   }

   public boolean canFreeze() {
      return false;
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return effect.getEffect() == MobEffects.MOVEMENT_SLOWDOWN && effect.getAmplifier() > 1 ? false : super.canBeAffected(effect);
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bar.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bar.removePlayer(player);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Phase", this.getPhase());
      if (this.home != null) {
         tag.put("Home", NbtUtils.writeBlockPos(this.home));
      }

      if (this.seal != null) {
         tag.put("Seal", NbtUtils.writeBlockPos(this.seal));
      }

      ListTag list = new ListTag();

      for (UUID id : this.participants) {
         list.add(NbtUtils.createUUID(id));
      }

      tag.put("Participants", list);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.entityData.set(PHASE, Math.max(1, tag.getInt("Phase")));
      if (tag.contains("Home")) {
         this.home = NbtUtils.readBlockPos(tag.getCompound("Home"));
      }

      if (tag.contains("Seal")) {
         this.seal = NbtUtils.readBlockPos(tag.getCompound("Seal"));
      }

      for (Tag id : tag.getList("Participants", 11)) {
         this.participants.add(NbtUtils.loadUUID(id));
      }

      this.bar.setName(this.getDisplayName());
   }

   protected static record Cast(String name, int windup, Runnable warn, Runnable strike) {
   }
}

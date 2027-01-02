package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.persistence.RespawnData;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.ModSounds;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class CultivatorEntity extends PathfinderMob implements Merchant {
   private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(CultivatorEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(CultivatorEntity.class, EntityDataSerializers.BOOLEAN);
   private static final DustParticleOptions DANGER = new DustParticleOptions(new Vector3f(1.0F, 0.15F, 0.1F), 1.2F);
   private static final int DUEL_TICKS = 1800;
   public static final float DUEL_YIELD = 0.3F;
   private boolean wanderer;
   private BlockPos home;
   private UUID duelist;
   private int duelTicks;
   private Player customer;
   private MerchantOffers offers;
   private long restockDay;
   private int castCooldown = 60;
   private int castTicks;
   private int castType;
   private Vec3 castSpot;
   private static final EntityDataAccessor<Boolean> AIRBORNE = SynchedEntityData.defineId(CultivatorEntity.class, EntityDataSerializers.BOOLEAN);
   public static final String TAG_FLY = "jalandao_terbang";
   private Vec3 takeoff;
   private boolean landing;
   private int airTicks;
   private int airCooldown = 300;
   private int airStrike;
   private static final EntityDataAccessor<Boolean> MEDITATING = SynchedEntityData.defineId(CultivatorEntity.class, EntityDataSerializers.BOOLEAN);
   private boolean resident;
   private NpcBrain.Activity activity = NpcBrain.Activity.WALK;
   private int activityTicks = 40;
   private boolean urgent;
   private BlockPos errand;
   private CultivatorEntity companion;
   private BlockPos destination;
   private int stolen;

   public CultivatorEntity(EntityType<? extends PathfinderMob> type, Level level) {
      super(type, level);
   }

   public static Builder attributes() {
      return PathfinderMob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.ARMOR, 0.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.FOLLOW_RANGE, 24.0);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(KIND, 0);
      this.entityData.define(CASTING, false);
      this.entityData.define(AIRBORNE, false);
      this.entityData.define(MEDITATING, false);
   }

   public NpcKind kind() {
      return NpcKind.byOrdinal((Integer)this.entityData.get(KIND));
   }

   public boolean isCasting() {
      return (Boolean)this.entityData.get(CASTING);
   }

   public void setKind(NpcKind kind) {
      this.entityData.set(KIND, kind.ordinal());
      this.base(Attributes.MAX_HEALTH, kind.maxHealth());
      this.base(Attributes.ATTACK_DAMAGE, kind.damage());
      this.base(Attributes.ARMOR, kind.armor());
      this.base(Attributes.KNOCKBACK_RESISTANCE, (double)kind.realm.ordinal() * 0.15);
      Item weapon = kind.weapon();
      this.setItemSlot(EquipmentSlot.MAINHAND, weapon == null ? ItemStack.EMPTY : new ItemStack(weapon));
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
      this.setHealth(this.getMaxHealth());
      this.offers = null;
   }

   private void base(Attribute attribute, double value) {
      AttributeInstance instance = this.getAttribute(attribute);
      if (instance != null) {
         instance.setBaseValue(value);
      }
   }

   public void setWanderer(boolean wanderer) {
      this.wanderer = wanderer;
   }

   public boolean isWanderer() {
      return this.wanderer;
   }

   public void settle(BlockPos at) {
      this.resident = true;
      this.home = at;
      this.setPersistenceRequired();
   }

   public void travel(@Nullable BlockPos to) {
      this.destination = to;
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && this.stolen == 0 && this.kind() == NpcKind.BANDIT && target instanceof ServerPlayer player && Bandits.preys(CultivationData.get(player).realm)
         )
       {
         this.stolen = player.getInventory().clearOrCountMatchingItems(stack -> stack.is(NpcKind.coin()), 5, player.inventoryMenu.getCraftSlots());
         if (this.stolen > 0) {
            player.sendSystemMessage(Component.translatable("message.jalandao.robbed", new Object[]{this.stolen}).withStyle(ChatFormatting.RED));
         }
      }

      return hit;
   }

   public boolean isResident() {
      return this.resident;
   }

   public boolean isMeditating() {
      return (Boolean)this.entityData.get(MEDITATING);
   }

   public NpcBrain.Activity activity() {
      return this.activity;
   }

   protected Component getTypeName() {
      return Component.translatable(this.kind().nameKey());
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.4) {
         public boolean canUse() {
            return CultivatorEntity.this.kind().realm == Realm.MORTAL && super.canUse();
         }
      });
      this.goalSelector
         .addGoal(
            2,
            new MeleeAttackGoal(this, 1.1, true) {
               public boolean canUse() {
                  return CultivatorEntity.this.fights()
                     && CultivatorEntity.this.activity != NpcBrain.Activity.FLEE
                     && CultivatorEntity.this.castTicks == 0
                     && !CultivatorEntity.this.isAirborne()
                     && super.canUse();
               }

               public boolean canContinueToUse() {
                  return CultivatorEntity.this.fights()
                     && CultivatorEntity.this.activity != NpcBrain.Activity.FLEE
                     && CultivatorEntity.this.castTicks == 0
                     && !CultivatorEntity.this.isAirborne()
                     && super.canContinueToUse();
               }
            }
         );
      this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8));
      this.goalSelector
         .addGoal(
            6,
            new WaterAvoidingRandomStrollGoal(this, 0.7) {
               public boolean canUse() {
                  return CultivatorEntity.this.activity == NpcBrain.Activity.WALK
                     && !CultivatorEntity.this.isAirborne()
                     && CultivatorEntity.this.level().getNearestPlayer(CultivatorEntity.this, 4.0) == null
                     && super.canUse();
               }
            }
         );
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
         public boolean canUse() {
            return CultivatorEntity.this.fights() && CultivatorEntity.this.duelist == null && super.canUse();
         }
      });
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Player>(this, Player.class, 10, true, false, other -> {
         if (this.kind() == NpcKind.BANDIT && other instanceof Player player && !Bandits.preys(CultivationData.get(player).realm)) {
            return false;
         }

         return true;
      }) {
         public boolean canUse() {
            return CultivatorEntity.this.kind().hostile() && super.canUse();
         }
      });
      this.targetSelector
         .addGoal(
            3,
            new NearestAttackableTargetGoal<Monster>(
               this,
               Monster.class,
               10,
               true,
               false,
               target -> !(target instanceof Creeper)
                     && !(target instanceof BossEntity)
                     && (!(target instanceof BeastEntity beast) || beast.kind() != BeastKind.QILIN)
            ) {
               public boolean canUse() {
                  return CultivatorEntity.this.fights() && !CultivatorEntity.this.kind().hostile() && CultivatorEntity.this.duelist == null && super.canUse();
               }
            }
         );
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<CultivatorEntity>(this, CultivatorEntity.class, 40, true, false, this::rivals) {
         public boolean canUse() {
            return CultivatorEntity.this.fights() && CultivatorEntity.this.duelist == null && CultivatorEntity.this.customer == null && super.canUse();
         }
      });
   }

   private boolean rivals(LivingEntity other) {
      if (other instanceof CultivatorEntity npc
         && npc.kind().hostile() != this.kind().hostile()
         && !npc.isDueling()
         && !npc.isNoAi()
         && !npc.isInvulnerable()
         && npc.kind().realm.ordinal() <= this.kind().realm.ordinal() + 1) {
         return true;
      }

      return false;
   }

   private boolean fights() {
      return this.kind().realm != Realm.MORTAL;
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      if (!this.wanderer) {
         if (this.home == null) {
            this.home = this.blockPosition();
         }

         this.restrictTo(this.home, this.getTarget() == null && this.activity != NpcBrain.Activity.FLEE ? 16 : -1);
      }

      if (this.duelist != null) {
         this.tickDuel();
      }

      if (this.tickCount % 100 == 0 && this.getTarget() == null && this.getHealth() < this.getMaxHealth()) {
         this.heal(this.getMaxHealth() * 0.1F);
      }

      this.updateActivity();
      this.updateCast();
      this.updateFlight();
   }

   @Nullable
   private LivingEntity threat() {
      if (this.getTarget() != null && this.getTarget().isAlive()) {
         return this.getTarget();
      } else if (this.getLastHurtByMob() != null && this.getLastHurtByMob().isAlive()) {
         return this.getLastHurtByMob();
      } else {
         return this.kind().realm != Realm.MORTAL
            ? null
            : (LivingEntity)this.level()
               .getEntitiesOfClass(CultivatorEntity.class, this.getBoundingBox().inflate(8.0), other -> other != this && other.kind().hostile() && !this.kind().hostile())
               .stream()
               .findFirst()
               .orElse(null);
      }
   }

   private NpcBrain.Context context(@Nullable LivingEntity threat) {
      NpcBrain.Context context = new NpcBrain.Context();
      context.health = this.getHealth() / this.getMaxHealth();
      context.mortal = this.kind().realm == Realm.MORTAL;
      context.hostile = this.kind().hostile();
      context.trader = this.kind().can(NpcKind.Cap.TRADE);
      context.questGiver = this.kind().can(NpcKind.Cap.QUEST);
      context.dueling = this.duelist != null;
      context.customer = this.customer != null;
      context.threatened = threat != null;
      context.threatIsPlayer = threat instanceof Player;
      context.playerNear = this.level().getNearestPlayer(this, 3.0) != null;
      long time = this.level().getDayTime() % 24000L;
      context.night = time > 13000L && time < 23000L;
      context.roll = this.random.nextDouble();
      return context;
   }

   private void updateActivity() {
      if (this.kind() == NpcKind.GEROBAK && this.destination != null && this.customer == null && this.threat() == null) {
         this.activity = NpcBrain.Activity.REST;
         this.activityTicks = 0;
         if (this.getNavigation().isDone() || this.tickCount % 100 == 0) {
            this.advanceCart();
         }
      } else {
         this.activityTicks--;
         if (this.tickCount % 10 == 0 || this.activityTicks <= 0) {
            LivingEntity threat = this.threat();
            boolean now = threat != null || this.customer != null || !this.kind().hostile() && this.level().getNearestPlayer(this, 3.0) != null;
            if (this.activityTicks <= 0 || now || this.urgent) {
               NpcBrain.Context context = this.context(threat);
               if (!now) {
                  this.lookAround(context);
               }

               this.begin(NpcBrain.decide(context), now);
            }

            this.urgent = now;
         }

         this.perform();
      }
   }

   private void advanceCart() {
      Vec3 way = new Vec3((double)this.destination.getX() - this.getX(), 0.0, (double)this.destination.getZ() - this.getZ());
      if (way.lengthSqr() < 36.0) {
         this.destination = null;
      } else {
         Vec3 next = this.position().add(way.normalize().scale(14.0));
         int x = Mth.floor(next.x);
         int z = Mth.floor(next.z);
         if (this.level().hasChunk(x >> 4, z >> 4)) {
            int y = this.level().getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            this.getNavigation().moveTo((double)x + 0.5, (double)y, (double)z + 0.5, 0.6);
         }
      }
   }

   private void lookAround(NpcBrain.Context context) {
      this.errand = null;
      this.companion = null;
      context.marketNear = this.peer(16, npc -> npc.kind().can(NpcKind.Cap.TRADE)) != null;
      context.companionNear = this.peer(10, npc -> npc.getTarget() == null && !npc.isAirborne()) != null;
      context.boardNear = context.questGiver
         && BlockPos.findClosestMatch(this.blockPosition(), 12, 3, pos -> this.level().getBlockState(pos).is((Block)StructureBlocks.QUEST_BOARD.get())).isPresent();
      context.flightReady = this.canFly()
         && this.airCooldown == 0
         && this.level().getNearestPlayer(this, 8.0) == null
         && this.level().canSeeSky(this.blockPosition().above(2));
   }

   @Nullable
   private CultivatorEntity peer(int range, Predicate<CultivatorEntity> filter) {
      CultivatorEntity best = null;

      for (CultivatorEntity other : this.level()
         .getEntitiesOfClass(
            CultivatorEntity.class,
            this.getBoundingBox().inflate((double)range, 4.0, (double)range),
            npc -> npc != this && npc.isAlive() && !npc.isNoAi() && npc.kind().hostile() == this.kind().hostile()
         )) {
         if (filter.test(other) && (best == null || this.distanceToSqr(other) < this.distanceToSqr(best))) {
            best = other;
         }
      }

      return best;
   }

   private void begin(NpcBrain.Activity next, boolean pressing) {
      boolean changed = next != this.activity;
      this.activity = next;
      this.activityTicks = pressing ? 20 : 200 + this.random.nextInt(400);
      this.entityData.set(MEDITATING, next == NpcBrain.Activity.MEDITATE && !this.isAirborne());
      if (changed) {
         this.getNavigation().stop();
      }

      switch (next) {
         case MARKET:
            this.companion = this.peer(16, npc -> npc.kind().can(NpcKind.Cap.TRADE));
            break;
         case CHAT:
            this.companion = this.peer(10, npc -> npc.getTarget() == null && !npc.isAirborne());
            if (this.companion != null) {
               this.companion.invite(this);
            }
            break;
         case BOARD:
            this.errand = (BlockPos)BlockPos.findClosestMatch(
                  this.blockPosition(), 12, 3, pos -> this.level().getBlockState(pos).is((Block)StructureBlocks.QUEST_BOARD.get())
               )
               .orElse(null);
            break;
         case FLY:
            if (!this.isAirborne() && this.duelist == null) {
               this.takeOff(200);
            }
      }
   }

   private void invite(CultivatorEntity other) {
      if (!this.urgent && (this.activity == NpcBrain.Activity.WALK || this.activity == NpcBrain.Activity.REST)) {
         this.activity = NpcBrain.Activity.CHAT;
         this.activityTicks = 160;
         this.companion = other;
         this.getNavigation().stop();
      }
   }

   private void perform() {
      switch (this.activity) {
         case MARKET:
            this.visit(this.companion != null && this.companion.isAlive() ? this.companion.position() : null, ParticleTypes.HAPPY_VILLAGER);
            break;
         case CHAT:
            this.visit(this.companion != null && this.companion.isAlive() ? this.companion.position() : null, ParticleTypes.NOTE);
            break;
         case BOARD:
            this.visit(this.errand == null ? null : Vec3.atCenterOf(this.errand), ParticleTypes.ENCHANT);
         case FLY:
         default:
            break;
         case SERVE:
            this.getNavigation().stop();
            Player player = this.customer != null ? this.customer : this.level().getNearestPlayer(this, 4.0);
            if (player != null) {
               this.getLookControl().setLookAt(player, 30.0F, 30.0F);
            }
            break;
         case REST:
            this.getNavigation().stop();
            break;
         case MEDITATE:
            this.meditate();
            break;
         case FLEE:
            this.flee();
      }
   }

   private void visit(@Nullable Vec3 place, SimpleParticleType sign) {
      if (place == null) {
         this.activity = NpcBrain.Activity.WALK;
      } else if (!(this.position().distanceToSqr(place) > 6.5)) {
         this.getNavigation().stop();
         this.getLookControl().setLookAt(place.x, place.y + 1.0, place.z);
         if (this.tickCount % 40 == 0) {
            this.swing(InteractionHand.MAIN_HAND);
            ((ServerLevel)this.level()).sendParticles(sign, this.getX(), this.getY() + 2.1, this.getZ(), 3, 0.25, 0.2, 0.25, 0.0);
         }
      } else {
         if (this.tickCount % 20 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(place.x, place.y, place.z, 0.7);
         }
      }
   }

   private void meditate() {
      this.getNavigation().stop();
      if (this.tickCount % 10 == 0) {
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.4, this.getZ(), 2, 0.5, 0.2, 0.5, 0.01);
      }

      if (this.tickCount % 40 == 0 && this.getHealth() < this.getMaxHealth()) {
         this.heal(this.getMaxHealth() * 0.05F);
      }
   }

   private void flee() {
      LivingEntity threat = this.threat();
      if (threat != null && this.getNavigation().isDone()) {
         Vec3 away = DefaultRandomPos.getPosAway(this, 16, 7, threat.position());
         if (away != null) {
            this.getNavigation().moveTo(away.x, away.y, away.z, 1.3);
         }
      }
   }

   public boolean isAirborne() {
      return (Boolean)this.entityData.get(AIRBORNE);
   }

   public boolean canFly() {
      return this.kind().realm.ordinal() >= Realm.FOUNDATION.ordinal();
   }

   private boolean wantsToFight(LivingEntity target) {
      return target != null
         && target.isAlive()
         && (target.getY() - this.getY() > 3.0 || this.distanceToSqr(target) > 100.0 || this.isAirborne() && this.distanceToSqr(target) < 1600.0);
   }

   private void updateFlight() {
      boolean grounded = !this.canFly() || this.duelist != null || this.customer != null;
      LivingEntity target = this.getTarget();
      boolean forced = this.getTags().contains("jalandao_terbang");
      if (this.airCooldown > 0) {
         this.airCooldown--;
      }

      if (!this.isAirborne()) {
         if (!grounded) {
            if (forced || this.activity != NpcBrain.Activity.FLEE && this.wantsToFight(target)) {
               this.takeOff(100);
            }
         }
      } else {
         this.getNavigation().stop();
         this.fallDistance = 0.0F;
         if (this.airTicks > 0) {
            this.airTicks--;
         }

         boolean visitor = target == null && !forced && this.level().getNearestPlayer(this, 6.0) != null;
         this.landing = grounded || visitor || !forced && this.airTicks == 0 && !this.wantsToFight(target);
         Vec3 goal;
         if (this.landing) {
            Vec3 flat = new Vec3(this.takeoff.x - this.getX(), 0.0, this.takeoff.z - this.getZ());
            if (flat.lengthSqr() > 1.0) {
               goal = new Vec3(this.takeoff.x, this.takeoff.y + 4.0, this.takeoff.z);
            } else {
               goal = new Vec3(this.takeoff.x, this.takeoff.y - 1.0, this.takeoff.z);
               if (this.onGround() || this.getY() <= this.takeoff.y + 0.3) {
                  this.land();
                  return;
               }
            }
         } else if (target != null && target.isAlive()) {
            goal = target.position();
            this.airTicks = Math.max(this.airTicks, 60);
            if (this.airStrike > 0) {
               this.airStrike--;
            }

            if (this.castTicks == 0 && this.airStrike == 0 && this.distanceToSqr(target) < 7.0) {
               this.swing(InteractionHand.MAIN_HAND);
               this.doHurtTarget(target);
               this.airStrike = 20;
            }
         } else {
            double angle = (double)this.tickCount * 0.04 + (double)this.getId();
            goal = this.takeoff.add(Math.cos(angle) * 7.0, 7.0, Math.sin(angle) * 7.0);
         }

         Vec3 way = goal.subtract(this.position());
         double speed = Math.min(0.4, way.length() * 0.2);
         Vec3 wanted = this.castTicks <= 0 && !(way.lengthSqr() < 0.01) ? way.normalize().scale(speed) : Vec3.ZERO;
         this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(wanted.scale(0.4)));
         if (wanted.horizontalDistanceSqr() > 0.001) {
            float yaw = (float)(Math.atan2(wanted.z, wanted.x) * 180.0 / Math.PI) - 90.0F;
            this.setYRot(yaw);
            this.setYBodyRot(yaw);
         }
      }
   }

   private void takeOff(int ticks) {
      this.entityData.set(MEDITATING, false);
      this.takeoff = this.position();
      this.airTicks = ticks;
      this.landing = false;
      this.entityData.set(AIRBORNE, true);
      this.setNoGravity(true);
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.5, 0.0));
      this.playSound((SoundEvent)ModSounds.FLIGHT.get(), 0.7F, 1.0F);
   }

   private void land() {
      this.takeoff = null;
      this.airCooldown = 400;
      this.entityData.set(AIRBORNE, false);
      this.setNoGravity(false);
      this.fallDistance = 0.0F;
      this.setDeltaMovement(Vec3.ZERO);
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return !this.canFly() && super.causeFallDamage(distance, multiplier, source);
   }

   public void aiStep() {
      this.updateSwingTime();
      super.aiStep();
   }

   public void checkDespawn() {
      if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.kind().hostile()) {
         this.discard();
      } else {
         super.checkDespawn();
      }
   }

   public boolean removeWhenFarAway(double distanceSqr) {
      return this.wanderer && this.customer == null && this.duelist == null && distanceSqr > 9216.0;
   }

   private void updateCast() {
      LivingEntity target = this.getTarget();
      if (this.castTicks > 0) {
         this.getNavigation().stop();
         if (target != null && target.isAlive()) {
            if (this.castTicks % 4 == 0) {
               this.warn();
            }

            if (--this.castTicks == 0) {
               this.strike(target);
               this.endCast();
            }
         } else {
            this.endCast();
         }
      } else if (target != null && target.isAlive() && this.fights() && --this.castCooldown <= 0) {
         double distance = (double)this.distanceTo(target);
         int rank = this.kind().realm.ordinal();
         this.castType = 0;
         if (rank >= Realm.NASCENT.ordinal() && this.random.nextInt(3) == 0) {
            this.castType = 4;
         } else if (rank >= Realm.CORE.ordinal() && distance < 4.0) {
            this.castType = 3;
         } else if (rank >= Realm.FOUNDATION.ordinal() && distance > 3.0 && distance < 14.0) {
            this.castType = 2;
         } else if (distance > 4.0 && distance < 9.0) {
            this.castType = 1;
         }

         if (this.castType == 0) {
            this.castCooldown = 20;
         } else {
            this.castSpot = target.position();
            this.castTicks = this.castType == 4 ? 30 : 16;
            this.entityData.set(CASTING, true);
            this.getLookControl().setLookAt(target, 60.0F, 60.0F);
         }
      }
   }

   private void endCast() {
      this.castTicks = 0;
      this.castCooldown = 90;
      this.entityData.set(CASTING, false);
   }

   private void warn() {
      ServerLevel level = (ServerLevel)this.level();
      Vec3 center = this.castType == 3 ? this.position() : this.castSpot;
      double radius = this.castType == 3 ? 4.0 : (this.castType == 4 ? 2.0 : 1.2);

      for (int i = 0; i < 24; i++) {
         double a = (double)i * Math.PI / 12.0;
         level.sendParticles(DANGER, center.x + Math.cos(a) * radius, center.y + 0.2, center.z + Math.sin(a) * radius, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   private void strike(LivingEntity target) {
      ServerLevel level = (ServerLevel)this.level();
      float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F;
      switch (this.castType) {
         case 1:
            Vec3 to = this.castSpot.subtract(this.position()).normalize();
            this.setDeltaMovement(to.x * 1.1, 0.3, to.z * 1.1);
            this.playSound(SoundEvents.PHANTOM_FLAP, 1.0F, 1.4F);
            break;
         case 2:
            Vec3 from = this.getEyePosition();
            Vec3 step = this.castSpot.add(0.0, 1.0, 0.0).subtract(from);

            for (int i = 1; i <= 8; i++) {
               Vec3 p = from.add(step.scale((double)i / 8.0));
               level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }

            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.0F);
            if (this.hasLineOfSight(target) && target.position().distanceTo(this.castSpot) < 1.8) {
               this.hurtTarget(target, damage);
            }
            break;
         case 3:
            level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 8, 1.8, 0.3, 1.8, 0.0);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 0.8F, 1.3F);
            if ((double)this.distanceTo(target) < 4.3) {
               this.hurtTarget(target, damage);
               target.knockback(1.2, this.getX() - target.getX(), this.getZ() - target.getZ());
               target.hurtMarked = true;
            }
            break;
         case 4:
            LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
               bolt.moveTo(this.castSpot);
               bolt.setVisualOnly(true);
               level.addFreshEntity(bolt);
            }

            if (target.position().distanceTo(this.castSpot) < 2.3) {
               this.hurtTarget(target, damage * 1.4F);
            }
      }
   }

   private void hurtTarget(LivingEntity target, float amount) {
      target.hurt(this.damageSources().mobAttack(this), amount);
   }

   public boolean isDueling() {
      return this.duelist != null;
   }

   public boolean isDueling(Player player) {
      return this.duelist != null && this.duelist.equals(player.getUUID());
   }

   public void startDuel(ServerPlayer player) {
      this.startDuel(player, 1800);
   }

   public void startDuel(ServerPlayer player, int ticks) {
      this.duelist = player.getUUID();
      this.duelTicks = ticks;
      this.castCooldown = 40;
      this.setHealth(this.getMaxHealth());
      this.setTarget(player);
   }

   private void tickDuel() {
      Player player = this.level().getPlayerByUUID(this.duelist);
      if (player != null && player.isAlive() && !(player.distanceToSqr(this) > 1024.0) && --this.duelTicks > 0) {
         this.setTarget(player);
      } else {
         if (player instanceof ServerPlayer server) {
            Cultivation.say(server, ChatFormatting.GRAY, "message.jalandao.duel.cancel");
         }

         this.endDuel();
      }
   }

   public void endDuel() {
      this.duelist = null;
      this.setTarget(null);
      this.setLastHurtByMob(null);
      this.getNavigation().stop();
      this.setHealth(this.getMaxHealth());
   }

   public float suppression(CultivationData data) {
      int gap = this.kind().realm.ordinal() - data.realm.ordinal();
      return gap <= 0 ? 1.0F : Math.max(0.25F, 1.0F - 0.3F * (float)gap);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide) {
         return false;
      } else {
         boolean forced = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
         if (!forced && source.getEntity() instanceof ServerPlayer player) {
            amount *= this.suppression(CultivationData.get(player));
         }

         if (!forced && this.duelist != null) {
            if (source.getEntity() instanceof ServerPlayer player && player.getUUID().equals(this.duelist)) {
               amount = Math.min(amount, this.getHealth() - this.getMaxHealth() * 0.2F);
               boolean hit = super.hurt(source, amount);
               if (this.getHealth() <= this.getMaxHealth() * 0.3F) {
                  this.endDuel();
                  if (!DuelManager.npcYielded(player, this)) {
                     NpcInteraction.duelWon(player, this.kind());
                  }
               }

               return hit;
            }

            return false;
         } else {
            return super.hurt(source, amount);
         }
      }
   }

   public void die(DamageSource source) {
      boolean first = !this.dead;
      super.die(source);
      if (first && this.dead && !this.level().isClientSide) {
         if (this.resident && this.level() instanceof ServerLevel server) {
            RespawnData.get(server).add(this.kind().id, this.home != null ? this.home : this.blockPosition(), NpcRespawn.due(server.getGameTime(), this.random));
         }

         if (this.kind().hostile() && source.getEntity() instanceof ServerPlayer player) {
            NpcInteraction.slainHostile(player, this);
         }
      }
   }

   protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
      super.dropCustomDeathLoot(source, looting, recentlyHit);
      if (this.kind() == NpcKind.GEROBAK) {
         this.spawnAtLocation(Cargo.goods(Cargo.of(this.getUUID())));
      }

      if (this.stolen > 0) {
         this.spawnAtLocation(new ItemStack(NpcKind.coin(), this.stolen));
      }

      if (this.kind().hostile()) {
         int rank = this.kind().realm.ordinal();
         this.spawnAtLocation(new ItemStack((ItemLike)ModContent.SPIRIT_STONE.get(), rank * 2 + this.random.nextInt(rank * 2 + 1)));
         this.spawnAtLocation(new ItemStack((ItemLike)ModContent.BEAST_CORE.get(), Math.max(1, rank - 1)));
         this.spawnAtLocation(new ItemStack((ItemLike)ModContent.GOLD_COIN.get(), rank * 4 + this.random.nextInt(5)));
         if (rank >= Realm.CORE.ordinal()) {
            this.spawnAtLocation(new ItemStack((ItemLike)ModContent.GOLDEN_CORE_PILL.get()));
         } else if (this.random.nextInt(3) == 0) {
            this.spawnAtLocation(new ItemStack((ItemLike)ModContent.QI_PILL.get()));
         }
      }
   }

   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND && this.isAlive() && !this.kind().hostile()) {
         if (player instanceof ServerPlayer server) {
            if (this.getTags().contains("jalandao_arena")) {
               if (this.getTags().contains("jalandao_wasit")) {
                  Cultivation.say(server, ChatFormatting.GOLD, "message.jalandao.duel.referee_hint");
               }

               return InteractionResult.CONSUME;
            }

            if (this.isDueling()) {
               return InteractionResult.CONSUME;
            }

            if (this.getTarget() == player) {
               Cultivation.say(server, ChatFormatting.RED, "message.jalandao.npc.angry");
            } else {
               NpcInteraction.open(server, this);
            }
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide);
      } else {
         return super.mobInteract(player, hand);
      }
   }

   public void setTradingPlayer(@Nullable Player player) {
      this.customer = player;
   }

   @Nullable
   public Player getTradingPlayer() {
      return this.customer;
   }

   public MerchantOffers getOffers() {
      long day = this.level().getGameTime() / 24000L;
      if (this.offers == null) {
         this.offers = NpcTrades.create(this.kind());
         this.restockDay = day;
      } else if (day != this.restockDay) {
         this.offers.forEach(MerchantOffer::resetUses);
         this.restockDay = day;
      }

      return this.offers;
   }

   public void overrideOffers(MerchantOffers offers) {
      this.offers = offers;
   }

   public void notifyTrade(MerchantOffer offer) {
      offer.increaseUses();
      this.playSound((SoundEvent)ModSounds.CHIME.get(), 1.0F, 1.0F);
   }

   public void notifyTradeUpdated(ItemStack stack) {
   }

   public int getVillagerXp() {
      return 0;
   }

   public void overrideXp(int xp) {
   }

   public boolean showProgressBar() {
      return false;
   }

   public SoundEvent getNotifyTradeSound() {
      return (SoundEvent)ModSounds.CHIME.get();
   }

   public boolean isClientSide() {
      return this.level().isClientSide;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putString("Kind", this.kind().id);
      tag.putBoolean("Wanderer", this.wanderer);
      tag.putBoolean("Resident", this.resident);
      tag.putInt("Stolen", this.stolen);
      if (this.destination != null) {
         tag.putLong("Destination", this.destination.asLong());
      }

      if (this.home != null) {
         tag.put("Home", NbtUtils.writeBlockPos(this.home));
      }

      if (this.takeoff != null) {
         tag.put("Takeoff", NbtUtils.writeBlockPos(BlockPos.containing(this.takeoff)));
      }

      if (this.offers != null) {
         tag.put("Offers", this.offers.createTag());
         tag.putLong("RestockDay", this.restockDay);
      }
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      NpcKind kind = NpcKind.byId(tag.getString("Kind"));
      this.stolen = tag.getInt("Stolen");
      this.destination = tag.contains("Destination") ? BlockPos.of(tag.getLong("Destination")) : null;
      if (!tag.contains("Health")) {
         this.setKind(kind);
         this.resident = true;
      } else {
         this.entityData.set(KIND, kind.ordinal());
         this.resident = tag.getBoolean("Resident");
      }

      this.wanderer = tag.getBoolean("Wanderer");
      if (tag.contains("Home")) {
         this.home = NbtUtils.readBlockPos(tag.getCompound("Home"));
      }

      if (tag.contains("Takeoff")) {
         this.takeoff = Vec3.atBottomCenterOf(NbtUtils.readBlockPos(tag.getCompound("Takeoff")));
         this.entityData.set(AIRBORNE, true);
         this.setNoGravity(true);
      }

      if (tag.contains("Offers")) {
         this.offers = new MerchantOffers(tag.getCompound("Offers"));
         this.restockDay = tag.getLong("RestockDay");
      }
   }
}

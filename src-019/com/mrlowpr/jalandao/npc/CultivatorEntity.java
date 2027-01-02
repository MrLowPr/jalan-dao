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

   public CultivatorEntity(EntityType<? extends PathfinderMob> var1, Level var2) {
      super(var1, var2);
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

   public void setKind(NpcKind var1) {
      this.entityData.set(KIND, var1.ordinal());
      this.base(Attributes.MAX_HEALTH, var1.maxHealth());
      this.base(Attributes.ATTACK_DAMAGE, var1.damage());
      this.base(Attributes.ARMOR, var1.armor());
      this.base(Attributes.KNOCKBACK_RESISTANCE, (double)var1.realm.ordinal() * 0.15);
      Item var2 = var1.weapon();
      this.setItemSlot(EquipmentSlot.MAINHAND, var2 == null ? ItemStack.EMPTY : new ItemStack(var2));
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
      this.setHealth(this.getMaxHealth());
      this.offers = null;
   }

   private void base(Attribute var1, double var2) {
      AttributeInstance var4 = this.getAttribute(var1);
      if (var4 != null) {
         var4.setBaseValue(var2);
      }
   }

   public void setWanderer(boolean var1) {
      this.wanderer = var1;
   }

   public boolean isWanderer() {
      return this.wanderer;
   }

   public void settle(BlockPos var1) {
      this.resident = true;
      this.home = var1;
      this.setPersistenceRequired();
   }

   public void travel(@Nullable BlockPos var1) {
      this.destination = var1;
   }

   public boolean doHurtTarget(Entity var1) {
      boolean var2 = super.doHurtTarget(var1);
      if (var2 && this.stolen == 0 && this.kind() == NpcKind.BANDIT && var1 instanceof ServerPlayer var3 && Bandits.preys(CultivationData.get(var3).realm)) {
         this.stolen = var3.getInventory().clearOrCountMatchingItems(var0 -> var0.is(NpcKind.coin()), 5, var3.inventoryMenu.getCraftSlots());
         if (this.stolen > 0) {
            var3.sendSystemMessage(Component.translatable("message.jalandao.robbed", new Object[]{this.stolen}).withStyle(ChatFormatting.RED));
         }
      }

      return var2;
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
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Player>(this, Player.class, 10, true, false, var1 -> {
         if (this.kind() == NpcKind.BANDIT && var1 instanceof Player var2 && !Bandits.preys(CultivationData.get(var2).realm)) {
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
               var0 -> !(var0 instanceof Creeper) && !(var0 instanceof BossEntity) && (!(var0 instanceof BeastEntity var1) || var1.kind() != BeastKind.QILIN)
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

   private boolean rivals(LivingEntity var1) {
      if (var1 instanceof CultivatorEntity var2
         && var2.kind().hostile() != this.kind().hostile()
         && !var2.isDueling()
         && !var2.isNoAi()
         && !var2.isInvulnerable()
         && var2.kind().realm.ordinal() <= this.kind().realm.ordinal() + 1) {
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
               .getEntitiesOfClass(CultivatorEntity.class, this.getBoundingBox().inflate(8.0), var1 -> var1 != this && var1.kind().hostile() && !this.kind().hostile())
               .stream()
               .findFirst()
               .orElse(null);
      }
   }

   private NpcBrain.Context context(@Nullable LivingEntity var1) {
      NpcBrain.Context var2 = new NpcBrain.Context();
      var2.health = this.getHealth() / this.getMaxHealth();
      var2.mortal = this.kind().realm == Realm.MORTAL;
      var2.hostile = this.kind().hostile();
      var2.trader = this.kind().can(NpcKind.Cap.TRADE);
      var2.questGiver = this.kind().can(NpcKind.Cap.QUEST);
      var2.dueling = this.duelist != null;
      var2.customer = this.customer != null;
      var2.threatened = var1 != null;
      var2.threatIsPlayer = var1 instanceof Player;
      var2.playerNear = this.level().getNearestPlayer(this, 3.0) != null;
      long var3 = this.level().getDayTime() % 24000L;
      var2.night = var3 > 13000L && var3 < 23000L;
      var2.roll = this.random.nextDouble();
      return var2;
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
            LivingEntity var1 = this.threat();
            boolean var2 = var1 != null || this.customer != null || !this.kind().hostile() && this.level().getNearestPlayer(this, 3.0) != null;
            if (this.activityTicks <= 0 || var2 || this.urgent) {
               NpcBrain.Context var3 = this.context(var1);
               if (!var2) {
                  this.lookAround(var3);
               }

               this.begin(NpcBrain.decide(var3), var2);
            }

            this.urgent = var2;
         }

         this.perform();
      }
   }

   private void advanceCart() {
      Vec3 var1 = new Vec3((double)this.destination.getX() - this.getX(), 0.0, (double)this.destination.getZ() - this.getZ());
      if (var1.lengthSqr() < 36.0) {
         this.destination = null;
      } else {
         Vec3 var2 = this.position().add(var1.normalize().scale(14.0));
         int var3 = Mth.floor(var2.x);
         int var4 = Mth.floor(var2.z);
         if (this.level().hasChunk(var3 >> 4, var4 >> 4)) {
            int var5 = this.level().getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var3, var4);
            this.getNavigation().moveTo((double)var3 + 0.5, (double)var5, (double)var4 + 0.5, 0.6);
         }
      }
   }

   private void lookAround(NpcBrain.Context var1) {
      this.errand = null;
      this.companion = null;
      var1.marketNear = this.peer(16, var0 -> var0.kind().can(NpcKind.Cap.TRADE)) != null;
      var1.companionNear = this.peer(10, var0 -> var0.getTarget() == null && !var0.isAirborne()) != null;
      var1.boardNear = var1.questGiver
         && BlockPos.findClosestMatch(this.blockPosition(), 12, 3, var1x -> this.level().getBlockState(var1x).is((Block)StructureBlocks.QUEST_BOARD.get())).isPresent();
      var1.flightReady = this.canFly()
         && this.airCooldown == 0
         && this.level().getNearestPlayer(this, 8.0) == null
         && this.level().canSeeSky(this.blockPosition().above(2));
   }

   @Nullable
   private CultivatorEntity peer(int var1, Predicate<CultivatorEntity> var2) {
      CultivatorEntity var3 = null;

      for (CultivatorEntity var5 : this.level()
         .getEntitiesOfClass(
            CultivatorEntity.class,
            this.getBoundingBox().inflate((double)var1, 4.0, (double)var1),
            var1x -> var1x != this && var1x.isAlive() && !var1x.isNoAi() && var1x.kind().hostile() == this.kind().hostile()
         )) {
         if (var2.test(var5) && (var3 == null || this.distanceToSqr(var5) < this.distanceToSqr(var3))) {
            var3 = var5;
         }
      }

      return var3;
   }

   private void begin(NpcBrain.Activity var1, boolean var2) {
      boolean var3 = var1 != this.activity;
      this.activity = var1;
      this.activityTicks = var2 ? 20 : 200 + this.random.nextInt(400);
      this.entityData.set(MEDITATING, var1 == NpcBrain.Activity.MEDITATE && !this.isAirborne());
      if (var3) {
         this.getNavigation().stop();
      }

      switch (var1) {
         case MARKET:
            this.companion = this.peer(16, var0 -> var0.kind().can(NpcKind.Cap.TRADE));
            break;
         case CHAT:
            this.companion = this.peer(10, var0 -> var0.getTarget() == null && !var0.isAirborne());
            if (this.companion != null) {
               this.companion.invite(this);
            }
            break;
         case BOARD:
            this.errand = (BlockPos)BlockPos.findClosestMatch(
                  this.blockPosition(), 12, 3, var1x -> this.level().getBlockState(var1x).is((Block)StructureBlocks.QUEST_BOARD.get())
               )
               .orElse(null);
            break;
         case FLY:
            if (!this.isAirborne() && this.duelist == null) {
               this.takeOff(200);
            }
      }
   }

   private void invite(CultivatorEntity var1) {
      if (!this.urgent && (this.activity == NpcBrain.Activity.WALK || this.activity == NpcBrain.Activity.REST)) {
         this.activity = NpcBrain.Activity.CHAT;
         this.activityTicks = 160;
         this.companion = var1;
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
            Player var1 = this.customer != null ? this.customer : this.level().getNearestPlayer(this, 4.0);
            if (var1 != null) {
               this.getLookControl().setLookAt(var1, 30.0F, 30.0F);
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

   private void visit(@Nullable Vec3 var1, SimpleParticleType var2) {
      if (var1 == null) {
         this.activity = NpcBrain.Activity.WALK;
      } else if (!(this.position().distanceToSqr(var1) > 6.5)) {
         this.getNavigation().stop();
         this.getLookControl().setLookAt(var1.x, var1.y + 1.0, var1.z);
         if (this.tickCount % 40 == 0) {
            this.swing(InteractionHand.MAIN_HAND);
            ((ServerLevel)this.level()).sendParticles(var2, this.getX(), this.getY() + 2.1, this.getZ(), 3, 0.25, 0.2, 0.25, 0.0);
         }
      } else {
         if (this.tickCount % 20 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(var1.x, var1.y, var1.z, 0.7);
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
      LivingEntity var1 = this.threat();
      if (var1 != null && this.getNavigation().isDone()) {
         Vec3 var2 = DefaultRandomPos.getPosAway(this, 16, 7, var1.position());
         if (var2 != null) {
            this.getNavigation().moveTo(var2.x, var2.y, var2.z, 1.3);
         }
      }
   }

   public boolean isAirborne() {
      return (Boolean)this.entityData.get(AIRBORNE);
   }

   public boolean canFly() {
      return this.kind().realm.ordinal() >= Realm.FOUNDATION.ordinal();
   }

   private boolean wantsToFight(LivingEntity var1) {
      return var1 != null
         && var1.isAlive()
         && (var1.getY() - this.getY() > 3.0 || this.distanceToSqr(var1) > 100.0 || this.isAirborne() && this.distanceToSqr(var1) < 1600.0);
   }

   private void updateFlight() {
      boolean var1 = !this.canFly() || this.duelist != null || this.customer != null;
      LivingEntity var2 = this.getTarget();
      boolean var3 = this.getTags().contains("jalandao_terbang");
      if (this.airCooldown > 0) {
         this.airCooldown--;
      }

      if (!this.isAirborne()) {
         if (!var1) {
            if (var3 || this.activity != NpcBrain.Activity.FLEE && this.wantsToFight(var2)) {
               this.takeOff(100);
            }
         }
      } else {
         this.getNavigation().stop();
         this.fallDistance = 0.0F;
         if (this.airTicks > 0) {
            this.airTicks--;
         }

         boolean var4 = var2 == null && !var3 && this.level().getNearestPlayer(this, 6.0) != null;
         this.landing = var1 || var4 || !var3 && this.airTicks == 0 && !this.wantsToFight(var2);
         Vec3 var5;
         if (this.landing) {
            Vec3 var6 = new Vec3(this.takeoff.x - this.getX(), 0.0, this.takeoff.z - this.getZ());
            if (var6.lengthSqr() > 1.0) {
               var5 = new Vec3(this.takeoff.x, this.takeoff.y + 4.0, this.takeoff.z);
            } else {
               var5 = new Vec3(this.takeoff.x, this.takeoff.y - 1.0, this.takeoff.z);
               if (this.onGround() || this.getY() <= this.takeoff.y + 0.3) {
                  this.land();
                  return;
               }
            }
         } else if (var2 != null && var2.isAlive()) {
            var5 = var2.position();
            this.airTicks = Math.max(this.airTicks, 60);
            if (this.airStrike > 0) {
               this.airStrike--;
            }

            if (this.castTicks == 0 && this.airStrike == 0 && this.distanceToSqr(var2) < 7.0) {
               this.swing(InteractionHand.MAIN_HAND);
               this.doHurtTarget(var2);
               this.airStrike = 20;
            }
         } else {
            double var11 = (double)this.tickCount * 0.04 + (double)this.getId();
            var5 = this.takeoff.add(Math.cos(var11) * 7.0, 7.0, Math.sin(var11) * 7.0);
         }

         Vec3 var12 = var5.subtract(this.position());
         double var7 = Math.min(0.4, var12.length() * 0.2);
         Vec3 var9 = this.castTicks <= 0 && !(var12.lengthSqr() < 0.01) ? var12.normalize().scale(var7) : Vec3.ZERO;
         this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(var9.scale(0.4)));
         if (var9.horizontalDistanceSqr() > 0.001) {
            float var10 = (float)(Math.atan2(var9.z, var9.x) * 180.0 / Math.PI) - 90.0F;
            this.setYRot(var10);
            this.setYBodyRot(var10);
         }
      }
   }

   private void takeOff(int var1) {
      this.entityData.set(MEDITATING, false);
      this.takeoff = this.position();
      this.airTicks = var1;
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

   public boolean causeFallDamage(float var1, float var2, DamageSource var3) {
      return !this.canFly() && super.causeFallDamage(var1, var2, var3);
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

   public boolean removeWhenFarAway(double var1) {
      return this.wanderer && this.customer == null && this.duelist == null && var1 > 9216.0;
   }

   private void updateCast() {
      LivingEntity var1 = this.getTarget();
      if (this.castTicks > 0) {
         this.getNavigation().stop();
         if (var1 != null && var1.isAlive()) {
            if (this.castTicks % 4 == 0) {
               this.warn();
            }

            if (--this.castTicks == 0) {
               this.strike(var1);
               this.endCast();
            }
         } else {
            this.endCast();
         }
      } else if (var1 != null && var1.isAlive() && this.fights() && --this.castCooldown <= 0) {
         double var2 = (double)this.distanceTo(var1);
         int var4 = this.kind().realm.ordinal();
         this.castType = 0;
         if (var4 >= Realm.NASCENT.ordinal() && this.random.nextInt(3) == 0) {
            this.castType = 4;
         } else if (var4 >= Realm.CORE.ordinal() && var2 < 4.0) {
            this.castType = 3;
         } else if (var4 >= Realm.FOUNDATION.ordinal() && var2 > 3.0 && var2 < 14.0) {
            this.castType = 2;
         } else if (var2 > 4.0 && var2 < 9.0) {
            this.castType = 1;
         }

         if (this.castType == 0) {
            this.castCooldown = 20;
         } else {
            this.castSpot = var1.position();
            this.castTicks = this.castType == 4 ? 30 : 16;
            this.entityData.set(CASTING, true);
            this.getLookControl().setLookAt(var1, 60.0F, 60.0F);
         }
      }
   }

   private void endCast() {
      this.castTicks = 0;
      this.castCooldown = 90;
      this.entityData.set(CASTING, false);
   }

   private void warn() {
      ServerLevel var1 = (ServerLevel)this.level();
      Vec3 var2 = this.castType == 3 ? this.position() : this.castSpot;
      double var3 = this.castType == 3 ? 4.0 : (this.castType == 4 ? 2.0 : 1.2);

      for (int var5 = 0; var5 < 24; var5++) {
         double var6 = (double)var5 * Math.PI / 12.0;
         var1.sendParticles(DANGER, var2.x + Math.cos(var6) * var3, var2.y + 0.2, var2.z + Math.sin(var6) * var3, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   private void strike(LivingEntity var1) {
      ServerLevel var2 = (ServerLevel)this.level();
      float var3 = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F;
      switch (this.castType) {
         case 1:
            Vec3 var9 = this.castSpot.subtract(this.position()).normalize();
            this.setDeltaMovement(var9.x * 1.1, 0.3, var9.z * 1.1);
            this.playSound(SoundEvents.PHANTOM_FLAP, 1.0F, 1.4F);
            break;
         case 2:
            Vec3 var8 = this.getEyePosition();
            Vec3 var5 = this.castSpot.add(0.0, 1.0, 0.0).subtract(var8);

            for (int var6 = 1; var6 <= 8; var6++) {
               Vec3 var7 = var8.add(var5.scale((double)var6 / 8.0));
               var2.sendParticles(ParticleTypes.SWEEP_ATTACK, var7.x, var7.y, var7.z, 1, 0.0, 0.0, 0.0, 0.0);
            }

            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.0F);
            if (this.hasLineOfSight(var1) && var1.position().distanceTo(this.castSpot) < 1.8) {
               this.hurtTarget(var1, var3);
            }
            break;
         case 3:
            var2.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 8, 1.8, 0.3, 1.8, 0.0);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 0.8F, 1.3F);
            if ((double)this.distanceTo(var1) < 4.3) {
               this.hurtTarget(var1, var3);
               var1.knockback(1.2, this.getX() - var1.getX(), this.getZ() - var1.getZ());
               var1.hurtMarked = true;
            }
            break;
         case 4:
            LightningBolt var4 = (LightningBolt)EntityType.LIGHTNING_BOLT.create(var2);
            if (var4 != null) {
               var4.moveTo(this.castSpot);
               var4.setVisualOnly(true);
               var2.addFreshEntity(var4);
            }

            if (var1.position().distanceTo(this.castSpot) < 2.3) {
               this.hurtTarget(var1, var3 * 1.4F);
            }
      }
   }

   private void hurtTarget(LivingEntity var1, float var2) {
      var1.hurt(this.damageSources().mobAttack(this), var2);
   }

   public boolean isDueling() {
      return this.duelist != null;
   }

   public boolean isDueling(Player var1) {
      return this.duelist != null && this.duelist.equals(var1.getUUID());
   }

   public void startDuel(ServerPlayer var1) {
      this.startDuel(var1, 1800);
   }

   public void startDuel(ServerPlayer var1, int var2) {
      this.duelist = var1.getUUID();
      this.duelTicks = var2;
      this.castCooldown = 40;
      this.setHealth(this.getMaxHealth());
      this.setTarget(var1);
   }

   private void tickDuel() {
      Player var1 = this.level().getPlayerByUUID(this.duelist);
      if (var1 != null && var1.isAlive() && !(var1.distanceToSqr(this) > 1024.0) && --this.duelTicks > 0) {
         this.setTarget(var1);
      } else {
         if (var1 instanceof ServerPlayer var2) {
            Cultivation.say(var2, ChatFormatting.GRAY, "message.jalandao.duel.cancel");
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

   public float suppression(CultivationData var1) {
      int var2 = this.kind().realm.ordinal() - var1.realm.ordinal();
      return var2 <= 0 ? 1.0F : Math.max(0.25F, 1.0F - 0.3F * (float)var2);
   }

   public boolean hurt(DamageSource var1, float var2) {
      if (this.level().isClientSide) {
         return false;
      } else {
         boolean var3 = var1.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
         if (!var3 && var1.getEntity() instanceof ServerPlayer var4) {
            var2 *= this.suppression(CultivationData.get(var4));
         }

         if (!var3 && this.duelist != null) {
            if (var1.getEntity() instanceof ServerPlayer var7 && var7.getUUID().equals(this.duelist)) {
               var2 = Math.min(var2, this.getHealth() - this.getMaxHealth() * 0.2F);
               boolean var9 = super.hurt(var1, var2);
               if (this.getHealth() <= this.getMaxHealth() * 0.3F) {
                  this.endDuel();
                  if (!DuelManager.npcYielded(var7, this)) {
                     NpcInteraction.duelWon(var7, this.kind());
                  }
               }

               return var9;
            }

            return false;
         } else {
            return super.hurt(var1, var2);
         }
      }
   }

   public void die(DamageSource var1) {
      boolean var2 = !this.dead;
      super.die(var1);
      if (var2 && this.dead && !this.level().isClientSide) {
         if (this.resident && this.level() instanceof ServerLevel var3) {
            RespawnData.get(var3).add(this.kind().id, this.home != null ? this.home : this.blockPosition(), NpcRespawn.due(var3.getGameTime(), this.random));
         }

         if (this.kind().hostile() && var1.getEntity() instanceof ServerPlayer var5) {
            NpcInteraction.slainHostile(var5, this);
         }
      }
   }

   protected void dropCustomDeathLoot(DamageSource var1, int var2, boolean var3) {
      super.dropCustomDeathLoot(var1, var2, var3);
      if (this.kind() == NpcKind.GEROBAK) {
         this.spawnAtLocation(Cargo.goods(Cargo.of(this.getUUID())));
      }

      if (this.stolen > 0) {
         this.spawnAtLocation(new ItemStack(NpcKind.coin(), this.stolen));
      }

      if (this.kind().hostile()) {
         int var4 = this.kind().realm.ordinal();
         this.spawnAtLocation(new ItemStack((ItemLike)ModContent.SPIRIT_STONE.get(), var4 * 2 + this.random.nextInt(var4 * 2 + 1)));
         this.spawnAtLocation(new ItemStack((ItemLike)ModContent.BEAST_CORE.get(), Math.max(1, var4 - 1)));
         this.spawnAtLocation(new ItemStack((ItemLike)ModContent.GOLD_COIN.get(), var4 * 4 + this.random.nextInt(5)));
         if (var4 >= Realm.CORE.ordinal()) {
            this.spawnAtLocation(new ItemStack((ItemLike)ModContent.GOLDEN_CORE_PILL.get()));
         } else if (this.random.nextInt(3) == 0) {
            this.spawnAtLocation(new ItemStack((ItemLike)ModContent.QI_PILL.get()));
         }
      }
   }

   protected InteractionResult mobInteract(Player var1, InteractionHand var2) {
      if (var2 == InteractionHand.MAIN_HAND && this.isAlive() && !this.kind().hostile()) {
         if (var1 instanceof ServerPlayer var3) {
            if (this.getTags().contains("jalandao_arena")) {
               if (this.getTags().contains("jalandao_wasit")) {
                  Cultivation.say(var3, ChatFormatting.GOLD, "message.jalandao.duel.referee_hint");
               }

               return InteractionResult.CONSUME;
            }

            if (this.isDueling()) {
               return InteractionResult.CONSUME;
            }

            if (this.getTarget() == var1) {
               Cultivation.say(var3, ChatFormatting.RED, "message.jalandao.npc.angry");
            } else {
               NpcInteraction.open(var3, this);
            }
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide);
      } else {
         return super.mobInteract(var1, var2);
      }
   }

   public void setTradingPlayer(@Nullable Player var1) {
      this.customer = var1;
   }

   @Nullable
   public Player getTradingPlayer() {
      return this.customer;
   }

   public MerchantOffers getOffers() {
      long var1 = this.level().getGameTime() / 24000L;
      if (this.offers == null) {
         this.offers = NpcTrades.create(this.kind());
         this.restockDay = var1;
      } else if (var1 != this.restockDay) {
         this.offers.forEach(MerchantOffer::resetUses);
         this.restockDay = var1;
      }

      return this.offers;
   }

   public void overrideOffers(MerchantOffers var1) {
      this.offers = var1;
   }

   public void notifyTrade(MerchantOffer var1) {
      var1.increaseUses();
      this.playSound((SoundEvent)ModSounds.CHIME.get(), 1.0F, 1.0F);
   }

   public void notifyTradeUpdated(ItemStack var1) {
   }

   public int getVillagerXp() {
      return 0;
   }

   public void overrideXp(int var1) {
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

   public void addAdditionalSaveData(CompoundTag var1) {
      super.addAdditionalSaveData(var1);
      var1.putString("Kind", this.kind().id);
      var1.putBoolean("Wanderer", this.wanderer);
      var1.putBoolean("Resident", this.resident);
      var1.putInt("Stolen", this.stolen);
      if (this.destination != null) {
         var1.putLong("Destination", this.destination.asLong());
      }

      if (this.home != null) {
         var1.put("Home", NbtUtils.writeBlockPos(this.home));
      }

      if (this.takeoff != null) {
         var1.put("Takeoff", NbtUtils.writeBlockPos(BlockPos.containing(this.takeoff)));
      }

      if (this.offers != null) {
         var1.put("Offers", this.offers.createTag());
         var1.putLong("RestockDay", this.restockDay);
      }
   }

   public void readAdditionalSaveData(CompoundTag var1) {
      super.readAdditionalSaveData(var1);
      NpcKind var2 = NpcKind.byId(var1.getString("Kind"));
      this.stolen = var1.getInt("Stolen");
      this.destination = var1.contains("Destination") ? BlockPos.of(var1.getLong("Destination")) : null;
      if (!var1.contains("Health")) {
         this.setKind(var2);
         this.resident = true;
      } else {
         this.entityData.set(KIND, var2.ordinal());
         this.resident = var1.getBoolean("Resident");
      }

      this.wanderer = var1.getBoolean("Wanderer");
      if (var1.contains("Home")) {
         this.home = NbtUtils.readBlockPos(var1.getCompound("Home"));
      }

      if (var1.contains("Takeoff")) {
         this.takeoff = Vec3.atBottomCenterOf(NbtUtils.readBlockPos(var1.getCompound("Takeoff")));
         this.entityData.set(AIRBORNE, true);
         this.setNoGravity(true);
      }

      if (var1.contains("Offers")) {
         this.offers = new MerchantOffers(var1.getCompound("Offers"));
         this.restockDay = var1.getLong("RestockDay");
      }
   }
}

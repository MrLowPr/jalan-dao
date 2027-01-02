package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.ModSounds;
import com.mrlowpr.jalandao.persistence.RespawnData;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.UUID;

/** Satu entitas untuk dua puluh jenis NPC; jenisnya menentukan ranah, rupa, dan perannya. */
public class CultivatorEntity extends PathfinderMob implements Merchant {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(CultivatorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(CultivatorEntity.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions DANGER = new DustParticleOptions(new Vector3f(1f, 0.15f, 0.1f), 1.2f);
    private static final int DUEL_TICKS = 20 * 90;
    /** Duel selesai saat nyawa salah satu pihak tinggal segini. */
    public static final float DUEL_YIELD = 0.3f;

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
    /** Tag yang memaksa NPC tetap terbang (untuk perintah dan pengujian). */
    public static final String TAG_FLY = "jalandao_terbang";
    /** Titik lepas landas; tidak null selama NPC belum mendarat. */
    private Vec3 takeoff;
    private boolean landing;
    private int airTicks;
    private int airCooldown = 300;
    private int airStrike;

    private static final EntityDataAccessor<Boolean> MEDITATING = SynchedEntityData.defineId(CultivatorEntity.class, EntityDataSerializers.BOOLEAN);
    /** Penetap: berasal dari struktur atau tempat lahir, muncul lagi setelah mati. */
    private boolean resident;
    private NpcBrain.Activity activity = NpcBrain.Activity.WALK;
    private int activityTicks = 40;
    private boolean urgent;
    private BlockPos errand;
    private CultivatorEntity companion;
    /** Tujuan gerobak. */
    private BlockPos destination;
    /** Koin yang dirampas, dijatuhkan lagi saat bandit kalah. */
    private int stolen;

    public CultivatorEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.ATTACK_DAMAGE, 2)
                .add(Attributes.ARMOR, 0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(KIND, 0);
        entityData.define(CASTING, false);
        entityData.define(AIRBORNE, false);
        entityData.define(MEDITATING, false);
    }

    public NpcKind kind() {
        return NpcKind.byOrdinal(entityData.get(KIND));
    }

    public boolean isCasting() {
        return entityData.get(CASTING);
    }

    /** Mengatur jenis beserta status dan senjatanya. */
    public void setKind(NpcKind kind) {
        entityData.set(KIND, kind.ordinal());
        base(Attributes.MAX_HEALTH, kind.maxHealth());
        base(Attributes.ATTACK_DAMAGE, kind.damage());
        base(Attributes.ARMOR, kind.armor());
        base(Attributes.KNOCKBACK_RESISTANCE, kind.realm.ordinal() * 0.15);
        Item weapon = kind.weapon();
        setItemSlot(EquipmentSlot.MAINHAND, weapon == null ? ItemStack.EMPTY : new ItemStack(weapon));
        setDropChance(EquipmentSlot.MAINHAND, 0f);
        setHealth(getMaxHealth());
        offers = null;
    }

    private void base(net.minecraft.world.entity.ai.attributes.Attribute attribute, double value) {
        AttributeInstance instance = getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    public void setWanderer(boolean wanderer) {
        this.wanderer = wanderer;
    }

    public boolean isWanderer() {
        return wanderer;
    }

    /** Menjadikan NPC ini penetap di tempat tertentu. */
    public void settle(BlockPos at) {
        resident = true;
        home = at;
        setPersistenceRequired();
    }

    public void travel(@Nullable BlockPos to) {
        destination = to;
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && stolen == 0 && kind() == NpcKind.BANDIT && target instanceof net.minecraft.server.level.ServerPlayer player
                && Bandits.preys(com.mrlowpr.jalandao.cultivation.CultivationData.get(player).realm)) {
            stolen = player.getInventory().clearOrCountMatchingItems(stack -> stack.is(NpcKind.coin()), 5,
                    player.inventoryMenu.getCraftSlots());
            if (stolen > 0) {
                player.sendSystemMessage(Component.translatable("message.jalandao.robbed", stolen)
                        .withStyle(net.minecraft.ChatFormatting.RED));
            }
        }
        return hit;
    }

    public boolean isResident() {
        return resident;
    }

    public boolean isMeditating() {
        return entityData.get(MEDITATING);
    }

    public NpcBrain.Activity activity() {
        return activity;
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable(kind().nameKey());
    }

    // ---------- tujuan ----------

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.4) {
            @Override
            public boolean canUse() {
                return kind().realm == Realm.MORTAL && super.canUse();
            }
        });
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            public boolean canUse() {
                return fights() && activity != NpcBrain.Activity.FLEE && castTicks == 0 && !isAirborne() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return fights() && activity != NpcBrain.Activity.FLEE && castTicks == 0 && !isAirborne() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7) {
            @Override
            public boolean canUse() {
                // berhenti kalau ada yang mendekat, supaya mudah diajak bicara
                return activity == NpcBrain.Activity.WALK && !isAirborne()
                        && level().getNearestPlayer(CultivatorEntity.this, 4) == null && super.canUse();
            }
        });
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return fights() && duelist == null && super.canUse();
            }
        });
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                // bandit tidak mengusik pemain yang ranahnya sudah di atas Radiant
                other -> kind() != NpcKind.BANDIT || !(other instanceof Player player)
                        || Bandits.preys(com.mrlowpr.jalandao.cultivation.CultivationData.get(player).realm)) {
            @Override
            public boolean canUse() {
                return kind().hostile() && super.canUse();
            }
        });
        // kultivator baik ikut menghalau monster di dekatnya
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                target -> !(target instanceof Creeper) && !(target instanceof BossEntity)
                        && !(target instanceof com.mrlowpr.jalandao.beast.BeastEntity beast
                        && beast.kind() == com.mrlowpr.jalandao.beast.BeastKind.QILIN)) {
            @Override
            public boolean canUse() {
                return fights() && !kind().hostile() && duelist == null && super.canUse();
            }
        });
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, CultivatorEntity.class, 40, true, false, this::rivals) {
            @Override
            public boolean canUse() {
                return fights() && duelist == null && customer == null && super.canUse();
            }
        });
    }

    /** Musuh dan kultivator baik saling serang, asal lawannya tidak jauh lebih kuat. */
    private boolean rivals(LivingEntity other) {
        return other instanceof CultivatorEntity npc && npc.kind().hostile() != kind().hostile()
                && !npc.isDueling() && !npc.isNoAi() && !npc.isInvulnerable()
                && npc.kind().realm.ordinal() <= kind().realm.ordinal() + 1;
    }

    private boolean fights() {
        return kind().realm != Realm.MORTAL;
    }

    // ---------- tick ----------

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!wanderer) {
            if (home == null) home = blockPosition();
            // radius -1 berarti bebas, dipakai saat bertarung atau kabur
            restrictTo(home, getTarget() == null && activity != NpcBrain.Activity.FLEE ? 16 : -1);
        }
        if (duelist != null) tickDuel();
        if (tickCount % 100 == 0 && getTarget() == null && getHealth() < getMaxHealth()) heal(getMaxHealth() * 0.1f);
        updateActivity();
        updateCast();
        updateFlight();
    }

    // ---------- kegiatan (behavior tree) ----------

    @Nullable
    private LivingEntity threat() {
        if (getTarget() != null && getTarget().isAlive()) return getTarget();
        if (getLastHurtByMob() != null && getLastHurtByMob().isAlive()) return getLastHurtByMob();
        if (kind().realm != Realm.MORTAL) return null;
        return level().getEntitiesOfClass(CultivatorEntity.class, getBoundingBox().inflate(8),
                other -> other != this && other.kind().hostile() && !kind().hostile()).stream().findFirst().orElse(null);
    }

    private NpcBrain.Context context(@Nullable LivingEntity threat) {
        NpcBrain.Context context = new NpcBrain.Context();
        context.health = getHealth() / getMaxHealth();
        context.mortal = kind().realm == Realm.MORTAL;
        context.hostile = kind().hostile();
        context.trader = kind().can(NpcKind.Cap.TRADE);
        context.questGiver = kind().can(NpcKind.Cap.QUEST);
        context.dueling = duelist != null;
        context.customer = customer != null;
        context.threatened = threat != null;
        context.threatIsPlayer = threat instanceof Player;
        context.playerNear = level().getNearestPlayer(this, 3) != null;
        long time = level().getDayTime() % 24000;
        context.night = time > 13000 && time < 23000;
        context.roll = random.nextDouble();
        return context;
    }

    private void updateActivity() {
        if (kind() == NpcKind.GEROBAK && destination != null && customer == null && threat() == null) {
            // gerobak terus berjalan ke tujuannya, sepotong demi sepotong
            activity = NpcBrain.Activity.REST;
            activityTicks = 0;
            if (getNavigation().isDone() || tickCount % 100 == 0) advanceCart();
            return;
        }
        activityTicks--;
        if (tickCount % 10 == 0 || activityTicks <= 0) {
            LivingEntity threat = threat();
            boolean now = threat != null || customer != null
                    || !kind().hostile() && level().getNearestPlayer(this, 3) != null;
            // putuskan ulang saat waktunya habis atau ada keadaan mendesak yang muncul atau selesai
            if (activityTicks <= 0 || now || urgent) {
                NpcBrain.Context context = context(threat);
                if (!now) lookAround(context);
                begin(NpcBrain.decide(context), now);
            }
            urgent = now;
        }
        perform();
    }

    private void advanceCart() {
        Vec3 way = new Vec3(destination.getX() - getX(), 0, destination.getZ() - getZ());
        if (way.lengthSqr() < 36) {
            destination = null;
            return;
        }
        Vec3 next = position().add(way.normalize().scale(14));
        int x = net.minecraft.util.Mth.floor(next.x);
        int z = net.minecraft.util.Mth.floor(next.z);
        if (!level().hasChunk(x >> 4, z >> 4)) return;
        int y = level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        getNavigation().moveTo(x + 0.5, y, z + 0.5, 0.6);
    }

    /** Pemindaian sekitar yang lebih mahal, hanya saat memilih kegiatan santai. */
    private void lookAround(NpcBrain.Context context) {
        errand = null;
        companion = null;
        context.marketNear = peer(16, npc -> npc.kind().can(NpcKind.Cap.TRADE)) != null;
        context.companionNear = peer(10, npc -> npc.getTarget() == null && !npc.isAirborne()) != null;
        context.boardNear = context.questGiver && BlockPos.findClosestMatch(blockPosition(), 12, 3,
                pos -> level().getBlockState(pos).is(StructureBlocks.QUEST_BOARD.get())).isPresent();
        context.flightReady = canFly() && airCooldown == 0 && level().getNearestPlayer(this, 8) == null
                && level().canSeeSky(blockPosition().above(2));
    }

    @Nullable
    private CultivatorEntity peer(int range, java.util.function.Predicate<CultivatorEntity> filter) {
        CultivatorEntity best = null;
        for (CultivatorEntity other : level().getEntitiesOfClass(CultivatorEntity.class, getBoundingBox().inflate(range, 4, range),
                npc -> npc != this && npc.isAlive() && !npc.isNoAi() && npc.kind().hostile() == kind().hostile())) {
            if (filter.test(other) && (best == null || distanceToSqr(other) < distanceToSqr(best))) best = other;
        }
        return best;
    }

    private void begin(NpcBrain.Activity next, boolean pressing) {
        boolean changed = next != activity;
        activity = next;
        activityTicks = pressing ? 20 : 200 + random.nextInt(400);
        entityData.set(MEDITATING, next == NpcBrain.Activity.MEDITATE && !isAirborne());
        if (changed) getNavigation().stop();
        switch (next) {
            case MARKET -> companion = peer(16, npc -> npc.kind().can(NpcKind.Cap.TRADE));
            case CHAT -> {
                companion = peer(10, npc -> npc.getTarget() == null && !npc.isAirborne());
                if (companion != null) companion.invite(this);
            }
            case BOARD -> errand = BlockPos.findClosestMatch(blockPosition(), 12, 3,
                    pos -> level().getBlockState(pos).is(StructureBlocks.QUEST_BOARD.get())).orElse(null);
            case FLY -> {
                if (!isAirborne() && duelist == null) takeOff(200);
            }
            default -> {
            }
        }
    }

    /** Diajak mengobrol oleh NPC lain. */
    private void invite(CultivatorEntity other) {
        if (urgent || activity != NpcBrain.Activity.WALK && activity != NpcBrain.Activity.REST) return;
        activity = NpcBrain.Activity.CHAT;
        activityTicks = 160;
        companion = other;
        getNavigation().stop();
    }

    private void perform() {
        switch (activity) {
            case SERVE -> {
                getNavigation().stop();
                Player player = customer != null ? customer : level().getNearestPlayer(this, 4);
                if (player != null) getLookControl().setLookAt(player, 30f, 30f);
            }
            case REST -> getNavigation().stop();
            case MEDITATE -> meditate();
            case FLEE -> flee();
            case MARKET -> visit(companion == null || !companion.isAlive() ? null : companion.position(), ParticleTypes.HAPPY_VILLAGER);
            case CHAT -> visit(companion == null || !companion.isAlive() ? null : companion.position(), ParticleTypes.NOTE);
            case BOARD -> visit(errand == null ? null : Vec3.atCenterOf(errand), ParticleTypes.ENCHANT);
            default -> {
            }
        }
    }

    /** Berjalan ke tujuan, lalu berurusan di sana sambil sesekali memberi tanda. */
    private void visit(@Nullable Vec3 place, net.minecraft.core.particles.SimpleParticleType sign) {
        if (place == null) {
            activity = NpcBrain.Activity.WALK;
            return;
        }
        if (position().distanceToSqr(place) > 6.5) {
            if (tickCount % 20 == 0 || getNavigation().isDone()) getNavigation().moveTo(place.x, place.y, place.z, 0.7);
            return;
        }
        getNavigation().stop();
        getLookControl().setLookAt(place.x, place.y + 1, place.z);
        if (tickCount % 40 == 0) {
            swing(InteractionHand.MAIN_HAND);
            ((ServerLevel) level()).sendParticles(sign, getX(), getY() + 2.1, getZ(), 3, 0.25, 0.2, 0.25, 0);
        }
    }

    private void meditate() {
        getNavigation().stop();
        if (tickCount % 10 == 0) {
            ((ServerLevel) level()).sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.4, getZ(), 2, 0.5, 0.2, 0.5, 0.01);
        }
        if (tickCount % 40 == 0 && getHealth() < getMaxHealth()) heal(getMaxHealth() * 0.05f);
    }

    private void flee() {
        LivingEntity threat = threat();
        if (threat == null || !getNavigation().isDone()) return;
        Vec3 away = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(this, 16, 7, threat.position());
        if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.3);
    }

    // ---------- terbang ----------

    public boolean isAirborne() {
        return entityData.get(AIRBORNE);
    }

    /** Fondasi ke atas bisa mengendarai pedang. */
    public boolean canFly() {
        return kind().realm.ordinal() >= Realm.FOUNDATION.ordinal();
    }

    private boolean wantsToFight(LivingEntity target) {
        return target != null && target.isAlive() && (target.getY() - getY() > 3 || distanceToSqr(target) > 100
                || isAirborne() && distanceToSqr(target) < 40 * 40);
    }

    private void updateFlight() {
        // duel melarang terbang, sama seperti untuk pemain
        boolean grounded = !canFly() || duelist != null || customer != null;
        LivingEntity target = getTarget();
        boolean forced = getTags().contains(TAG_FLY);
        if (airCooldown > 0) airCooldown--;
        if (!isAirborne()) {
            if (grounded) return;
            if (forced || activity != NpcBrain.Activity.FLEE && wantsToFight(target)) takeOff(100);
            return;
        }

        getNavigation().stop();
        fallDistance = 0;
        if (airTicks > 0) airTicks--;
        // ada yang mendekat untuk bicara: turun
        boolean visitor = target == null && !forced && level().getNearestPlayer(this, 6) != null;
        landing = grounded || visitor || !forced && airTicks == 0 && !wantsToFight(target);

        Vec3 goal;
        if (landing) {
            Vec3 flat = new Vec3(takeoff.x - getX(), 0, takeoff.z - getZ());
            if (flat.lengthSqr() > 1) {
                goal = new Vec3(takeoff.x, takeoff.y + 4, takeoff.z);
            } else {
                goal = new Vec3(takeoff.x, takeoff.y - 1, takeoff.z);
                if (onGround() || getY() <= takeoff.y + 0.3) {
                    land();
                    return;
                }
            }
        } else if (target != null && target.isAlive()) {
            goal = target.position();
            airTicks = Math.max(airTicks, 60);
            if (airStrike > 0) airStrike--;
            if (castTicks == 0 && airStrike == 0 && distanceToSqr(target) < 7) {
                swing(InteractionHand.MAIN_HAND);
                doHurtTarget(target);
                airStrike = 20;
            }
        } else {
            double angle = tickCount * 0.04 + getId();
            goal = takeoff.add(Math.cos(angle) * 7, 7, Math.sin(angle) * 7);
        }

        Vec3 way = goal.subtract(position());
        double speed = Math.min(0.4, way.length() * 0.2);
        Vec3 wanted = castTicks > 0 || way.lengthSqr() < 0.01 ? Vec3.ZERO : way.normalize().scale(speed);
        setDeltaMovement(getDeltaMovement().scale(0.6).add(wanted.scale(0.4)));
        if (wanted.horizontalDistanceSqr() > 0.001) {
            float yaw = (float) (Math.atan2(wanted.z, wanted.x) * 180 / Math.PI) - 90;
            setYRot(yaw);
            setYBodyRot(yaw);
        }
    }

    private void takeOff(int ticks) {
        entityData.set(MEDITATING, false);
        takeoff = position();
        airTicks = ticks;
        landing = false;
        entityData.set(AIRBORNE, true);
        setNoGravity(true);
        setDeltaMovement(getDeltaMovement().add(0, 0.5, 0));
        playSound(ModSounds.FLIGHT.get(), 0.7f, 1f);
    }

    private void land() {
        takeoff = null;
        airCooldown = 400;
        entityData.set(AIRBORNE, false);
        setNoGravity(false);
        fallDistance = 0;
        setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return !canFly() && super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
    }

    @Override
    public void checkDespawn() {
        if (level().getDifficulty() == Difficulty.PEACEFUL && kind().hostile()) {
            discard();
            return;
        }
        super.checkDespawn();
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return wanderer && customer == null && duelist == null && distanceSqr > 96 * 96;
    }

    // ---------- jurus ----------

    private void updateCast() {
        LivingEntity target = getTarget();
        if (castTicks > 0) {
            getNavigation().stop();
            if (target == null || !target.isAlive()) {
                endCast();
                return;
            }
            if (castTicks % 4 == 0) warn();
            if (--castTicks == 0) {
                strike(target);
                endCast();
            }
            return;
        }
        if (target == null || !target.isAlive() || !fights() || --castCooldown > 0) return;
        double distance = distanceTo(target);
        int rank = kind().realm.ordinal();
        castType = 0;
        if (rank >= Realm.NASCENT.ordinal() && random.nextInt(3) == 0) castType = 4;
        else if (rank >= Realm.CORE.ordinal() && distance < 4) castType = 3;
        else if (rank >= Realm.FOUNDATION.ordinal() && distance > 3 && distance < 14) castType = 2;
        else if (distance > 4 && distance < 9) castType = 1;
        if (castType == 0) {
            castCooldown = 20;
            return;
        }
        castSpot = target.position();
        castTicks = castType == 4 ? 30 : 16;
        entityData.set(CASTING, true);
        getLookControl().setLookAt(target, 60f, 60f);
    }

    private void endCast() {
        castTicks = 0;
        castCooldown = 90;
        entityData.set(CASTING, false);
    }

    private void warn() {
        ServerLevel level = (ServerLevel) level();
        Vec3 center = castType == 3 ? position() : castSpot;
        double radius = castType == 3 ? 4 : castType == 4 ? 2 : 1.2;
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            level.sendParticles(DANGER, center.x + Math.cos(a) * radius, center.y + 0.2, center.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    private void strike(LivingEntity target) {
        ServerLevel level = (ServerLevel) level();
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2f;
        switch (castType) {
            case 1 -> {
                Vec3 to = castSpot.subtract(position()).normalize();
                setDeltaMovement(to.x * 1.1, 0.3, to.z * 1.1);
                playSound(SoundEvents.PHANTOM_FLAP, 1f, 1.4f);
            }
            case 2 -> {
                Vec3 from = getEyePosition();
                Vec3 step = castSpot.add(0, 1, 0).subtract(from);
                for (int i = 1; i <= 8; i++) {
                    Vec3 p = from.add(step.scale(i / 8.0));
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1f, 1f);
                if (hasLineOfSight(target) && target.position().distanceTo(castSpot) < 1.8) hurtTarget(target, damage);
            }
            case 3 -> {
                level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.5, getZ(), 8, 1.8, 0.3, 1.8, 0);
                playSound(SoundEvents.GENERIC_EXPLODE, 0.8f, 1.3f);
                if (distanceTo(target) < 4.3) {
                    hurtTarget(target, damage);
                    target.knockback(1.2, getX() - target.getX(), getZ() - target.getZ());
                    target.hurtMarked = true;
                }
            }
            case 4 -> {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(castSpot);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                if (target.position().distanceTo(castSpot) < 2.3) hurtTarget(target, damage * 1.4f);
            }
            default -> {
            }
        }
    }

    private void hurtTarget(LivingEntity target, float amount) {
        target.hurt(damageSources().mobAttack(this), amount);
    }

    // ---------- duel ----------

    public boolean isDueling() {
        return duelist != null;
    }

    public boolean isDueling(Player player) {
        return duelist != null && duelist.equals(player.getUUID());
    }

    public void startDuel(ServerPlayer player) {
        startDuel(player, DUEL_TICKS);
    }

    public void startDuel(ServerPlayer player, int ticks) {
        duelist = player.getUUID();
        duelTicks = ticks;
        castCooldown = 40;
        setHealth(getMaxHealth());
        setTarget(player);
    }

    private void tickDuel() {
        Player player = level().getPlayerByUUID(duelist);
        if (player == null || !player.isAlive() || player.distanceToSqr(this) > 32 * 32 || --duelTicks <= 0) {
            if (player instanceof ServerPlayer server) Cultivation.say(server, ChatFormatting.GRAY, "message.jalandao.duel.cancel");
            endDuel();
            return;
        }
        setTarget(player);
    }

    public void endDuel() {
        duelist = null;
        setTarget(null);
        setLastHurtByMob(null);
        getNavigation().stop();
        setHealth(getMaxHealth());
    }

    /** Pengali damage pemain yang ranahnya di bawah ranah NPC. */
    public float suppression(CultivationData data) {
        int gap = kind().realm.ordinal() - data.realm.ordinal();
        return gap <= 0 ? 1f : Math.max(0.25f, 1f - 0.3f * gap);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) return false;
        boolean forced = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (!forced && source.getEntity() instanceof ServerPlayer player) {
            amount *= suppression(CultivationData.get(player));
        }
        if (!forced && duelist != null) {
            // selama duel hanya lawannya yang bisa melukai, dan tidak sampai mati
            if (!(source.getEntity() instanceof ServerPlayer player) || !player.getUUID().equals(duelist)) return false;
            amount = Math.min(amount, getHealth() - getMaxHealth() * 0.2f);
            boolean hit = super.hurt(source, amount);
            if (getHealth() <= getMaxHealth() * DUEL_YIELD) {
                endDuel();
                if (!DuelManager.npcYielded(player, this)) NpcInteraction.duelWon(player, kind());
            }
            return hit;
        }
        return super.hurt(source, amount);
    }

    // ---------- kematian ----------

    @Override
    public void die(DamageSource source) {
        boolean first = !dead;
        super.die(source);
        if (!first || !dead || level().isClientSide) return;
        if (resident && level() instanceof ServerLevel server) {
            RespawnData.get(server).add(kind().id, home != null ? home : blockPosition(),
                    NpcRespawn.due(server.getGameTime(), random));
        }
        if (kind().hostile() && source.getEntity() instanceof ServerPlayer player) NpcInteraction.slainHostile(player, this);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (kind() == NpcKind.GEROBAK) spawnAtLocation(Cargo.goods(Cargo.of(getUUID())));
        if (stolen > 0) spawnAtLocation(new net.minecraft.world.item.ItemStack(NpcKind.coin(), stolen));
        if (!kind().hostile()) return;
        int rank = kind().realm.ordinal();
        spawnAtLocation(new ItemStack(ModContent.SPIRIT_STONE.get(), rank * 2 + random.nextInt(rank * 2 + 1)));
        spawnAtLocation(new ItemStack(ModContent.BEAST_CORE.get(), Math.max(1, rank - 1)));
        spawnAtLocation(new ItemStack(ModContent.GOLD_COIN.get(), rank * 4 + random.nextInt(5)));
        if (rank >= Realm.CORE.ordinal()) spawnAtLocation(new ItemStack(ModContent.GOLDEN_CORE_PILL.get()));
        else if (random.nextInt(3) == 0) spawnAtLocation(new ItemStack(ModContent.QI_PILL.get()));
    }

    // ---------- interaksi dan dagang ----------

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !isAlive() || kind().hostile()) return super.mobInteract(player, hand);
        if (player instanceof ServerPlayer server) {
            if (getTags().contains(DuelManager.TAG_ARENA)) {
                if (getTags().contains(DuelManager.TAG_REFEREE)) {
                    Cultivation.say(server, ChatFormatting.GOLD, "message.jalandao.duel.referee_hint");
                }
                return InteractionResult.CONSUME;
            }
            if (isDueling()) return InteractionResult.CONSUME;
            if (getTarget() == player) Cultivation.say(server, ChatFormatting.RED, "message.jalandao.npc.angry");
            else NpcInteraction.open(server, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        customer = player;
    }

    @Nullable
    @Override
    public Player getTradingPlayer() {
        return customer;
    }

    @Override
    public MerchantOffers getOffers() {
        long day = level().getGameTime() / 24000;
        if (offers == null) {
            offers = NpcTrades.create(kind());
            restockDay = day;
        } else if (day != restockDay) {
            offers.forEach(MerchantOffer::resetUses);
            restockDay = day;
        }
        return offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        playSound(ModSounds.CHIME.get(), 1f, 1f);
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {}

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {}

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return ModSounds.CHIME.get();
    }

    public boolean isClientSide() {
        return level().isClientSide;
    }

    // ---------- simpan ----------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Kind", kind().id);
        tag.putBoolean("Wanderer", wanderer);
        tag.putBoolean("Resident", resident);
        tag.putInt("Stolen", stolen);
        if (destination != null) tag.putLong("Destination", destination.asLong());
        if (home != null) tag.put("Home", NbtUtils.writeBlockPos(home));
        if (takeoff != null) tag.put("Takeoff", NbtUtils.writeBlockPos(BlockPos.containing(takeoff)));
        if (offers != null) {
            tag.put("Offers", offers.createTag());
            tag.putLong("RestockDay", restockDay);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        NpcKind kind = NpcKind.byId(tag.getString("Kind"));
        // NPC dari file struktur hanya membawa jenisnya: lengkapi status dan senjata
        stolen = tag.getInt("Stolen");
        destination = tag.contains("Destination") ? BlockPos.of(tag.getLong("Destination")) : null;
        if (!tag.contains("Health")) {
            setKind(kind);
            resident = true;
        } else {
            entityData.set(KIND, kind.ordinal());
            resident = tag.getBoolean("Resident");
        }
        wanderer = tag.getBoolean("Wanderer");
        if (tag.contains("Home")) home = NbtUtils.readBlockPos(tag.getCompound("Home"));
        // tersimpan saat di udara: lanjutkan dengan mendarat
        if (tag.contains("Takeoff")) {
            takeoff = Vec3.atBottomCenterOf(NbtUtils.readBlockPos(tag.getCompound("Takeoff")));
            entityData.set(AIRBORNE, true);
            setNoGravity(true);
        }
        if (tag.contains("Offers")) {
            offers = new MerchantOffers(tag.getCompound("Offers"));
            restockDay = tag.getLong("RestockDay");
        }
    }
}

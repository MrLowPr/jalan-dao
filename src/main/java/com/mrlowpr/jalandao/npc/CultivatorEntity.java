package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.ModSounds;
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
                return fights() && castTicks == 0 && !isAirborne() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return fights() && castTicks == 0 && !isAirborne() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7) {
            @Override
            public boolean canUse() {
                // berhenti kalau ada yang mendekat, supaya mudah diajak bicara
                return !isAirborne() && level().getNearestPlayer(CultivatorEntity.this, 4) == null && super.canUse();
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
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return kind().hostile() && super.canUse();
            }
        });
        // kultivator baik ikut menghalau monster di dekatnya
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                target -> !(target instanceof Creeper) && !(target instanceof BossEntity)) {
            @Override
            public boolean canUse() {
                return fights() && !kind().hostile() && duelist == null && super.canUse();
            }
        });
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
            // radius -1 berarti bebas, dipakai saat sedang bertarung
            restrictTo(home, getTarget() == null ? 5 : -1);
        }
        if (duelist != null) tickDuel();
        if (tickCount % 100 == 0 && getTarget() == null && getHealth() < getMaxHealth()) heal(getMaxHealth() * 0.1f);
        updateCast();
        updateFlight();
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
            boolean patrol = airCooldown == 0 && target == null && level().getNearestPlayer(this, 8) == null
                    && random.nextInt(200) == 0 && level().canSeeSky(blockPosition().above(2));
            if (forced || patrol || wantsToFight(target)) takeOff(patrol ? 200 : 100);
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
        if (kind().hostile() && source.getEntity() instanceof ServerPlayer player) NpcInteraction.slainHostile(player, this);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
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
        if (!tag.contains("Health")) setKind(kind);
        else entityData.set(KIND, kind.ordinal());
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

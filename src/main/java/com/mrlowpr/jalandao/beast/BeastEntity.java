package com.mrlowpr.jalandao.beast;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Satu kelas untuk semua monster; perbedaannya ada di BeastKind. Semua keputusan di server. */
public class BeastEntity extends Monster {
    private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(BeastEntity.class, EntityDataSerializers.BOOLEAN);
    private static final float MAX_HIT_FRACTION = 0.2f;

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
        this.bar = kind.tier == BeastKind.Tier.COMMON ? null
                : new ServerBossEvent(Component.translatable("entity.jalandao." + kind.id), barColor(kind), BossEvent.BossBarOverlay.PROGRESS);
        this.xpReward = switch (kind.tier) { case COMMON -> 8; case RULER -> 60; default -> 200; };
        if (level != null && !level.isClientSide) addGoals();
    }

    private static BossEvent.BossBarColor barColor(BeastKind kind) {
        return switch (kind.tier) {
            case LEGEND -> BossEvent.BossBarColor.YELLOW;
            case FIEND -> BossEvent.BossBarColor.PURPLE;
            default -> BossEvent.BossBarColor.RED;
        };
    }

    private void addGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        if (!kind.flies) goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // Qilin adalah binatang suci: hanya melawan bila diserang
        if (kind != BeastKind.QILIN) targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder attributes(BeastKind kind) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, kind.health)
                .add(Attributes.ATTACK_DAMAGE, kind.damage)
                .add(Attributes.MOVEMENT_SPEED, kind.speed)
                .add(Attributes.FOLLOW_RANGE, kind.tier == BeastKind.Tier.COMMON ? 24 : 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, kind.tier == BeastKind.Tier.COMMON ? 0.1 : 0.8);
    }

    public BeastKind kind() {
        return kind;
    }

    public boolean isCasting() {
        return entityData.get(CASTING);
    }

    /** Melindungi diri selama beberapa tick (jurus tempurung). */
    void shield(int ticks) {
        shield = ticks;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CASTING, false);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (bar != null) bar.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0, 1));
        if (shield > 0) shield--;
        if (bite > 0) bite--;
        if (pause > 0) pause--;
        for (int i = 0; i < cooldowns.length; i++) if (cooldowns[i] > 0) cooldowns[i]--;
        LivingEntity target = getTarget();
        if (kind.flies) fly(target);
        if (casting != null) {
            ServerLevel level = (ServerLevel) level();
            if (--castTicks > 0) {
                if (castTicks % 4 == 0) BeastSkills.warn(level, this, casting);
                return;
            }
            BeastSkills.strike(level, this, casting, target);
            casting = null;
            entityData.set(CASTING, false);
            pause = kind.tier == BeastKind.Tier.COMMON ? 40 : 20;
        } else if (target != null && target.isAlive() && pause == 0) {
            choose(target);
        }
    }

    private void choose(LivingEntity target) {
        double distance = distanceTo(target);
        List<Integer> ready = new ArrayList<>();
        for (int i = 0; i < kind.skills.length; i++) {
            Skill skill = kind.skills[i];
            if (cooldowns[i] > 0 || distance > skill.range + getBbWidth() / 2) continue;
            if (skill == Skill.BLESSING && getHealth() > getMaxHealth() * 0.6f) continue;
            if (skill == Skill.SHELL && getHealth() > getMaxHealth() * 0.7f) continue;
            if (!hasLineOfSight(target)) continue;
            ready.add(i);
        }
        if (ready.isEmpty()) return;
        int pick = ready.get(random.nextInt(ready.size()));
        casting = kind.skills[pick];
        cooldowns[pick] = casting.cooldown;
        castTicks = casting.windup;
        entityData.set(CASTING, true);
    }

    /** Terbang melayang di atas sasaran dan sesekali menyambar. Tanpa sasaran, turun ke tanah. */
    private void fly(@Nullable LivingEntity target) {
        if (target == null || !target.isAlive()) {
            setNoGravity(false);
            Vec3 motion = getDeltaMovement();
            if (motion.y < -0.15) setDeltaMovement(motion.x, -0.15, motion.z);
            return;
        }
        setNoGravity(true);
        getNavigation().stop();
        boolean swoop = tickCount % 90 > 60;
        Vec3 goal = target.position().add(0, swoop ? 0.2 : 5, 0);
        Vec3 to = goal.subtract(position());
        if (!swoop && to.horizontalDistance() < 6) to = new Vec3(-to.z * 0.3, to.y, to.x * 0.3);
        Vec3 wanted = to.lengthSqr() < 1 ? Vec3.ZERO : to.normalize().scale(kind.speed * (swoop ? 1.8 : 1.1));
        setDeltaMovement(getDeltaMovement().scale(0.85).add(wanted.scale(0.15)));
        float yaw = (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        if (bite == 0 && getBoundingBox().inflate(1).intersects(target.getBoundingBox())) {
            doHurtTarget(target);
            bite = 25;
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!super.doHurtTarget(target)) return false;
        if (target instanceof LivingEntity living) {
            switch (kind.onHit) {
                case POISON -> living.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this);
                case WITHER -> living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80), this);
                case FROST -> {
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
                    living.setTicksFrozen(living.getTicksRequiredToFreeze() + 60);
                }
                case FIRE -> living.setSecondsOnFire(5);
                case NONE -> {}
            }
        }
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (kind.tier != BeastKind.Tier.COMMON) amount = Math.min(amount, getMaxHealth() * MAX_HIT_FRACTION);
            if (shield > 0) amount *= 0.25f;
            if (kind == BeastKind.FENGHUANG && !reborn && amount >= getHealth() && level() instanceof ServerLevel level) {
                // lahir kembali dari abu, sekali saja
                reborn = true;
                setHealth(getMaxHealth() * 0.5f);
                level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1, getZ(), 120, 1.5, 1.5, 1.5, 0.15);
                playSound(SoundEvents.TOTEM_USE, 2, 1);
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return !kind.flies && super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return kind == BeastKind.JIALONG || kind == BeastKind.XUANWU || kind == BeastKind.ZHENLONG;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (bar != null) bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (bar != null) bar.removePlayer(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Reborn", reborn);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        reborn = tag.getBoolean("Reborn");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (kind) {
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

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return kind.tier == BeastKind.Tier.COMMON ? 160 : 300;
    }
}

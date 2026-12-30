package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.CultivationData;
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
import net.minecraft.world.BossEvent;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Dasar semua bos: bar nyawa, tiga fase, jurus dengan tanda peringatan, tekanan ranah,
 * batas arena, dan pembagian hadiah.
 */
public abstract class BossEntity extends Monster {
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(BossEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(BossEntity.class, EntityDataSerializers.BOOLEAN);
    private static final UUID PLAYER_SCALING = UUID.fromString("5b0f4c1e-0a51-4c53-9d55-6a1f0f1c0b01");
    private static final DustParticleOptions DANGER = new DustParticleOptions(new Vector3f(1f, 0.12f, 0.08f), 1.6f);
    private static final int ARENA = 24;
    private static final int ABANDON_SECONDS = 30;
    public static final float MAX_HIT_FRACTION = 0.15f;

    /** Satu jurus: warn diulang selama ancang-ancang, strike dijalankan sekali di akhir. */
    protected record Cast(String name, int windup, Runnable warn, Runnable strike) {}

    private final BossKind kind;
    private final ServerBossEvent bar;
    private final Set<UUID> participants = new HashSet<>();
    private final Set<UUID> suppressed = new HashSet<>();
    private BlockPos home;
    private BlockPos seal;
    private Cast cast;
    private int castTicks;
    private int castCooldown = 60;
    private int shield;
    private int lonely;
    private int idle;

    protected BossEntity(EntityType<? extends Monster> type, Level level, BossKind kind) {
        super(type, level);
        this.kind = kind;
        this.bar = new ServerBossEvent(getDisplayName(), kind.barColor, BossEvent.BossBarOverlay.NOTCHED_10);
        this.xpReward = kind.xp;
        setPersistenceRequired();
    }

    public BossKind kind() {
        return kind;
    }

    public int getPhase() {
        return entityData.get(PHASE);
    }

    public boolean isCasting() {
        return entityData.get(CASTING);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PHASE, 1);
        entityData.define(CASTING, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true) {
            @Override
            public boolean canUse() {
                return cast == null && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return cast == null && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    /** Dipanggil saat bos dibangkitkan lewat segel, jimat, atau perintah. */
    public void awaken(BlockPos home, @Nullable BlockPos seal, int players) {
        this.home = home.immutable();
        this.seal = seal == null ? null : seal.immutable();
        AttributeInstance health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null && players > 1) {
            health.addPermanentModifier(new AttributeModifier(PLAYER_SCALING, "jalandao_players",
                    0.5 * (players - 1), AttributeModifier.Operation.MULTIPLY_BASE));
        }
        setHealth(getMaxHealth());
    }

    // ---------- tick ----------

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (home == null) home = blockPosition();
        if (shield > 0) shield--;
        updatePhase();
        bar.setProgress(getHealth() / getMaxHealth());
        if (tickCount % 20 == 0) guardArena();
        if (!isRemoved()) updateCast();
    }

    private void updatePhase() {
        float left = getHealth() / getMaxHealth();
        int wanted = left <= 1f / 3 ? 3 : left <= 2f / 3 ? 2 : 1;
        if (wanted <= getPhase()) return;
        entityData.set(PHASE, wanted);
        shield = 40;
        stopCast();
        castCooldown = 40;
        burst(ParticleTypes.EXPLOSION, position().add(0, 1, 0), 6, 1.2);
        playSound(SoundEvents.RAVAGER_ROAR, 1.5f, wanted == 3 ? 0.7f : 1f);
        announce(Component.translatable("message.jalandao.boss.phase", getDisplayName(),
                Component.translatable("boss.jalandao." + kind.id + ".phase" + wanted)).withStyle(ChatFormatting.LIGHT_PURPLE));
        onPhase(wanted);
    }

    /** Menahan bos di arenanya dan membubarkannya kalau ditinggalkan. */
    private void guardArena() {
        if (distanceToSqr(Vec3.atBottomCenterOf(home)) > ARENA * ARENA) {
            teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
            getNavigation().stop();
        }
        boolean someone = !level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(40),
                p -> p.isAlive() && !p.isSpectator()).isEmpty();
        lonely = someone ? 0 : lonely + 1;
        if (lonely >= ABANDON_SECONDS) {
            releaseSeal();
            discard();
            return;
        }
        idle = getTarget() == null ? idle + 1 : 0;
        if (idle > 10 && getHealth() < getMaxHealth()) {
            heal(getMaxHealth() * 0.02f);
            if (getHealth() >= getMaxHealth()) {
                entityData.set(PHASE, 1);
                participants.clear();
                removeAllEffects();
            }
        }
    }

    private void updateCast() {
        if (cast != null) {
            getNavigation().stop();
            if (castTicks % 4 == 0) cast.warn().run();
            if (--castTicks <= 0) {
                Cast done = cast;
                stopCast();
                done.strike().run();
                castCooldown = 120 - getPhase() * 20;
            }
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || --castCooldown > 0) return;
        Cast next = chooseCast(target);
        if (next == null) {
            castCooldown = 20;
            return;
        }
        cast = next;
        castTicks = next.windup();
        entityData.set(CASTING, true);
        getLookControl().setLookAt(target, 60f, 60f);
        for (Player p : victims(getBoundingBox().inflate(24))) {
            p.displayClientMessage(Component.translatable("boss.jalandao.skill." + next.name()).withStyle(ChatFormatting.RED), true);
        }
    }

    private void stopCast() {
        cast = null;
        entityData.set(CASTING, false);
    }

    @Nullable
    protected abstract Cast chooseCast(LivingEntity target);

    protected void onPhase(int phase) {}

    protected void speedUp() {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MobEffectInstance.INFINITE_DURATION, 0));
    }

    // ---------- alat bantu jurus ----------

    protected float power() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    protected ServerLevel serverLevel() {
        return (ServerLevel) level();
    }

    protected List<Player> victims(AABB box) {
        return level().getEntitiesOfClass(Player.class, box, p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
    }

    protected void strikeCircle(Vec3 center, double radius, float damage, Consumer<Player> after) {
        for (Player p : victims(new AABB(center, center).inflate(radius + 1, 3, radius + 1))) {
            double dx = p.getX() - center.x;
            double dz = p.getZ() - center.z;
            if (Math.sqrt(dx * dx + dz * dz) > radius + 0.3) continue;
            if (p.hurt(damageSources().mobAttack(this), damage)) after.accept(p);
        }
    }

    protected void strikeLine(Vec3 from, Vec3 to, double width, float damage) {
        Vec3 a = from.add(0, 1, 0);
        Vec3 b = level().clip(new ClipContext(a, to.add(0, 1, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
        for (Player p : victims(new AABB(a, b).inflate(width + 1))) {
            if (p.getBoundingBox().inflate(width).clip(a, b).isPresent() || p.getBoundingBox().inflate(width).contains(a)) {
                p.hurt(damageSources().mobAttack(this), damage);
            }
        }
    }

    protected void warnCircle(Vec3 center, double radius) {
        int points = (int) (radius * 10) + 8;
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2 / points;
            serverLevel().sendParticles(DANGER, center.x + Math.cos(a) * radius, center.y + 0.2,
                    center.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    protected void warnLine(Vec3 from, Vec3 to) {
        Vec3 step = to.subtract(from);
        int points = (int) (step.length() * 2) + 1;
        for (int i = 0; i <= points; i++) {
            Vec3 p = from.add(step.scale((double) i / points));
            serverLevel().sendParticles(DANGER, p.x, p.y + 0.2, p.z, 1, 0, 0, 0, 0);
        }
    }

    protected void burst(ParticleOptions particle, Vec3 at, int count, double spread) {
        serverLevel().sendParticles(particle, at.x, at.y, at.z, count, spread, spread * 0.5, spread, 0.02);
    }

    /** Pindah ke titik itu kalau muat; kalau tidak, tetap di tempat. */
    protected boolean blinkTo(Vec3 spot) {
        if (!level().noCollision(this, getBoundingBox().move(spot.subtract(position())))) return false;
        burst(ParticleTypes.POOF, position().add(0, 1, 0), 15, 0.5);
        teleportTo(spot.x, spot.y, spot.z);
        burst(ParticleTypes.POOF, spot.add(0, 1, 0), 15, 0.5);
        return true;
    }

    protected static void launch(Player player, double x, double y, double z) {
        player.setDeltaMovement(x, y, z);
        player.hurtMarked = true;
    }

    protected void announce(Component message) {
        for (Player p : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(48))) {
            p.displayClientMessage(message, false);
        }
    }

    // ---------- diserang dan mati ----------

    /** Pengali damage pemain yang ranahnya di bawah ranah bos. */
    public float suppression(CultivationData data) {
        int gap = kind.realm.ordinal() - data.realm.ordinal();
        return gap <= 0 ? 1f : Math.max(0.25f, 1f - 0.3f * gap);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) return false;
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (shield > 0 || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
                    || source.is(DamageTypes.IN_WALL)) return false;
            if (source.getEntity() instanceof ServerPlayer player) {
                float factor = suppression(CultivationData.get(player));
                amount *= factor;
                if (factor < 1 && suppressed.add(player.getUUID())) {
                    player.displayClientMessage(Component.translatable("message.jalandao.boss.suppressed", getDisplayName())
                            .withStyle(ChatFormatting.DARK_RED), false);
                }
            }
            // tidak ada bos yang tumbang dalam satu-dua pukulan
            amount = Math.min(amount, getMaxHealth() * MAX_HIT_FRACTION);
        }
        // dicatat SEBELUM super.hurt: pukulan terakhir memanggil die() dari dalamnya
        if (source.getEntity() instanceof ServerPlayer player) participants.add(player.getUUID());
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        boolean first = !dead;
        super.die(source);
        if (!first || !dead || level().isClientSide) return;
        bar.setProgress(0);
        onDefeat();
        boolean rewarded = false;
        for (UUID id : participants) {
            ServerPlayer player = serverLevel().getServer().getPlayerList().getPlayer(id);
            if (player == null || player.level() != level() || player.distanceToSqr(this) > 64 * 64) continue;
            BossRewards.grant(player, kind);
            rewarded = true;
        }
        if (rewarded) {
            serverLevel().getServer().getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.jalandao.boss.slain", getDisplayName()).withStyle(ChatFormatting.GOLD), false);
        }
    }

    protected void onDefeat() {}

    private void releaseSeal() {
        if (seal == null || !level().isLoaded(seal)) return;
        var state = level().getBlockState(seal);
        if (state.getBlock() instanceof BossSealBlock && state.getValue(BossSealBlock.DORMANT)) {
            level().setBlock(seal, state.setValue(BossSealBlock.DORMANT, false), 3);
        }
    }

    // ---------- sifat ----------

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect() == MobEffects.MOVEMENT_SLOWDOWN && effect.getAmplifier() > 1) return false;
        return super.canBeAffected(effect);
    }

    // ---------- bar nyawa dan simpan ----------

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", getPhase());
        if (home != null) tag.put("Home", NbtUtils.writeBlockPos(home));
        if (seal != null) tag.put("Seal", NbtUtils.writeBlockPos(seal));
        ListTag list = new ListTag();
        for (UUID id : participants) list.add(NbtUtils.createUUID(id));
        tag.put("Participants", list);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PHASE, Math.max(1, tag.getInt("Phase")));
        if (tag.contains("Home")) home = NbtUtils.readBlockPos(tag.getCompound("Home"));
        if (tag.contains("Seal")) seal = NbtUtils.readBlockPos(tag.getCompound("Seal"));
        for (Tag id : tag.getList("Participants", Tag.TAG_INT_ARRAY)) participants.add(NbtUtils.loadUUID(id));
        bar.setName(getDisplayName());
    }
}

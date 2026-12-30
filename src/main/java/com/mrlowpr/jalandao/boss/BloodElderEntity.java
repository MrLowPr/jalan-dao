package com.mrlowpr.jalandao.boss;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Penatua Iblis Darah: sesepuh sekte yang jatuh ke jalan iblis. */
public class BloodElderEntity extends BossEntity {
    public BloodElderEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.DEMON);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 600)
                .add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ARMOR, 12)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected Cast chooseCast(LivingEntity target) {
        int choice = random.nextInt(getPhase() + 1);
        if (distanceTo(target) > 9 && choice < 2) choice = 0;
        return switch (choice) {
            case 1 -> slam();
            case 2 -> bloodDrain();
            case 3 -> demonThunder();
            default -> bloodPalm(target);
        };
    }

    private Cast bloodPalm(LivingEntity target) {
        Vec3 from = position();
        Vec3 flat = target.position().subtract(from).multiply(1, 0, 1);
        Vec3 dir = flat.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : flat.normalize();
        double range = 10;
        return new Cast("blood_palm", 22, () -> {
            warnLine(from, from.add(dir.yRot(0.6f).scale(range)));
            warnLine(from, from.add(dir.yRot(-0.6f).scale(range)));
            for (float a = -0.6f; a <= 0.6f; a += 0.1f) burst(ParticleTypes.DAMAGE_INDICATOR, from.add(dir.yRot(a).scale(range)), 1, 0);
        }, () -> {
            playSound(SoundEvents.BLAZE_SHOOT, 1.5f, 0.5f);
            for (int i = 2; i <= 9; i++) burst(ParticleTypes.CRIMSON_SPORE, from.add(dir.scale(i)).add(0, 1, 0), 20, i * 0.12);
            for (Player p : victims(getBoundingBox().inflate(range))) {
                Vec3 to = p.position().subtract(from);
                if (to.length() > range || (to.length() > 1.5 && to.multiply(1, 0, 1).normalize().dot(dir) < Math.cos(0.65))) continue;
                if (!hasLineOfSight(p)) continue;
                if (p.hurt(damageSources().mobAttack(this), power() * 1.2f)) {
                    p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                }
            }
        });
    }

    private Cast slam() {
        Vec3 center = position();
        return new Cast("slam", 24, () -> warnCircle(center, 6), () -> {
            playSound(SoundEvents.GENERIC_EXPLODE, 1.5f, 0.8f);
            burst(ParticleTypes.EXPLOSION, center.add(0, 0.5, 0), 14, 3);
            strikeCircle(center, 6, power() * 1.3f, p -> launch(p, 0, 0.9, 0));
        });
    }

    private Cast bloodDrain() {
        Vec3 center = position();
        return new Cast("blood_drain", 40, () -> {
            warnCircle(center, 9);
            burst(ParticleTypes.DAMAGE_INDICATOR, center.add(0, 2.5, 0), 6, 0.8);
        }, () -> {
            playSound(SoundEvents.EVOKER_CAST_SPELL, 2f, 0.6f);
            for (Player p : victims(getBoundingBox().inflate(9))) {
                if (p.distanceToSqr(center) > 81 || !hasLineOfSight(p)) continue;
                if (p.hurt(damageSources().indirectMagic(this, this), power() * 0.8f)) {
                    heal(getMaxHealth() * 0.03f);
                    burst(ParticleTypes.DAMAGE_INDICATOR, p.position().add(0, 1, 0), 20, 0.5);
                }
            }
        });
    }

    private Cast demonThunder() {
        List<Vec3> marks = new ArrayList<>();
        for (Player p : victims(getBoundingBox().inflate(24))) {
            marks.add(p.position());
            for (int i = 0; i < 2; i++) {
                marks.add(p.position().add(random.nextInt(11) - 5, 0, random.nextInt(11) - 5));
            }
        }
        if (marks.isEmpty()) return null;
        return new Cast("demon_thunder", 30, () -> marks.forEach(m -> warnCircle(m, 2)), () -> {
            for (Vec3 m : marks) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level());
                if (bolt != null) {
                    bolt.moveTo(m);
                    bolt.setVisualOnly(true);
                    level().addFreshEntity(bolt);
                }
                strikeCircle(m, 2, power() * 1.6f, p -> {});
            }
        });
    }

    @Override
    protected void onPhase(int phase) {
        if (phase == 3) speedUp();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
}

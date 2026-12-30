package com.mrlowpr.jalandao.boss;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Harimau Giok: penjaga urat spirit di altar. */
public class JadeTigerEntity extends BossEntity {
    public JadeTigerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.TIGER);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 180)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ARMOR, 6)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected Cast chooseCast(LivingEntity target) {
        int choice = random.nextInt(getPhase());
        if (distanceTo(target) > 6) choice = choice == 2 ? 2 : 0;
        return switch (choice) {
            case 1 -> roar();
            case 2 -> spikes();
            default -> pounce(target);
        };
    }

    private Cast pounce(LivingEntity target) {
        Vec3 from = position();
        Vec3 to = target.position();
        return new Cast("pounce", 20, () -> {
            warnLine(from, to);
            warnCircle(to, 2.8);
        }, () -> {
            blinkTo(to);
            strikeCircle(to, 2.8, power() * 1.4f, p -> {});
            burst(ParticleTypes.SWEEP_ATTACK, to.add(0, 0.5, 0), 12, 1.2);
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.6f);
        });
    }

    private Cast roar() {
        Vec3 center = position();
        return new Cast("roar", 26, () -> warnCircle(center, 7), () -> {
            playSound(SoundEvents.RAVAGER_ROAR, 2f, 1.2f);
            burst(ParticleTypes.CLOUD, center.add(0, 1, 0), 80, 3.5);
            strikeCircle(center, 7, power() * 0.8f, p -> {
                Vec3 away = p.position().subtract(center).normalize();
                launch(p, away.x * 1.4, 0.45, away.z * 1.4);
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            });
        });
    }

    private Cast spikes() {
        List<Vec3> marks = victims(getBoundingBox().inflate(20)).stream().map(Player::position).toList();
        if (marks.isEmpty()) return roar();
        return new Cast("spikes", 24, () -> marks.forEach(m -> warnCircle(m, 2)), () -> {
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2f, 0.5f);
            for (Vec3 m : marks) {
                for (int i = 0; i < 8; i++) burst(ParticleTypes.HAPPY_VILLAGER, m.add(0, i * 0.3, 0), 6, 0.6);
                strikeCircle(m, 2, power() * 1.5f, p -> launch(p, 0, 0.8, 0));
            }
        });
    }

    @Override
    protected void onPhase(int phase) {
        if (phase == 3) speedUp();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}

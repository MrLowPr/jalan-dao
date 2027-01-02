package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Arwah Kultivator Kuno: penghuni makam yang belum rela. */
public class TombRemnantEntity extends BossEntity {
    
    public static final String SERVANT = "jalandao_servant";

    public TombRemnantEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.REMNANT);
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModContent.SOUL_SWORD.get()));
        setDropChance(EquipmentSlot.MAINHAND, 0f);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 320)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected Cast chooseCast(LivingEntity target) {
        if (distanceTo(target) > 7 && random.nextBoolean()) return shadowStep(target);
        int choice = random.nextInt(getPhase() + 1);
        return switch (choice) {
            case 1 -> shadowStep(target);
            case 2 -> servants().size() < 3 ? callServants() : swordSlash(target);
            case 3 -> swordRain();
            default -> swordSlash(target);
        };
    }

    private Cast swordSlash(LivingEntity target) {
        Vec3 from = position();
        Vec3 flat = target.position().subtract(from).multiply(1, 0, 1);
        Vec3 dir = flat.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : flat.normalize();
        Vec3 to = from.add(dir.scale(14));
        return new Cast("sword_slash", 20, () -> warnLine(from, to), () -> {
            for (int i = 1; i <= 12; i++) burst(ParticleTypes.SWEEP_ATTACK, from.add(dir.scale(i)).add(0, 1, 0), 2, 0.3);
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.8f);
            strikeLine(from, to, 1.1, 10 + power());
        });
    }

    private Cast shadowStep(LivingEntity target) {
        Vec3 look = target.getLookAngle().multiply(1, 0, 1).normalize();
        Vec3 spot = target.position().subtract(look.scale(1.8));
        return new Cast("shadow_step", 14, () -> warnCircle(spot, 1.6), () -> {
            blinkTo(spot);
            playSound(SoundEvents.ENDERMAN_TELEPORT, 1f, 0.7f);
            strikeCircle(position(), 2.8, power(), p -> {});
        });
    }

    private List<Skeleton> servants() {
        return level().getEntitiesOfClass(Skeleton.class, getBoundingBox().inflate(20),
                s -> s.isAlive() && s.getTags().contains(SERVANT));
    }

    private Cast callServants() {
        List<Vec3> spots = List.of(position().add(2, 0, 0), position().add(-2, 0, 0));
        return new Cast("servants", 30, () -> spots.forEach(s -> burst(ParticleTypes.SOUL, s.add(0, 0.5, 0), 8, 0.4)), () -> {
            for (Vec3 spot : spots) {
                Skeleton servant = EntityType.SKELETON.create(level());
                if (servant == null) continue;
                servant.moveTo(spot.x, spot.y, spot.z, getYRot(), 0);
                if (!level().noCollision(servant)) servant.moveTo(getX(), getY(), getZ(), getYRot(), 0);
                servant.addTag(SERVANT);
                servant.setCustomName(Component.translatable("entity.jalandao.tomb_servant"));
                servant.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
                servant.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
                servant.setDropChance(EquipmentSlot.MAINHAND, 0f);
                servant.setDropChance(EquipmentSlot.HEAD, 0f);
                servant.setTarget(getTarget());
                level().addFreshEntity(servant);
            }
            playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.5f, 0.6f);
        });
    }

    private Cast swordRain() {
        List<Vec3> marks = new ArrayList<>();
        for (Player p : victims(getBoundingBox().inflate(20))) {
            marks.add(p.position());
            for (int i = 0; i < 4; i++) {
                marks.add(p.position().add(random.nextInt(9) - 4, 0, random.nextInt(9) - 4));
            }
        }
        if (marks.isEmpty()) return null;
        return new Cast("sword_rain", 30, () -> marks.forEach(m -> warnCircle(m, 1.6)), () -> {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 1.4f);
            for (Vec3 m : marks) {
                for (int i = 0; i < 10; i++) burst(ParticleTypes.END_ROD, m.add(0, i * 0.4, 0), 2, 0.1);
                strikeCircle(m, 1.6, 9 + power(), p -> {});
            }
        });
    }

    @Override
    protected void onDefeat() {
        servants().forEach(s -> s.kill());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }
}

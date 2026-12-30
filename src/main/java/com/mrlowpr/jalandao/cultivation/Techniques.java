package com.mrlowpr.jalandao.cultivation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Efek semua teknik. */
public final class Techniques {
    private static final Map<UUID, Map<Technique, Long>> COOLDOWNS = new HashMap<>();

    private Techniques() {}

    public static void cycle(ServerPlayer player) {
        CultivationData data = CultivationData.get(player);
        List<Technique> list = data.techniques();
        if (list.isEmpty()) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.no_technique");
            return;
        }
        data.technique = Math.floorMod(data.technique + 1, list.size());
        player.displayClientMessage(Component.translatable(data.selectedTechnique().key()).withStyle(ChatFormatting.AQUA), true);
        Cultivation.commit(player, data);
    }

    public static void cast(ServerPlayer player) {
        CultivationData data = CultivationData.get(player);
        Technique technique = data.selectedTechnique();
        if (technique == null) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.no_technique");
            return;
        }
        long now = player.level().getGameTime();
        Map<Technique, Long> cooldowns = COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new HashMap<>());
        long readyAt = cooldowns.getOrDefault(technique, 0L);
        // selisih yang terlalu besar berarti sisa dari dunia lain
        if (now < readyAt && readyAt - now <= technique.cooldown) {
            player.displayClientMessage(Component.translatable("message.jalandao.cooldown", (readyAt - now) / 20 + 1), true);
            return;
        }
        boolean free = player.getAbilities().instabuild;
        if (!free && data.qi < technique.cost) {
            player.displayClientMessage(Component.translatable("message.jalandao.no_qi").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!free) data.addQi(-technique.cost);
        cooldowns.put(technique, now + technique.cooldown);
        perform(player, data, technique);
        Cultivation.commit(player, data);
    }

    /** Jurus yang melekat pada pusaka hasil mengalahkan bos. */
    public enum Artifact {
        CLAW(20, 100), SOUL(30, 60), PEARL(60, 200);

        public final int cost;
        public final int cooldown;

        Artifact(int cost, int cooldown) {
            this.cost = cost;
            this.cooldown = cooldown;
        }
    }

    public static boolean useArtifact(ServerPlayer player, Artifact artifact) {
        CultivationData data = CultivationData.get(player);
        boolean free = player.getAbilities().instabuild;
        if (!free && data.qi < artifact.cost) {
            player.displayClientMessage(Component.translatable("message.jalandao.no_qi").withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!free) data.addQi(-artifact.cost);
        ServerLevel level = (ServerLevel) player.level();
        float power = (float) (4 + data.realm.power(data.stage) * 4);
        switch (artifact) {
            case CLAW -> {
                Vec3 look = player.getLookAngle();
                beam(player, 7, 1.2, ParticleTypes.SWEEP_ATTACK, target -> hit(player, target, power + 3));
                player.setDeltaMovement(look.x * 1.6, Math.max(0.2, look.y), look.z * 1.6);
                player.hurtMarked = true;
                player.fallDistance = 0;
                Cultivation.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.4f);
            }
            case SOUL -> {
                beam(player, 16, 0.8, ParticleTypes.SOUL_FIRE_FLAME, target -> hit(player, target, power * 1.3f + 4));
                Cultivation.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f);
            }
            case PEARL -> {
                float healed = 0;
                for (LivingEntity target : around(player, 6)) {
                    hit(player, target, power);
                    healed += power * 0.3f;
                    level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(), 12, 0.3, 0.4, 0.3, 0.1);
                }
                if (healed > 0) player.heal(Math.min(healed, player.getMaxHealth() * 0.4f));
                ring(level, player, 4, ParticleTypes.CRIMSON_SPORE);
                Cultivation.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5f);
            }
        }
        Cultivation.commit(player, data);
        return true;
    }

    private static void perform(ServerPlayer player, CultivationData data, Technique technique) {
        ServerLevel level = (ServerLevel) player.level();
        float power = (float) (4 + data.realm.power(data.stage) * 4);
        switch (technique) {
            case SWORD_QI -> {
                beam(player, 14, 0.9, ParticleTypes.SWEEP_ATTACK, target -> hit(player, target, power + 2));
                Cultivation.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f);
            }
            case WIND_STEP -> {
                Vec3 look = player.getLookAngle();
                player.setDeltaMovement(look.x * 2.2, Math.max(0.25, look.y * 1.2), look.z * 2.2);
                player.hurtMarked = true;
                player.fallDistance = 0;
                level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 30, 0.3, 0.3, 0.3, 0.05);
                Cultivation.sound(player, SoundEvents.PHANTOM_FLAP, 1.5f);
            }
            case GOLD_NEEDLES -> {
                for (LivingEntity target : cone(player, 12, 0.85)) {
                    hit(player, target, power + 1);
                    level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(), 25, 0.2, 0.4, 0.2, 0.3);
                }
                Cultivation.sound(player, SoundEvents.ARROW_SHOOT, 1.6f);
            }
            case LIFE_SPRING -> {
                player.heal(player.getMaxHealth() * 0.3f);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1, player.getZ(), 30, 0.5, 0.8, 0.5, 0);
                Cultivation.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1f);
            }
            case TIDE_WAVE -> {
                for (LivingEntity target : around(player, 6)) {
                    hit(player, target, power * 0.6f);
                    target.knockback(1.6, player.getX() - target.getX(), player.getZ() - target.getZ());
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), player);
                }
                player.clearFire();
                ring(level, player, 4, ParticleTypes.SPLASH);
                Cultivation.sound(player, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1f);
            }
            case FLAME_PALM -> {
                Vec3 look = player.getLookAngle();
                for (double d = 1; d <= 7; d += 0.5) {
                    Vec3 p = player.getEyePosition().add(look.scale(d));
                    level.sendParticles(ParticleTypes.FLAME, p.x, p.y - 0.3, p.z, 8, d * 0.08, d * 0.08, d * 0.08, 0.01);
                }
                for (LivingEntity target : cone(player, 7, 0.75)) {
                    target.setSecondsOnFire(5);
                    hit(player, target, power + 2);
                }
                Cultivation.sound(player, SoundEvents.BLAZE_SHOOT, 0.8f);
            }
            case EARTH_SHIELD -> {
                int amplifier = Math.max(0, data.realm.ordinal() - 1);
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, amplifier + 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1));
                ring(level, player, 1.2, ParticleTypes.CRIT);
                Cultivation.sound(player, SoundEvents.ANVIL_PLACE, 0.5f);
            }
            case HEAVEN_THUNDER -> {
                HitResult hitResult = player.pick(32, 1f, false);
                Vec3 at = hitResult.getLocation();
                beam(player, player.getEyePosition().distanceTo(at), 0.6, ParticleTypes.ELECTRIC_SPARK, target -> {});
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(at);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(3), e -> isEnemy(player, e))) {
                    hit(player, target, power * 1.8f);
                }
            }
            case FROST_DOMAIN -> {
                for (LivingEntity target : around(player, 7)) {
                    hit(player, target, power * 0.8f);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 4), player);
                    target.setTicksFrozen(target.getTicksRequiredToFreeze() + 140);
                }
                ring(level, player, 5, ParticleTypes.SNOWFLAKE);
                Cultivation.sound(player, SoundEvents.GLASS_BREAK, 0.7f);
            }
        }
    }

    /** Teman se-tim, peliharaan sendiri, dan pemain saat PvP mati tidak kena. */
    private static boolean isEnemy(ServerPlayer player, LivingEntity target) {
        if (target == player || !target.isAlive() || target.isAlliedTo(player)) return false;
        if (target instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID())) return false;
        return !(target instanceof net.minecraft.world.entity.player.Player other) || player.canHarmPlayer(other);
    }

    private static void hit(ServerPlayer player, LivingEntity target, float amount) {
        target.hurt(player.damageSources().indirectMagic(player, player), amount);
    }

    private static List<LivingEntity> around(ServerPlayer player, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), e -> isEnemy(player, e));
    }

    private static List<LivingEntity> cone(ServerPlayer player, double range, double minDot) {
        Vec3 look = player.getLookAngle();
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range), e -> {
            if (!isEnemy(player, e) || !player.hasLineOfSight(e)) return false;
            Vec3 to = e.getBoundingBox().getCenter().subtract(player.getEyePosition());
            return to.length() <= range && to.normalize().dot(look) >= minDot;
        });
    }

    private interface Hit {
        void on(LivingEntity target);
    }

    private static void beam(ServerPlayer player, double range, double width, ParticleOptions particle, Hit onHit) {
        ServerLevel level = (ServerLevel) player.level();
        Vec3 start = player.getEyePosition();
        Vec3 wanted = start.add(player.getLookAngle().scale(range));
        Vec3 end = level.clip(new ClipContext(start, wanted, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        Vec3 step = end.subtract(start);
        int points = (int) (step.length() / 1.2) + 1;
        for (int i = 1; i <= points; i++) {
            Vec3 p = start.add(step.scale((double) i / points));
            level.sendParticles(particle, p.x, p.y - 0.25, p.z, 1, 0, 0, 0, 0);
        }
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(width + 1), e -> isEnemy(player, e))) {
            if (target.getBoundingBox().inflate(width).clip(start, end).isPresent()) onHit.on(target);
        }
    }

    private static void ring(ServerLevel level, ServerPlayer player, double radius, ParticleOptions particle) {
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI * 2 / 48;
            level.sendParticles(particle, player.getX() + Math.cos(a) * radius, player.getY() + 0.4,
                    player.getZ() + Math.sin(a) * radius, 3, 0.1, 0.1, 0.1, 0);
        }
    }
}

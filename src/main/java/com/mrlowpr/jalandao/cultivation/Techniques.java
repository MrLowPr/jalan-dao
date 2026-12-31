package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.npc.CultivatorEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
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

    public static void clearCooldowns() {
        COOLDOWNS.clear();
    }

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
        // Ranah Tertinggi ke atas melampaui batas waktu: jeda jurus tinggal separuh
        cooldowns.put(technique, now + (data.realm.atLeast(Realm.SUPREME) ? technique.cooldown / 2 : technique.cooldown));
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
            case CLOUD_STEP -> {
                dash(player, 2.2, 0.25);
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60));
                level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 30, 0.3, 0.3, 0.3, 0.05);
                Cultivation.sound(player, SoundEvents.PHANTOM_FLAP, 1.5f);
            }
            case TRIGRAM -> {
                for (LivingEntity target : around(player, 7)) {
                    hit(player, target, power);
                    push(player, target, 1.8);
                }
                for (LivingEntity friend : friends(player, 7)) {
                    friend.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
                    friend.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
                }
                ring(level, player, 3, ParticleTypes.END_ROD);
                ring(level, player, 6, ParticleTypes.ENCHANT);
                Cultivation.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f);
            }
            case QI_BARRIER -> {
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(data)));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 0));
                ring(level, player, 1.2, ParticleTypes.END_ROD);
                Cultivation.sound(player, SoundEvents.BEACON_ACTIVATE, 1.4f);
            }
            case SUN_SWORD -> {
                beam(player, 24, 1.6, ParticleTypes.END_ROD, target -> {
                    target.setSecondsOnFire(4);
                    hit(player, target, power * (target.getMobType() == MobType.UNDEAD ? 3f : 2f));
                });
                Cultivation.sound(player, SoundEvents.BEACON_DEACTIVATE, 1.6f);
            }
            case BLOOD_CLAW -> {
                float drained = 0;
                for (LivingEntity target : cone(player, 5, 0.6)) {
                    hit(player, target, power + 1);
                    drained += power * 0.35f;
                    level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(), 10, 0.3, 0.4, 0.3, 0.1);
                }
                if (drained > 0) player.heal(Math.min(drained, player.getMaxHealth() * 0.2f));
                beam(player, 4, 0.5, ParticleTypes.CRIMSON_SPORE, target -> {});
                Cultivation.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5f);
            }
            case SHADOW_STEP -> {
                level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 1, player.getZ(), 30, 0.3, 0.6, 0.3, 0.02);
                LivingEntity prey = cone(player, 16, 0.96).stream()
                        .min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
                Vec3 to = null;
                if (prey != null) {
                    Vec3 behind = Vec3.directionFromRotation(0, prey.getYRot()).scale(-1.6);
                    to = free(player, prey.position().add(behind));
                }
                for (double d = 8; to == null && d >= 2; d -= 1) {
                    to = free(player, player.position().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(d)));
                }
                if (to != null) {
                    player.teleportTo(to.x, to.y, to.z);
                    player.fallDistance = 0;
                }
                Cultivation.sound(player, SoundEvents.ENDERMAN_TELEPORT, 0.7f);
            }
            case CORPSE_MIST -> {
                for (LivingEntity target : around(player, 7)) {
                    hit(player, target, power * 0.5f);
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 1), player);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), player);
                }
                ring(level, player, 3, ParticleTypes.SQUID_INK);
                ring(level, player, 5, ParticleTypes.WARPED_SPORE);
                Cultivation.sound(player, SoundEvents.WITHER_AMBIENT, 1.4f);
            }
            case BLOOD_BODY -> {
                // dibayar dengan darah sendiri, tidak pernah sampai mati
                player.setHealth(Math.max(1f, player.getHealth() - player.getMaxHealth() * 0.2f));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 1));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, player.getX(), player.getY() + 1, player.getZ(), 60, 0.4, 0.8, 0.4, 0);
                Cultivation.sound(player, SoundEvents.RAVAGER_ROAR, 1.4f);
            }
            case SOUL_DEVOUR -> {
                int eaten = 0;
                for (LivingEntity target : around(player, 8)) {
                    hit(player, target, power * 1.4f);
                    eaten++;
                    level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY(0.5), target.getZ(), 15, 0.3, 0.5, 0.3, 0.05);
                }
                if (eaten > 0) {
                    player.heal(Math.min(eaten * power * 0.4f, player.getMaxHealth() * 0.5f));
                    data.addQi(eaten * 15);
                }
                ring(level, player, 6, ParticleTypes.SOUL_FIRE_FLAME);
                Cultivation.sound(player, SoundEvents.WARDEN_SONIC_CHARGE, 1.3f);
            }
            case VENOM_NEEDLE -> {
                beam(player, 18, 0.6, ParticleTypes.CRIT, target -> {
                    hit(player, target, power);
                    target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), player);
                });
                Cultivation.sound(player, SoundEvents.ARROW_SHOOT, 1.8f);
            }
            case EEL_LEAP -> {
                Vec3 look = player.getLookAngle();
                player.setDeltaMovement(look.x * 1.3, 0.95, look.z * 1.3);
                player.hurtMarked = true;
                player.fallDistance = 0;
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100));
                level.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY(), player.getZ(), 40, 0.4, 0.1, 0.4, 0.1);
                Cultivation.sound(player, SoundEvents.FISH_SWIM, 1f);
            }
            case TREASURE_EYE -> {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600));
                int found = revealChests(player, 32);
                for (LivingEntity target : around(player, 24)) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200), player);
                }
                player.displayClientMessage(Component.translatable("message.jalandao.treasure", found), true);
                Cultivation.sound(player, SoundEvents.ENDER_EYE_DEATH, 1.2f);
            }
            case SMOKE_VEIL -> {
                for (LivingEntity target : around(player, 8)) {
                    target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100), player);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), player);
                    if (target instanceof Mob mob) mob.setTarget(null);
                }
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 160));
                level.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1, player.getZ(), 120, 2.5, 1, 2.5, 0.02);
                Cultivation.sound(player, SoundEvents.FIRE_EXTINGUISH, 0.8f);
            }
            case CICADA_SHELL -> {
                level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 1, player.getZ(), 30, 0.3, 0.6, 0.3, 0.05);
                Vec3 back = player.getLookAngle().multiply(1, 0, 1).normalize().scale(-1);
                for (double d = 8; d >= 2; d -= 1) {
                    Vec3 to = free(player, player.position().add(back.scale(d)));
                    if (to != null) {
                        player.teleportTo(to.x, to.y, to.z);
                        break;
                    }
                }
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 3));
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 80));
                player.clearFire();
                Cultivation.sound(player, SoundEvents.CHORUS_FRUIT_TELEPORT, 1.4f);
            }
            case VAJRA_PALM -> {
                for (LivingEntity target : cone(player, 7, 0.7)) {
                    hit(player, target, power);
                    push(player, target, 2.4);
                }
                beam(player, 6, 0.5, ParticleTypes.WAX_ON, target -> {});
                Cultivation.sound(player, SoundEvents.IRON_GOLEM_ATTACK, 0.8f);
            }
            case LOTUS_STEP -> {
                dash(player, 1.4, 0.5);
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, player.getX(), player.getY() + 0.2, player.getZ(), 40, 0.8, 0.2, 0.8, 0);
                Cultivation.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f);
            }
            case LION_ROAR -> {
                for (LivingEntity target : around(player, 8)) {
                    hit(player, target, power * (target.getMobType() == MobType.UNDEAD ? 1.6f : 0.8f));
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5), player);
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1), player);
                }
                level.sendParticles(ParticleTypes.SONIC_BOOM, player.getX(), player.getY() + 1, player.getZ(), 1, 0, 0, 0, 0);
                ring(level, player, 5, ParticleTypes.WAX_ON);
                Cultivation.sound(player, SoundEvents.RAVAGER_ROAR, 0.7f);
            }
            case COMPASSION -> {
                for (LivingEntity friend : friends(player, 8)) {
                    friend.heal(friend.getMaxHealth() * 0.3f);
                    friend.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                    friend.removeEffect(MobEffects.POISON);
                    friend.removeEffect(MobEffects.WITHER);
                    level.sendParticles(ParticleTypes.HEART, friend.getX(), friend.getY() + 2, friend.getZ(), 6, 0.4, 0.3, 0.4, 0);
                }
                Cultivation.sound(player, SoundEvents.BEACON_POWER_SELECT, 1.3f);
            }
            case GOLDEN_BELL -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 3));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(data)));
                for (LivingEntity target : around(player, 4)) push(player, target, 1.5);
                ring(level, player, 1.5, ParticleTypes.WAX_ON);
                Cultivation.sound(player, SoundEvents.BELL_BLOCK, 0.6f);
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
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, shield(data)));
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

    /** Tingkat efek perisai, naik tiap ranah. */
    private static int shield(CultivationData data) {
        return Math.min(9, Math.max(1, data.realm.ordinal()));
    }

    private static void dash(ServerPlayer player, double speed, double lift) {
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * speed, Math.max(lift, look.y * speed * 0.5), look.z * speed);
        player.hurtMarked = true;
        player.fallDistance = 0;
    }

    private static void push(ServerPlayer player, LivingEntity target, double strength) {
        target.knockback(strength, player.getX() - target.getX(), player.getZ() - target.getZ());
        target.hurtMarked = true;
    }

    /** Posisi teleport yang muat untuk badan pemain, atau null. */
    private static Vec3 free(ServerPlayer player, Vec3 at) {
        for (int dy = 0; dy <= 2; dy++) {
            Vec3 to = at.add(0, dy, 0);
            AABB box = player.getBoundingBox().move(to.subtract(player.position()));
            if (player.level().noCollision(player, box) && !player.level().containsAnyLiquid(box)) return to;
        }
        return null;
    }

    /** Diri sendiri, pemain lain, dan kultivator yang tidak bermusuhan. */
    private static List<LivingEntity> friends(ServerPlayer player, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> e.isAlive() && (e instanceof net.minecraft.world.entity.player.Player
                        || e instanceof CultivatorEntity npc && !npc.kind().hostile()));
    }

    /** Menandai peti di sekitar dengan cahaya; hanya terlihat oleh pemakai jurus. */
    private static int revealChests(ServerPlayer player, int radius) {
        ServerLevel level = (ServerLevel) player.level();
        int found = 0;
        BlockPos center = player.blockPosition();
        for (int cx = (center.getX() - radius) >> 4; cx <= (center.getX() + radius) >> 4; cx++) {
            for (int cz = (center.getZ() - radius) >> 4; cz <= (center.getZ() + radius) >> 4; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                for (var entry : level.getChunk(cx, cz).getBlockEntities().entrySet()) {
                    BlockPos pos = entry.getKey();
                    if (!(entry.getValue() instanceof RandomizableContainerBlockEntity) || !pos.closerThan(center, radius)) continue;
                    found++;
                    for (int i = 0; i < 12; i++) {
                        level.sendParticles(player, ParticleTypes.END_ROD, true,
                                pos.getX() + 0.5, pos.getY() + 1 + i * 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
                    }
                }
            }
        }
        return found;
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

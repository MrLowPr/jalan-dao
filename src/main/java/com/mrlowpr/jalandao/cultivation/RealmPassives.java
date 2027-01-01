package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

/** Kemampuan bawaan tiap ranah, jalan, dan tempat lahir. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class RealmPassives {
    private static final String FLIGHT = "jalandaoFlight";

    private RealmPassives() {}

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0 || !player.isAlive() || player.isSpectator()) return;
        CultivationData data = CultivationData.get(player);
        flight(player, data.realm.atLeast(Realm.EMPEROR));
        // Inti Emas hampir tidak butuh makan; Jiwa Baru ke atas lebih lagi
        int every = data.realm.atLeast(Realm.NASCENT) ? 40 : 200;
        if (data.realm.atLeast(Realm.CORE) && player.tickCount % every == 0 && player.getFoodData().needsFood()) {
            player.getFoodData().eat(1, 0.5f);
        }
        if (data.realm.atLeast(Realm.HEAVEN_EARTH) && player.getHealth() < player.getMaxHealth()) {
            player.heal(player.getMaxHealth() * 0.01f);
        }
        if (data.realm.atLeast(Realm.SOVEREIGN) && player.tickCount % 40 == 0) {
            for (Monster monster : player.level().getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(8))) {
                monster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), player);
            }
        }
    }

    /** Terbang tanpa pedang mulai Ranah Kaisar (tekan lompat dua kali). */
    private static void flight(ServerPlayer player, boolean allowed) {
        if (player.isCreative()) return;
        boolean granted = player.getPersistentData().getBoolean(FLIGHT);
        if (allowed && !player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            player.getPersistentData().putBoolean(FLIGHT, true);
            Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.free_flight");
        } else if (!allowed && granted) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.getPersistentData().putBoolean(FLIGHT, false);
        }
    }

    @SubscribeEvent
    public static void effects(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CultivationData data = CultivationData.get(player);
        MobEffect effect = event.getEffectInstance().getEffect();
        boolean immune = data.realm.atLeast(Realm.SAINT) && Set.of(MobEffects.BLINDNESS, MobEffects.DARKNESS,
                MobEffects.CONFUSION, MobEffects.WITHER, MobEffects.POISON).contains(effect)
                || data.origin == Origin.SWAMP && effect == MobEffects.POISON;
        if (immune) event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent
    public static void attack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        CultivationData data = CultivationData.get(player);
        if (CharacterCreation.isProtected(player)) {
            event.setCanceled(true);
        } else if (data.realm.atLeast(Realm.UNITY) && event.getSource().is(DamageTypeTags.IS_FIRE)) {
            // Kesatuan: membalik konsep, api yang membakar justru memulihkan
            player.heal(1);
            player.clearFire();
            event.setCanceled(true);
        } else if (data.origin == Origin.SNOW && event.getSource().is(DamageTypeTags.IS_FREEZING)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CultivationData data = CultivationData.get(player);
            // hanya serangan makhluk; lingkungan dan tribulasi tidak ikut dikurangi
            if (event.getSource().getEntity() != null) event.setAmount(event.getAmount() * data.realm.damageTaken());
            if (data.path == CultivationPath.BUDDHIST) event.setAmount(event.getAmount() * 0.85f);
            if (data.origin == Origin.DESERT && event.getSource().is(DamageTypeTags.IS_FIRE)) {
                event.setAmount(event.getAmount() * 0.5f);
            }
        }
        // Langit Ilahi: makhluk biasa yang dipukul langsung mati
        LivingEntity victim = event.getEntity();
        if (victim instanceof Monster && !(victim instanceof BossEntity) && victim.getMaxHealth() <= 100
                && event.getSource().getDirectEntity() instanceof ServerPlayer attacker
                && CultivationData.get(attacker).realm.atLeast(Realm.HEAVENLY)) {
            event.setAmount(victim.getMaxHealth() * 10);
        }
    }

    /** Yin dan Yang: sebagian luka yang ditimbulkan kembali menjadi nyawa. */
    @SubscribeEvent
    public static void damage(LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getEntity() == player) return;
        if (CultivationData.get(player).realm.atLeast(Realm.YIN_YANG)) {
            player.heal(Math.min(event.getAmount(), event.getEntity().getHealth()) * 0.1f);
        }
    }

    /** Jiwa Baru: jiwa bayi spirit menyelamatkan dari kematian, sekali per hari game. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void rebirth(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        CultivationData data = CultivationData.get(player);
        long now = player.level().getGameTime();
        if (!data.realm.atLeast(Realm.NASCENT) || data.tribulationLeft > 0
                || data.rebirthTime != 0 && now - data.rebirthTime < 24000) return;
        event.setCanceled(true);
        data.rebirthTime = Math.max(1, now);
        data.save(player);
        player.setHealth(player.getMaxHealth() * 0.3f);
        player.clearFire();
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100));
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100));
        player.serverLevel().sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1, player.getZ(), 60, 0.4, 0.8, 0.4, 0.05);
        Cultivation.sound(player, SoundEvents.TOTEM_USE, 1.2f);
        Cultivation.say(player, ChatFormatting.LIGHT_PURPLE, "message.jalandao.rebirth");
    }
}

package com.mrlowpr.jalandao.combat.duel;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.SwordFlight;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.persistence.DuelData;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

public final class DuelManager {
   public static final String TAG_ARENA = "jalandao_arena";
   public static final String TAG_FIGHTER = "jalandao_lawan";
   public static final String TAG_REFEREE = "jalandao_wasit";
   public static final String TAG_AUDIENCE = "jalandao_penonton";
   private static final String RETURN = "jalandaoDuel";
   private static final int OFFER_TICKS = 1200;
   private static final int COUNTDOWN_TICKS = 100;
   private static final int RESULT_TICKS = 80;
   private static final Map<UUID, DuelManager.Offer> OFFERS = new HashMap<>();
   private static final Map<UUID, DuelManager.Match> MATCHES = new HashMap<>();
   private static final Map<UUID, UUID> SPECTATORS = new HashMap<>();

   private DuelManager() {
   }

   public static void clear() {
      OFFERS.clear();
      MATCHES.clear();
      SPECTATORS.clear();
   }

   public static boolean fighting(Player var0) {
      return MATCHES.containsKey(var0.getUUID());
   }

   static boolean inFight(UUID var0) {
      DuelManager.Match var1 = MATCHES.get(var0);
      return var1 != null && var1.phase == DuelManager.Phase.FIGHT;
   }

   static boolean isFighterOf(UUID var0, @Nullable Entity var1) {
      DuelManager.Match var2 = MATCHES.get(var0);
      return var2 != null && var1 == var2.fighter;
   }

   public static void offer(ServerPlayer var0, CultivatorEntity var1) {
      CultivationData var2 = CultivationData.get(var0);
      long var3 = var0.level().getGameTime();
      int var5 = DuelTerms.banSeconds(var2, var3);
      if (var5 > 0) {
         Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.duel.banned", var5);
      } else if (!fighting(var0) && !SPECTATORS.containsKey(var0.getUUID()) && var2.tribulationLeft <= 0) {
         OFFERS.put(var0.getUUID(), new DuelManager.Offer(var1.getId(), (long)(var0.server.getTickCount() + 1200)));
         Net.duelOffer(var0, new Net.DuelOfferPacket(var1.getId(), var1.kind().ordinal(), DuelTerms.of(var2, var1.kind(), var3)));
      }
   }

   public static void accept(ServerPlayer var0, int var1) {
      DuelManager.Offer var2 = OFFERS.remove(var0.getUUID());
      if (var2 != null && var2.npcId() == var1 && (long)var0.server.getTickCount() <= var2.expires()) {
         if (var0.level().getEntity(var1) instanceof CultivatorEntity var4
            && var4.isAlive()
            && !(var4.distanceToSqr(var0) > 100.0)
            && !var4.isDueling()
            && var4.kind().can(NpcKind.Cap.DUEL)
            && !fighting(var0)) {
            ServerLevel var5 = var0.server.getLevel(Arena.DIMENSION);
            CultivatorEntity var6 = var5 == null ? null : (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var5);
            if (var6 == null) {
               Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.duel.no_arena");
               return;
            }

            CultivationData var7 = CultivationData.get(var0);
            DuelManager.Match var8 = new DuelManager.Match();
            var8.player = var0.getUUID();
            var8.slot = freeSlot();
            var8.center = Arena.center(var8.slot);
            var8.kind = var4.kind();
            var8.terms = DuelTerms.of(var7, var4.kind(), var0.level().getGameTime());
            if (var7.meditating) {
               Cultivation.stopMeditation(var0, var7, "message.jalandao.meditate_stop");
            }

            if (var7.swordFlight) {
               SwordFlight.stop(var0, var7);
            }

            Cultivation.commit(var0, var7);
            CompoundTag var9 = new CompoundTag();
            var4.saveWithoutId(var9);
            DuelData.get(var0.server).put(var0.getUUID(), var4.level().dimension().location().toString(), var9);
            var4.stopRiding();
            var4.discard();
            rememberReturn(var0, "petarung");

            for (int var10 = -2; var10 <= 2; var10++) {
               for (int var11 = -2; var11 <= 2; var11++) {
                  var5.getChunk((var8.center.getX() >> 4) + var10, (var8.center.getZ() >> 4) + var11);
               }
            }

            Arena.build(var5, var8.center);
            var6.setKind(var8.kind);
            place(var6, var8.center.offset(6, 1, 0), 90.0F);
            var6.addTag("jalandao_arena");
            var6.addTag("jalandao_lawan");
            var6.setPersistenceRequired();
            var6.setNoAi(true);
            var6.setInvulnerable(true);
            var5.addFreshEntity(var6);
            var8.fighter = var6;
            spawnOfficial(var5, var8, NpcKind.TETUA, var8.center.offset(0, 1, -10), "jalandao_wasit", Component.translatable("npc.jalandao.wasit"));
            NpcKind[] var12 = new NpcKind[]{NpcKind.MURID_LUAR, NpcKind.MURID_DALAM, NpcKind.PENGEMBARA, NpcKind.PEDAGANG};

            for (int var13 = 0; var13 < var12.length; var13++) {
               spawnOfficial(var5, var8, var12[var13], var8.center.offset(-6 + var13 * 4, 4, -16), "jalandao_penonton", null);
            }

            MATCHES.put(var0.getUUID(), var8);
            var0.setGameMode(GameType.ADVENTURE);
            var0.stopRiding();
            var0.teleportTo(
               var5, (double)var8.center.getX() - 5.5, (double)(var8.center.getY() + 1), (double)var8.center.getZ() + 0.5, -90.0F, 0.0F
            );
            var0.setHealth(var0.getMaxHealth());
            var0.fallDistance = 0.0F;
            referee(var0.server, var8, Component.translatable("message.jalandao.duel.rules", new Object[]{var8.terms.seconds(), var8.terms.yieldPercent()}));
            invite(var0);
            return;
         }

         Cultivation.say(var0, ChatFormatting.GRAY, "message.jalandao.duel.cancel");
      }
   }

   private static int freeSlot() {
      int var0 = 0;

      while (true) {
         int var1 = var0;
         if (MATCHES.values().stream().noneMatch(var1x -> var1x.slot == var1)) {
            return var0;
         }

         var0++;
      }
   }

   private static void place(Entity var0, BlockPos var1, float var2) {
      var0.moveTo((double)var1.getX() + 0.5, (double)var1.getY(), (double)var1.getZ() + 0.5, var2, 0.0F);
      var0.setYHeadRot(var2);
      var0.setYBodyRot(var2);
   }

   private static void spawnOfficial(ServerLevel var0, DuelManager.Match var1, NpcKind var2, BlockPos var3, String var4, @Nullable Component var5) {
      CultivatorEntity var6 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var0);
      if (var6 != null) {
         var6.setKind(var2);
         place(var6, var3, 0.0F);
         var6.addTag("jalandao_arena");
         var6.addTag(var4);
         var6.setNoAi(true);
         var6.setInvulnerable(true);
         var6.setPersistenceRequired();
         if (var5 != null) {
            var6.setCustomName(var5);
            var6.setCustomNameVisible(true);
         }

         var0.addFreshEntity(var6);
         var1.extras.add(var6);
      }
   }

   private static void invite(ServerPlayer var0) {
      String var1 = var0.getGameProfile().getName();
      MutableComponent var2 = Component.translatable("message.jalandao.duel.invite", new Object[]{var0.getDisplayName()})
         .append(" ")
         .append(
            Component.translatable("message.jalandao.duel.watch")
               .withStyle(var1x -> var1x.withColor(ChatFormatting.AQUA).withUnderlined(true).withClickEvent(new ClickEvent(Action.RUN_COMMAND, "/duel tonton " + var1)))
         );

      for (ServerPlayer var4 : var0.server.getPlayerList().getPlayers()) {
         if (var4 != var0) {
            var4.sendSystemMessage(var2);
         }
      }
   }

   static void tick(MinecraftServer var0) {
      for (DuelManager.Match var2 : new ArrayList<>(MATCHES.values())) {
         tickMatch(var0, var2);
      }

      for (UUID var4 : new ArrayList<>(SPECTATORS.keySet())) {
         tickSpectator(var0, var4);
      }
   }

   private static void tickMatch(MinecraftServer var0, DuelManager.Match var1) {
      ServerPlayer var2 = var0.getPlayerList().getPlayer(var1.player);
      if (var2 != null) {
         if (var2.level().dimension() != Arena.DIMENSION) {
            if (var1.phase != DuelManager.Phase.RESULT) {
               decide(var0, var1, DuelManager.Outcome.LOSE);
            }

            end(var0, var1, false);
         } else {
            switch (var1.phase) {
               case COUNTDOWN:
                  if (var1.ticks % 20 == 0 && var1.ticks > 0) {
                     title(var2, Component.literal(String.valueOf(var1.ticks / 20)));
                  }

                  if (--var1.ticks <= 0) {
                     var1.phase = DuelManager.Phase.FIGHT;
                     var1.ticks = var1.terms.seconds() * 20;
                     var1.fighter.setNoAi(false);
                     var1.fighter.setInvulnerable(false);
                     var1.fighter.startDuel(var2, var1.ticks + 200);
                     title(var2, Component.translatable("message.jalandao.duel.begin"));
                     Cultivation.sound(var2, (SoundEvent)ModSounds.GONG.get(), 1.0F);
                     referee(var0, var1, Component.translatable("message.jalandao.duel.begin"));
                  }
                  break;
               case FIGHT:
                  if (var2.isDeadOrDying() || Arena.outside(var1.center, var2.getX(), var2.getY(), var2.getZ())) {
                     decide(var0, var1, DuelManager.Outcome.LOSE);
                  } else if (!var1.fighter.isRemoved() && --var1.ticks > 0) {
                     if (Arena.outside(var1.center, var1.fighter.getX(), var1.fighter.getY(), var1.fighter.getZ())) {
                        place(var1.fighter, var1.center.offset(0, 1, 0), 90.0F);
                     }
                  } else {
                     decide(var0, var1, DuelManager.Outcome.DRAW);
                  }
                  break;
               case RESULT:
                  if (--var1.ticks <= 0) {
                     end(var0, var1, true);
                  }
            }
         }
      }
   }

   private static void decide(MinecraftServer var0, DuelManager.Match var1, DuelManager.Outcome var2) {
      if (var1.phase != DuelManager.Phase.RESULT) {
         var1.phase = DuelManager.Phase.RESULT;
         var1.ticks = 80;
         var1.fighter.endDuel();
         var1.fighter.setNoAi(true);
         var1.fighter.setInvulnerable(true);
         ServerPlayer var3 = var0.getPlayerList().getPlayer(var1.player);
         if (var3 != null) {
            MutableComponent var4 = Component.translatable(var1.kind.nameKey());
            switch (var2) {
               case WIN:
                  NpcInteraction.duelWon(var3, var1.kind);
                  break;
               case LOSE:
                  Cultivation.say(var3, ChatFormatting.RED, "message.jalandao.duel.lose", var4);
                  punish(var3, var1.terms);
                  break;
               case DRAW:
                  Cultivation.say(var3, ChatFormatting.GRAY, "message.jalandao.duel.draw");
            }

            MutableComponent var5 = Component.translatable(
               "message.jalandao.duel.verdict." + var2.name().toLowerCase(Locale.ROOT), new Object[]{var3.getDisplayName(), var4}
            );
            title(var3, Component.translatable("screen.jalandao.duel.result." + var2.name().toLowerCase(Locale.ROOT)));
            referee(var0, var1, var5);
         }
      }
   }

   private static void punish(ServerPlayer var0, DuelTerms var1) {
      CultivationData var2 = CultivationData.get(var0);
      var1.punish(var2, var0.level().getGameTime());
      int var3 = Math.min(var1.penaltyStones(), NpcInteraction.count(var0, NpcKind.currency()));
      if (var3 > 0) {
         NpcInteraction.take(var0, NpcKind.currency(), var3);
      }

      Cultivation.commit(var0, var2);
      Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.duel.punish", var1.penaltyProgress(), var3, var1.cooldownSeconds() / 60);
   }

   private static void end(MinecraftServer var0, DuelManager.Match var1, boolean var2) {
      MATCHES.remove(var1.player);

      for (Entry var4 : new ArrayList<>(SPECTATORS.entrySet())) {
         if (((UUID)var4.getValue()).equals(var1.player)) {
            leave(var0, (UUID)var4.getKey(), true);
         }
      }

      ServerPlayer var5 = var0.getPlayerList().getPlayer(var1.player);
      if (var5 != null) {
         sendHome(var5, var2);
      }

      var1.fighter.discard();
      var1.extras.forEach(Entity::discard);
      var1.extras.clear();
      restoreNpc(var0, var1.player);
   }

   private static void restoreNpc(MinecraftServer var0, UUID var1) {
      CompoundTag var2 = DuelData.get(var0).remove(var1);
      if (var2 != null) {
         ResourceKey var3 = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(var2.getString("dimension")));
         ServerLevel var4 = var0.getLevel(var3);
         CultivatorEntity var5 = var4 == null ? null : (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var4);
         if (var5 != null) {
            var5.load(var2.getCompound("npc"));
            var4.getChunkAt(var5.blockPosition());
            var4.addFreshEntity(var5);
         }
      }
   }

   private static void rememberReturn(ServerPlayer var0, String var1) {
      CompoundTag var2 = new CompoundTag();
      var2.putString("role", var1);
      var2.putString("dimension", var0.level().dimension().location().toString());
      var2.putDouble("x", var0.getX());
      var2.putDouble("y", var0.getY());
      var2.putDouble("z", var0.getZ());
      var2.putFloat("yaw", var0.getYRot());
      var2.putFloat("pitch", var0.getXRot());
      var2.putInt("mode", var0.gameMode.getGameModeForPlayer().getId());
      var2.putFloat("health", var0.getHealth());
      CompoundTag var3 = var0.getPersistentData().getCompound("PlayerPersisted");
      var3.put("jalandaoDuel", var2);
      var0.getPersistentData().put("PlayerPersisted", var3);
   }

   private static void sendHome(ServerPlayer var0, boolean var1) {
      CompoundTag var2 = var0.getPersistentData().getCompound("PlayerPersisted");
      if (var2.contains("jalandaoDuel")) {
         CompoundTag var3 = var2.getCompound("jalandaoDuel");
         var2.remove("jalandaoDuel");
         var0.setGameMode(GameType.byId(var3.getInt("mode")));
         if (var1) {
            ResourceKey var4 = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(var3.getString("dimension")));
            ServerLevel var5 = var0.server.getLevel(var4);
            if (var5 == null) {
               var5 = var0.server.overworld();
            }

            var0.teleportTo(var5, var3.getDouble("x"), var3.getDouble("y"), var3.getDouble("z"), var3.getFloat("yaw"), var3.getFloat("pitch"));
         }

         if (var0.isAlive()) {
            var0.setHealth(Math.min(var0.getMaxHealth(), Math.max(1.0F, var3.getFloat("health"))));
         }

         var0.clearFire();
         var0.fallDistance = 0.0F;
         var0.getActiveEffects()
            .stream()
            .<MobEffect>map(MobEffectInstance::getEffect)
            .filter(var0x -> var0x.getCategory() == MobEffectCategory.HARMFUL)
            .toList()
            .forEach(var0::removeEffect);
      }
   }

   public static boolean npcYielded(ServerPlayer var0, CultivatorEntity var1) {
      DuelManager.Match var2 = MATCHES.get(var0.getUUID());
      if (var2 != null && var2.fighter == var1) {
         decide(var0.server, var2, DuelManager.Outcome.WIN);
         return true;
      } else {
         return false;
      }
   }

   public static boolean playerYielded(ServerPlayer var0) {
      DuelManager.Match var1 = MATCHES.get(var0.getUUID());
      if (var1 == null) {
         return false;
      } else {
         decide(var0.server, var1, DuelManager.Outcome.LOSE);
         return true;
      }
   }

   public static boolean surrender(ServerPlayer var0) {
      return playerYielded(var0);
   }

   public static boolean watch(ServerPlayer var0, ServerPlayer var1) {
      DuelManager.Match var2 = MATCHES.get(var1.getUUID());
      ServerLevel var3 = var0.server.getLevel(Arena.DIMENSION);
      if (var2 != null && var2.phase != DuelManager.Phase.RESULT && var3 != null && var0 != var1 && !fighting(var0) && !SPECTATORS.containsKey(var0.getUUID())
         )
       {
         CultivationData var4 = CultivationData.get(var0);
         if (var4.meditating) {
            Cultivation.stopMeditation(var0, var4, "message.jalandao.meditate_stop");
         }

         if (var4.swordFlight) {
            SwordFlight.stop(var0, var4);
         }

         Cultivation.commit(var0, var4);
         rememberReturn(var0, "penonton");
         SPECTATORS.put(var0.getUUID(), var1.getUUID());
         var0.setGameMode(GameType.SPECTATOR);
         toGallery(var0, var3, var2);
         Cultivation.say(var0, ChatFormatting.AQUA, "message.jalandao.duel.watching", var1.getDisplayName());
         return true;
      } else {
         return false;
      }
   }

   private static void toGallery(ServerPlayer var0, ServerLevel var1, DuelManager.Match var2) {
      var0.teleportTo(var1, (double)var2.center.getX() + 0.5, (double)(var2.center.getY() + 8), (double)var2.center.getZ() - 14.5, 0.0F, 25.0F);
   }

   private static void tickSpectator(MinecraftServer var0, UUID var1) {
      ServerPlayer var2 = var0.getPlayerList().getPlayer(var1);
      DuelManager.Match var3 = MATCHES.get(SPECTATORS.get(var1));
      if (var2 != null && var3 != null) {
         if (var2.level().dimension() != Arena.DIMENSION) {
            leave(var0, var1, false);
         } else if (var2.blockPosition().distSqr(var3.center) > 2304.0) {
            toGallery(var2, var2.serverLevel(), var3);
         }
      }
   }

   public static boolean leave(MinecraftServer var0, UUID var1, boolean var2) {
      if (SPECTATORS.remove(var1) == null) {
         return false;
      } else {
         ServerPlayer var3 = var0.getPlayerList().getPlayer(var1);
         if (var3 != null) {
            sendHome(var3, var2);
         }

         return true;
      }
   }

   static void onLogin(ServerPlayer var0) {
      sendHome(var0, true);
      if (var0.level().dimension() == Arena.DIMENSION && !var0.isCreative() && !var0.isSpectator()) {
         ServerLevel var1 = var0.server.overworld();
         BlockPos var2 = var1.getSharedSpawnPos();
         var0.teleportTo(var1, (double)var2.getX() + 0.5, (double)var2.getY(), (double)var2.getZ() + 0.5, 0.0F, 0.0F);
      }
   }

   static void onLogout(ServerPlayer var0) {
      OFFERS.remove(var0.getUUID());
      SPECTATORS.remove(var0.getUUID());
      DuelManager.Match var1 = MATCHES.get(var0.getUUID());
      if (var1 != null) {
         if (var1.phase != DuelManager.Phase.RESULT) {
            decide(var0.server, var1, DuelManager.Outcome.LOSE);
         }

         MATCHES.remove(var1.player);

         for (Entry var3 : new ArrayList<>(SPECTATORS.entrySet())) {
            if (((UUID)var3.getValue()).equals(var1.player)) {
               leave(var0.server, (UUID)var3.getKey(), true);
            }
         }

         var1.fighter.discard();
         var1.extras.forEach(Entity::discard);
         restoreNpc(var0.server, var1.player);
      }
   }

   static void onServerStarted(MinecraftServer var0) {
      for (UUID var2 : DuelData.get(var0).players()) {
         restoreNpc(var0, var2);
      }
   }

   static void onServerStopping(MinecraftServer var0) {
      for (DuelManager.Match var2 : new ArrayList<>(MATCHES.values())) {
         end(var0, var2, true);
      }

      for (UUID var4 : new ArrayList<>(SPECTATORS.keySet())) {
         leave(var0, var4, true);
      }
   }

   private static void title(ServerPlayer var0, Component var1) {
      var0.connection.send(new ClientboundSetTitlesAnimationPacket(0, 20, 8));
      var0.connection.send(new ClientboundSetTitleTextPacket(var1));
   }

   private static void referee(MinecraftServer var0, DuelManager.Match var1, Component var2) {
      MutableComponent var3 = Component.translatable("message.jalandao.duel.referee", new Object[]{var2}).withStyle(ChatFormatting.GOLD);

      for (ServerPlayer var5 : var0.getPlayerList().getPlayers()) {
         if (var5.getUUID().equals(var1.player) || var1.player.equals(SPECTATORS.get(var5.getUUID()))) {
            var5.sendSystemMessage(var3);
         }
      }
   }

   private static final class Match {
      UUID player;
      int slot;
      BlockPos center;
      NpcKind kind;
      DuelTerms terms;
      CultivatorEntity fighter;
      final List<Entity> extras = new ArrayList<>();
      DuelManager.Phase phase = DuelManager.Phase.COUNTDOWN;
      int ticks = 100;
   }

   private static record Offer(int npcId, long expires) {
   }

   public static enum Outcome {
      WIN,
      LOSE,
      DRAW;
   }

   private static enum Phase {
      COUNTDOWN,
      FIGHT,
      RESULT;
   }
}

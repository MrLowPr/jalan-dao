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
import net.minecraft.world.level.Level;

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

   public static boolean fighting(Player player) {
      return MATCHES.containsKey(player.getUUID());
   }

   static boolean inFight(UUID player) {
      DuelManager.Match match = MATCHES.get(player);
      return match != null && match.phase == DuelManager.Phase.FIGHT;
   }

   static boolean isFighterOf(UUID player, @Nullable Entity entity) {
      DuelManager.Match match = MATCHES.get(player);
      return match != null && entity == match.fighter;
   }

   public static void offer(ServerPlayer player, CultivatorEntity npc) {
      CultivationData data = CultivationData.get(player);
      long now = player.level().getGameTime();
      int ban = DuelTerms.banSeconds(data, now);
      if (ban > 0) {
         Cultivation.say(player, ChatFormatting.RED, "message.jalandao.duel.banned", ban);
      } else if (!fighting(player) && !SPECTATORS.containsKey(player.getUUID()) && data.tribulationLeft <= 0) {
         OFFERS.put(player.getUUID(), new DuelManager.Offer(npc.getId(), (long)(player.server.getTickCount() + 1200)));
         Net.duelOffer(player, new Net.DuelOfferPacket(npc.getId(), npc.kind().ordinal(), DuelTerms.of(data, npc.kind(), now)));
      }
   }

   public static void accept(ServerPlayer player, int npcId) {
      DuelManager.Offer offer = OFFERS.remove(player.getUUID());
      if (offer != null && offer.npcId() == npcId && (long)player.server.getTickCount() <= offer.expires()) {
         if (player.level().getEntity(npcId) instanceof CultivatorEntity npc
            && npc.isAlive()
            && !(npc.distanceToSqr(player) > 100.0)
            && !npc.isDueling()
            && npc.kind().can(NpcKind.Cap.DUEL)
            && !fighting(player)) {
            ServerLevel arena = player.server.getLevel(Arena.DIMENSION);
            CultivatorEntity fighter = arena == null ? null : (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(arena);
            if (fighter == null) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.duel.no_arena");
               return;
            }

            CultivationData data = CultivationData.get(player);
            DuelManager.Match match = new DuelManager.Match();
            match.player = player.getUUID();
            match.slot = freeSlot();
            match.center = Arena.center(match.slot);
            match.kind = npc.kind();
            match.terms = DuelTerms.of(data, npc.kind(), player.level().getGameTime());
            if (data.meditating) {
               Cultivation.stopMeditation(player, data, "message.jalandao.meditate_stop");
            }

            if (data.swordFlight) {
               SwordFlight.stop(player, data);
            }

            Cultivation.commit(player, data);
            CompoundTag backup = new CompoundTag();
            npc.saveWithoutId(backup);
            DuelData.get(player.server).put(player.getUUID(), npc.level().dimension().location().toString(), backup);
            npc.stopRiding();
            npc.discard();
            rememberReturn(player, "petarung");

            for (int cx = -2; cx <= 2; cx++) {
               for (int cz = -2; cz <= 2; cz++) {
                  arena.getChunk((match.center.getX() >> 4) + cx, (match.center.getZ() >> 4) + cz);
               }
            }

            Arena.build(arena, match.center);
            fighter.setKind(match.kind);
            place(fighter, match.center.offset(6, 1, 0), 90.0F);
            fighter.addTag("jalandao_arena");
            fighter.addTag("jalandao_lawan");
            fighter.setPersistenceRequired();
            fighter.setNoAi(true);
            fighter.setInvulnerable(true);
            arena.addFreshEntity(fighter);
            match.fighter = fighter;
            spawnOfficial(arena, match, NpcKind.TETUA, match.center.offset(0, 1, -10), "jalandao_wasit", Component.translatable("npc.jalandao.wasit"));
            NpcKind[] crowd = new NpcKind[]{NpcKind.MURID_LUAR, NpcKind.MURID_DALAM, NpcKind.PENGEMBARA, NpcKind.PEDAGANG};

            for (int i = 0; i < crowd.length; i++) {
               spawnOfficial(arena, match, crowd[i], match.center.offset(-6 + i * 4, 4, -16), "jalandao_penonton", null);
            }

            MATCHES.put(player.getUUID(), match);
            player.setGameMode(GameType.ADVENTURE);
            player.stopRiding();
            player.teleportTo(
               arena, (double)match.center.getX() - 5.5, (double)(match.center.getY() + 1), (double)match.center.getZ() + 0.5, -90.0F, 0.0F
            );
            player.setHealth(player.getMaxHealth());
            player.fallDistance = 0.0F;
            referee(player.server, match, Component.translatable("message.jalandao.duel.rules", new Object[]{match.terms.seconds(), match.terms.yieldPercent()}));
            invite(player);
            return;
         }

         Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.duel.cancel");
      }
   }

   private static int freeSlot() {
      int slot = 0;

      while (true) {
         int wanted = slot;
         if (MATCHES.values().stream().noneMatch(m -> m.slot == wanted)) {
            return slot;
         }

         slot++;
      }
   }

   private static void place(Entity entity, BlockPos pos, float yaw) {
      entity.moveTo((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5, yaw, 0.0F);
      entity.setYHeadRot(yaw);
      entity.setYBodyRot(yaw);
   }

   private static void spawnOfficial(ServerLevel arena, DuelManager.Match match, NpcKind kind, BlockPos at, String tag, @Nullable Component name) {
      CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(arena);
      if (npc != null) {
         npc.setKind(kind);
         place(npc, at, 0.0F);
         npc.addTag("jalandao_arena");
         npc.addTag(tag);
         npc.setNoAi(true);
         npc.setInvulnerable(true);
         npc.setPersistenceRequired();
         if (name != null) {
            npc.setCustomName(name);
            npc.setCustomNameVisible(true);
         }

         arena.addFreshEntity(npc);
         match.extras.add(npc);
      }
   }

   private static void invite(ServerPlayer fighter) {
      String name = fighter.getGameProfile().getName();
      MutableComponent text = Component.translatable("message.jalandao.duel.invite", new Object[]{fighter.getDisplayName()})
         .append(" ")
         .append(
            Component.translatable("message.jalandao.duel.watch")
               .withStyle(style -> style.withColor(ChatFormatting.AQUA).withUnderlined(true).withClickEvent(new ClickEvent(Action.RUN_COMMAND, "/duel tonton " + name)))
         );

      for (ServerPlayer other : fighter.server.getPlayerList().getPlayers()) {
         if (other != fighter) {
            other.sendSystemMessage(text);
         }
      }
   }

   static void tick(MinecraftServer server) {
      for (DuelManager.Match match : new ArrayList<>(MATCHES.values())) {
         tickMatch(server, match);
      }

      for (UUID id : new ArrayList<>(SPECTATORS.keySet())) {
         tickSpectator(server, id);
      }
   }

   private static void tickMatch(MinecraftServer server, DuelManager.Match match) {
      ServerPlayer player = server.getPlayerList().getPlayer(match.player);
      if (player != null) {
         if (player.level().dimension() != Arena.DIMENSION) {
            if (match.phase != DuelManager.Phase.RESULT) {
               decide(server, match, DuelManager.Outcome.LOSE);
            }

            end(server, match, false);
         } else {
            switch (match.phase) {
               case COUNTDOWN:
                  if (match.ticks % 20 == 0 && match.ticks > 0) {
                     title(player, Component.literal(String.valueOf(match.ticks / 20)));
                  }

                  if (--match.ticks <= 0) {
                     match.phase = DuelManager.Phase.FIGHT;
                     match.ticks = match.terms.seconds() * 20;
                     match.fighter.setNoAi(false);
                     match.fighter.setInvulnerable(false);
                     match.fighter.startDuel(player, match.ticks + 200);
                     title(player, Component.translatable("message.jalandao.duel.begin"));
                     Cultivation.sound(player, (SoundEvent)ModSounds.GONG.get(), 1.0F);
                     referee(server, match, Component.translatable("message.jalandao.duel.begin"));
                  }
                  break;
               case FIGHT:
                  if (player.isDeadOrDying() || Arena.outside(match.center, player.getX(), player.getY(), player.getZ())) {
                     decide(server, match, DuelManager.Outcome.LOSE);
                  } else if (!match.fighter.isRemoved() && --match.ticks > 0) {
                     if (Arena.outside(match.center, match.fighter.getX(), match.fighter.getY(), match.fighter.getZ())) {
                        place(match.fighter, match.center.offset(0, 1, 0), 90.0F);
                     }
                  } else {
                     decide(server, match, DuelManager.Outcome.DRAW);
                  }
                  break;
               case RESULT:
                  if (--match.ticks <= 0) {
                     end(server, match, true);
                  }
            }
         }
      }
   }

   private static void decide(MinecraftServer server, DuelManager.Match match, DuelManager.Outcome outcome) {
      if (match.phase != DuelManager.Phase.RESULT) {
         match.phase = DuelManager.Phase.RESULT;
         match.ticks = 80;
         match.fighter.endDuel();
         match.fighter.setNoAi(true);
         match.fighter.setInvulnerable(true);
         ServerPlayer player = server.getPlayerList().getPlayer(match.player);
         if (player != null) {
            Component npcName = Component.translatable(match.kind.nameKey());
            switch (outcome) {
               case WIN:
                  NpcInteraction.duelWon(player, match.kind);
                  break;
               case LOSE:
                  Cultivation.say(player, ChatFormatting.RED, "message.jalandao.duel.lose", npcName);
                  punish(player, match.terms);
                  break;
               case DRAW:
                  Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.duel.draw");
            }

            Component verdict = Component.translatable(
               "message.jalandao.duel.verdict." + outcome.name().toLowerCase(Locale.ROOT), new Object[]{player.getDisplayName(), npcName}
            );
            title(player, Component.translatable("screen.jalandao.duel.result." + outcome.name().toLowerCase(Locale.ROOT)));
            referee(server, match, verdict);
         }
      }
   }

   private static void punish(ServerPlayer player, DuelTerms terms) {
      CultivationData data = CultivationData.get(player);
      terms.punish(data, player.level().getGameTime());
      int stones = Math.min(terms.penaltyStones(), NpcInteraction.count(player, NpcKind.currency()));
      if (stones > 0) {
         NpcInteraction.take(player, NpcKind.currency(), stones);
      }

      Cultivation.commit(player, data);
      Cultivation.say(player, ChatFormatting.RED, "message.jalandao.duel.punish", terms.penaltyProgress(), stones, terms.cooldownSeconds() / 60);
   }

   private static void end(MinecraftServer server, DuelManager.Match match, boolean teleport) {
      MATCHES.remove(match.player);

      for (Entry<UUID, UUID> entry : new ArrayList<>(SPECTATORS.entrySet())) {
         if (entry.getValue().equals(match.player)) {
            leave(server, entry.getKey(), true);
         }
      }

      ServerPlayer player = server.getPlayerList().getPlayer(match.player);
      if (player != null) {
         sendHome(player, teleport);
      }

      match.fighter.discard();
      match.extras.forEach(Entity::discard);
      match.extras.clear();
      restoreNpc(server, match.player);
   }

   private static void restoreNpc(MinecraftServer server, UUID player) {
      CompoundTag entry = DuelData.get(server).remove(player);
      if (entry != null) {
         ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(entry.getString("dimension")));
         ServerLevel level = server.getLevel(key);
         CultivatorEntity npc = level == null ? null : (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
         if (npc != null) {
            npc.load(entry.getCompound("npc"));
            level.getChunkAt(npc.blockPosition());
            level.addFreshEntity(npc);
         }
      }
   }

   private static void rememberReturn(ServerPlayer player, String role) {
      CompoundTag tag = new CompoundTag();
      tag.putString("role", role);
      tag.putString("dimension", player.level().dimension().location().toString());
      tag.putDouble("x", player.getX());
      tag.putDouble("y", player.getY());
      tag.putDouble("z", player.getZ());
      tag.putFloat("yaw", player.getYRot());
      tag.putFloat("pitch", player.getXRot());
      tag.putInt("mode", player.gameMode.getGameModeForPlayer().getId());
      tag.putFloat("health", player.getHealth());
      CompoundTag persisted = player.getPersistentData().getCompound("PlayerPersisted");
      persisted.put("jalandaoDuel", tag);
      player.getPersistentData().put("PlayerPersisted", persisted);
   }

   private static void sendHome(ServerPlayer player, boolean teleport) {
      CompoundTag persisted = player.getPersistentData().getCompound("PlayerPersisted");
      if (persisted.contains("jalandaoDuel")) {
         CompoundTag tag = persisted.getCompound("jalandaoDuel");
         persisted.remove("jalandaoDuel");
         player.setGameMode(GameType.byId(tag.getInt("mode")));
         if (teleport) {
            ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(tag.getString("dimension")));
            ServerLevel level = player.server.getLevel(key);
            if (level == null) {
               level = player.server.overworld();
            }

            player.teleportTo(level, tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"), tag.getFloat("yaw"), tag.getFloat("pitch"));
         }

         if (player.isAlive()) {
            player.setHealth(Math.min(player.getMaxHealth(), Math.max(1.0F, tag.getFloat("health"))));
         }

         player.clearFire();
         player.fallDistance = 0.0F;
         player.getActiveEffects()
            .stream()
            .<MobEffect>map(MobEffectInstance::getEffect)
            .filter(e -> e.getCategory() == MobEffectCategory.HARMFUL)
            .toList()
            .forEach(player::removeEffect);
      }
   }

   public static boolean npcYielded(ServerPlayer player, CultivatorEntity npc) {
      DuelManager.Match match = MATCHES.get(player.getUUID());
      if (match != null && match.fighter == npc) {
         decide(player.server, match, DuelManager.Outcome.WIN);
         return true;
      } else {
         return false;
      }
   }

   public static boolean playerYielded(ServerPlayer player) {
      DuelManager.Match match = MATCHES.get(player.getUUID());
      if (match == null) {
         return false;
      } else {
         decide(player.server, match, DuelManager.Outcome.LOSE);
         return true;
      }
   }

   public static boolean surrender(ServerPlayer player) {
      return playerYielded(player);
   }

   public static boolean watch(ServerPlayer viewer, ServerPlayer fighter) {
      DuelManager.Match match = MATCHES.get(fighter.getUUID());
      ServerLevel arena = viewer.server.getLevel(Arena.DIMENSION);
      if (match != null
         && match.phase != DuelManager.Phase.RESULT
         && arena != null
         && viewer != fighter
         && !fighting(viewer)
         && !SPECTATORS.containsKey(viewer.getUUID())) {
         CultivationData data = CultivationData.get(viewer);
         if (data.meditating) {
            Cultivation.stopMeditation(viewer, data, "message.jalandao.meditate_stop");
         }

         if (data.swordFlight) {
            SwordFlight.stop(viewer, data);
         }

         Cultivation.commit(viewer, data);
         rememberReturn(viewer, "penonton");
         SPECTATORS.put(viewer.getUUID(), fighter.getUUID());
         viewer.setGameMode(GameType.SPECTATOR);
         toGallery(viewer, arena, match);
         Cultivation.say(viewer, ChatFormatting.AQUA, "message.jalandao.duel.watching", fighter.getDisplayName());
         return true;
      } else {
         return false;
      }
   }

   private static void toGallery(ServerPlayer viewer, ServerLevel arena, DuelManager.Match match) {
      viewer.teleportTo(
         arena, (double)match.center.getX() + 0.5, (double)(match.center.getY() + 8), (double)match.center.getZ() - 14.5, 0.0F, 25.0F
      );
   }

   private static void tickSpectator(MinecraftServer server, UUID id) {
      ServerPlayer viewer = server.getPlayerList().getPlayer(id);
      DuelManager.Match match = MATCHES.get(SPECTATORS.get(id));
      if (viewer != null && match != null) {
         if (viewer.level().dimension() != Arena.DIMENSION) {
            leave(server, id, false);
         } else if (viewer.blockPosition().distSqr(match.center) > 2304.0) {
            toGallery(viewer, viewer.serverLevel(), match);
         }
      }
   }

   public static boolean leave(MinecraftServer server, UUID id, boolean teleport) {
      if (SPECTATORS.remove(id) == null) {
         return false;
      } else {
         ServerPlayer viewer = server.getPlayerList().getPlayer(id);
         if (viewer != null) {
            sendHome(viewer, teleport);
         }

         return true;
      }
   }

   static void onLogin(ServerPlayer player) {
      sendHome(player, true);
      if (player.level().dimension() == Arena.DIMENSION && !player.isCreative() && !player.isSpectator()) {
         ServerLevel overworld = player.server.overworld();
         BlockPos spawn = overworld.getSharedSpawnPos();
         player.teleportTo(overworld, (double)spawn.getX() + 0.5, (double)spawn.getY(), (double)spawn.getZ() + 0.5, 0.0F, 0.0F);
      }
   }

   static void onLogout(ServerPlayer player) {
      OFFERS.remove(player.getUUID());
      SPECTATORS.remove(player.getUUID());
      DuelManager.Match match = MATCHES.get(player.getUUID());
      if (match != null) {
         if (match.phase != DuelManager.Phase.RESULT) {
            decide(player.server, match, DuelManager.Outcome.LOSE);
         }

         MATCHES.remove(match.player);

         for (Entry<UUID, UUID> entry : new ArrayList<>(SPECTATORS.entrySet())) {
            if (entry.getValue().equals(match.player)) {
               leave(player.server, entry.getKey(), true);
            }
         }

         match.fighter.discard();
         match.extras.forEach(Entity::discard);
         restoreNpc(player.server, match.player);
      }
   }

   static void onServerStarted(MinecraftServer server) {
      for (UUID id : DuelData.get(server).players()) {
         restoreNpc(server, id);
      }
   }

   static void onServerStopping(MinecraftServer server) {
      for (DuelManager.Match match : new ArrayList<>(MATCHES.values())) {
         end(server, match, true);
      }

      for (UUID id : new ArrayList<>(SPECTATORS.keySet())) {
         leave(server, id, true);
      }
   }

   private static void title(ServerPlayer player, Component text) {
      player.connection.send(new ClientboundSetTitlesAnimationPacket(0, 20, 8));
      player.connection.send(new ClientboundSetTitleTextPacket(text));
   }

   private static void referee(MinecraftServer server, DuelManager.Match match, Component text) {
      Component line = Component.translatable("message.jalandao.duel.referee", new Object[]{text}).withStyle(ChatFormatting.GOLD);

      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         if (player.getUUID().equals(match.player) || match.player.equals(SPECTATORS.get(player.getUUID()))) {
            player.sendSystemMessage(line);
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

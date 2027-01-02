package com.mrlowpr.jalandao.cultivation;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.boss.BossSummoning;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcQuests;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.Sect;
import com.mrlowpr.jalandao.path.SectBuilder;
import com.mrlowpr.jalandao.path.SectDuties;
import com.mrlowpr.jalandao.path.SectLayout;
import com.mrlowpr.jalandao.path.SpawnSites;
import com.mrlowpr.jalandao.quest.QuestBoard;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.StartTracking;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class CultivationEvents {
   private CultivationEvents() {
   }

   @SubscribeEvent
   public static void onLogin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CultivationData data = CultivationData.get(player);
         boolean newcomer = data.root.mask() == 0;
         if (newcomer) {
            Cultivation.awaken(player, data);
            player.getInventory().add(new ItemStack((ItemLike)ModContent.DAO_SCROLL.get()));
         }

         Cultivation.resetTransient(player, data);
         Cultivation.applyAttributes(player, data);
         Cultivation.commit(player, data);
         CharacterCreation.onLogin(player, data);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CultivationData var3 = CultivationData.get(player);
         Cultivation.resetTransient(player, var3);
         var3.save(player);
         CharacterCreation.onLogout(player);
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CultivationData var3 = CultivationData.get(player);
         Cultivation.applyAttributes(player, var3);
         if (!event.isEndConquered()) {
            player.setHealth(player.getMaxHealth());
         }

         Cultivation.commit(player, var3);
      }
   }

   @SubscribeEvent
   public static void onDimension(PlayerChangedDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CultivationData data = CultivationData.get(player);
         if (data.meditating) {
            Cultivation.stopMeditation(player, data, "message.jalandao.meditate_stop");
         }

         if (data.swordFlight) {
            SwordFlight.stop(player, data);
         }

         Cultivation.commit(player, data);
      }
   }

   @SubscribeEvent
   public static void onTrack(StartTracking event) {
      if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer watcher) {
         CultivationData data = CultivationData.get(target);
         if (data.swordFlight) {
            Net.flightTo(watcher, target);
         }

         if (data.meditating) {
            Net.meditationTo(watcher, target);
         }
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent event) {
      if (event.phase == Phase.END && event.player instanceof ServerPlayer player) {
         Cultivation.tick(player);
      }
   }

   @SubscribeEvent
   public static void onHurt(LivingHurtEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CultivationData data = CultivationData.get(player);
         boolean steady = data.path == CultivationPath.BUDDHIST && event.getAmount() < player.getMaxHealth() * 0.1F;
         if (data.meditating && !steady) {
            Cultivation.stopMeditation(player, data, "message.jalandao.meditate_broken");
            Cultivation.commit(player, data);
         }
      }
   }

   @SubscribeEvent
   public static void onDamage(LivingDamageEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (event.getSource().getEntity() instanceof CultivatorEntity npc && npc.isDueling(player)) {
            float floor = player.getMaxHealth() * 0.3F;
            if (player.getHealth() - event.getAmount() > floor) {
               return;
            }

            event.setAmount(Math.max(0.0F, player.getHealth() - floor));
            npc.endDuel();
            if (!DuelManager.playerYielded(player)) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.duel.lose", npc.getDisplayName());
            }

            return;
         }
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim instanceof ServerPlayer player) {
         CultivationData data = CultivationData.get(player);
         if (data.tribulationLeft > 0) {
            Cultivation.say(player, ChatFormatting.DARK_RED, "message.jalandao.tribulation_fail");
         }

         data.progress = data.progress * (data.tribulationLeft > 0 ? 0.5 : 0.9);
         Cultivation.resetTransient(player, data);
         data.save(player);
      } else {
         if (victim instanceof Enemy && event.getSource().getEntity() instanceof ServerPlayer killer) {
            CultivationData data = CultivationData.get(killer);
            data.addProgress(killProgress(data, Math.min(200.0, (double)victim.getMaxHealth() * 0.6)));
            NpcQuests.onKill(data);
            QuestBoard.onKill(killer);
            SectDuties.onKill(data, killer.level().getGameTime());
            Cultivation.commit(killer, data);
         }
      }
   }

   public static double killProgress(CultivationData data, double base) {
      double amount = base * data.root.speed() * data.realm.gain;
      if (data.path != null) {
         amount *= data.path.killGain;
      }

      if (data.origin == Origin.PLAINS) {
         amount *= 1.2;
      }

      return amount;
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim instanceof Enemy && event.getSource().getEntity() instanceof ServerPlayer player) {
         float var5 = Math.min(1.0F, victim.getMaxHealth() / 200.0F);
         if (CultivationData.get(player).origin == Origin.SWAMP) {
            var5 *= 1.5F;
         }

         if (victim.getRandom().nextFloat() < var5) {
            int count = victim.getMaxHealth() >= 150.0F ? 3 : 1;
            event.getDrops()
               .add(
                  new ItemEntity(
                     victim.level(), victim.getX(), victim.getY(), victim.getZ(), new ItemStack((ItemLike)ModContent.BEAST_CORE.get(), count)
                  )
               );
         }
      }
   }

   @SubscribeEvent
   public static void onJump(LivingJumpEvent event) {
      if (event.getEntity() instanceof Player player) {
         double power = player.level().isClientSide ? Net.clientPower : CultivationData.get(player).realm.power(CultivationData.get(player).stage);
         if (power > 1.0 && player.isSprinting()) {
            player.setDeltaMovement(player.getDeltaMovement().add(0.0, Math.min(0.35, (power - 1.0) * 0.1), 0.0));
         }
      }
   }

   @SubscribeEvent
   public static void onFall(LivingFallEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CultivationData data = CultivationData.get(player);
         double power = data.realm.power(data.stage);
         event.setDistance((float)Math.max(0.0, (double)event.getDistance() - power * 4.0));
      }
   }

   @SubscribeEvent
   public static void onCommands(RegisterCommandsEvent event) {
      LiteralArgumentBuilder<CommandSourceStack> realm = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("ranah").requires(s -> s.hasPermission(2));

      for (Realm r : Realm.values()) {
         realm.then(
            ((LiteralArgumentBuilder)Commands.literal(r.id()).executes(c -> setRealm(((CommandSourceStack)c.getSource()).getPlayerOrException(), r, 0)))
               .then(
                  Commands.argument("lapis", IntegerArgumentType.integer(1, r.stages()))
                     .executes(c -> setRealm(((CommandSourceStack)c.getSource()).getPlayerOrException(), r, IntegerArgumentType.getInteger(c, "lapis") - 1))
               )
         );
      }

      LiteralArgumentBuilder<CommandSourceStack> path = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("jalan").requires(s -> s.hasPermission(2));

      for (CultivationPath choice : CultivationPath.values()) {
         path.then(Commands.literal(choice.id()).executes(c -> {
            ServerPlayer player = ((CommandSourceStack)c.getSource()).getPlayerOrException();
            CultivationData data = CultivationData.get(player);
            data.path = choice;
            data.technique = 0;
            Cultivation.commit(player, data);
            return 1;
         }));
      }

      LiteralArgumentBuilder<CommandSourceStack> site = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("asal").requires(s -> s.hasPermission(2));

      for (Origin origin : Origin.values()) {
         site.then(Commands.literal(origin.id()).executes(c -> {
            ServerLevel level = ((CommandSourceStack)c.getSource()).getServer().overworld();
            SpawnSites.Result result = SpawnSites.create(level, origin, level.getSharedSpawnPos());
            ((CommandSourceStack)c.getSource()).sendSuccess(() -> Component.literal(result.report(origin)), false);
            return 1;
         }));
      }

      LiteralArgumentBuilder<CommandSourceStack> boss = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("bos").requires(s -> s.hasPermission(2));

      for (BossKind kind : BossKind.values()) {
         boss.then(Commands.literal(kind.id).executes(c -> {
            ServerPlayer player = ((CommandSourceStack)c.getSource()).getPlayerOrException();
            Vec3 look = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
            BlockPos at = BlockPos.containing(player.position().add(look.scale(6.0)));
            return BossSummoning.summon(player.serverLevel(), at, kind, null, player) ? 1 : 0;
         }));
      }

      LiteralArgumentBuilder<CommandSourceStack> npc = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("npc").requires(s -> s.hasPermission(2));
      npc.then(Commands.literal("semua").executes(c -> showAll(((CommandSourceStack)c.getSource()).getPlayerOrException())));

      for (NpcKind kind : NpcKind.values()) {
         npc.then(Commands.literal(kind.id).executes(c -> {
            ServerPlayer player = ((CommandSourceStack)c.getSource()).getPlayerOrException();
            summonNpc(player, kind, player.position().add(forward(player).scale(3.0)), false);
            return 1;
         }));
      }

      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                                "kultivasi"
                                             )
                                             .then(
                                                Commands.literal("sekte")
                                                   .executes(
                                                      c -> {
                                                         CommandSourceStack source = (CommandSourceStack)c.getSource();
                                                         ServerLevel world = source.getServer().overworld();
                                                         ServerPlayer viewer = source.getPlayer();
                                                         int shown = 0;

                                                         for (SectLayout.Place sect : SectLayout.all(world.getSeed())) {
                                                            boolean starter = Arrays.stream(Sect.values())
                                                               .anyMatch(known -> known.starter && known.title.equals(sect.name()));
                                                            if (starter || viewer == null || source.hasPermission(2) || SectBuilder.discovered(world, viewer, sect)) {
                                                               source.sendSuccess(
                                                                  () -> Component.translatable(sect.region().nameKey())
                                                                        .append(": " + sect.name() + "  x=" + sect.x() + " z=" + sect.z()),
                                                                  false
                                                               );
                                                               shown++;
                                                            }
                                                         }

                                                         return shown;
                                                      }
                                                   )
                                             ))
                                          .then(Commands.literal("peta").executes(c -> {
                                             CommandSourceStack source = (CommandSourceStack)c.getSource();
                                             List<MapPlan.Settlement> places = MapPlan.SETTLEMENTS;

                                             for (MapPlan.Settlement town : places) {
                                                if (town.kind() != MapPlan.Kind.VILLAGE) {
                                                   source.sendSuccess(() -> Component.literal(town.title() + "  x=" + town.x() + " z=" + town.z()), false);
                                                }
                                             }

                                             return places.size();
                                          })))
                                       .then(
                                          Commands.literal("info")
                                             .executes(
                                                c -> {
                                                   ServerPlayer player = ((CommandSourceStack)c.getSource()).getPlayerOrException();
                                                   CultivationData data = CultivationData.get(player);
                                                   player.sendSystemMessage(
                                                      Component.translatable(
                                                         "message.jalandao.info",
                                                         new Object[]{
                                                            Cultivation.rootName(data.root),
                                                            Cultivation.realmName(data.realm, data.stage),
                                                            (int)data.progress,
                                                            data.needed(),
                                                            (int)data.qi,
                                                            data.maxQi()
                                                         }
                                                      )
                                                   );
                                                   player.sendSystemMessage(
                                                      Component.translatable(
                                                         "message.jalandao.info_marks", new Object[]{data.markCount(), BossKind.values().length}
                                                      )
                                                   );
                                                   return 1;
                                                }
                                             )
                                       ))
                                    .then(((LiteralArgumentBuilder)Commands.literal("isi").requires(s -> s.hasPermission(2))).executes(c -> {
                                       ServerPlayer player = ((CommandSourceStack)c.getSource()).getPlayerOrException();
                                       CultivationData data = CultivationData.get(player);
                                       data.progress = (double)data.needed();
                                       data.qi = (double)data.maxQi();
                                       Cultivation.commit(player, data);
                                       return 1;
                                    })))
                                 .then(((LiteralArgumentBuilder)Commands.literal("akar").requires(s -> s.hasPermission(2))).executes(c -> {
                                    ServerPlayer player = ((CommandSourceStack)c.getSource()).getPlayerOrException();
                                    CultivationData data = CultivationData.get(player);
                                    Cultivation.awaken(player, data);
                                    Cultivation.commit(player, data);
                                    return 1;
                                 })))
                              .then(Commands.literal("karakter").executes(c -> {
                                 CharacterCreation.open(((CommandSourceStack)c.getSource()).getPlayerOrException());
                                 return 1;
                              })))
                           .then(path))
                        .then(site))
                     .then(realm))
                  .then(boss))
               .then(npc)
         );
   }

   private static Vec3 forward(ServerPlayer player) {
      return Vec3.directionFromRotation(0.0F, player.getYRot());
   }

   private static void summonNpc(ServerPlayer player, NpcKind kind, Vec3 at, boolean still) {
      CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(player.serverLevel());
      if (npc != null) {
         float yaw = player.getYRot() + 180.0F;
         npc.moveTo(at.x, at.y, at.z, yaw, 0.0F);
         npc.setYHeadRot(yaw);
         npc.setYBodyRot(yaw);
         npc.setKind(kind);
         npc.setNoAi(still);
         player.serverLevel().addFreshEntity(npc);
      }
   }

   private static int showAll(ServerPlayer player) {
      Vec3 ahead = forward(player);
      Vec3 side = new Vec3(-ahead.z, 0.0, ahead.x);
      NpcKind[] kinds = NpcKind.values();

      for (int i = 0; i < kinds.length; i++) {
         Vec3 at = player.position()
            .add(ahead.scale((double)(7 + i / 10 * 3)))
            .add(side.scale(((double)(i % 10) - 4.5) * 1.5 + (double)(i / 10) * 0.75));
         summonNpc(player, kinds[i], at, true);
      }

      return kinds.length;
   }

   private static int setRealm(ServerPlayer player, Realm realm, int stage) {
      CultivationData data = CultivationData.get(player);
      data.realm = realm;
      data.stage = stage;
      data.progress = 0.0;
      data.insight = 0.0;
      data.tribulationLeft = 0;
      data.qi = (double)data.maxQi();
      Cultivation.applyAttributes(player, data);
      player.setHealth(player.getMaxHealth());
      Cultivation.commit(player, data);
      return 1;
   }
}

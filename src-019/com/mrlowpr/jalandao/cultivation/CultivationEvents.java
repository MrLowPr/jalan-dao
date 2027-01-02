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
   public static void onLogin(PlayerLoggedInEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         CultivationData var4 = CultivationData.get(var1);
         boolean var3 = var4.root.mask() == 0;
         if (var3) {
            Cultivation.awaken(var1, var4);
            var1.getInventory().add(new ItemStack((ItemLike)ModContent.DAO_SCROLL.get()));
         }

         Cultivation.resetTransient(var1, var4);
         Cultivation.applyAttributes(var1, var4);
         Cultivation.commit(var1, var4);
         CharacterCreation.onLogin(var1, var4);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         CultivationData var3 = CultivationData.get(var1);
         Cultivation.resetTransient(var1, var3);
         var3.save(var1);
         CharacterCreation.onLogout(var1);
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerRespawnEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         CultivationData var3 = CultivationData.get(var1);
         Cultivation.applyAttributes(var1, var3);
         if (!var0.isEndConquered()) {
            var1.setHealth(var1.getMaxHealth());
         }

         Cultivation.commit(var1, var3);
      }
   }

   @SubscribeEvent
   public static void onDimension(PlayerChangedDimensionEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         CultivationData var3 = CultivationData.get(var1);
         if (var3.meditating) {
            Cultivation.stopMeditation(var1, var3, "message.jalandao.meditate_stop");
         }

         if (var3.swordFlight) {
            SwordFlight.stop(var1, var3);
         }

         Cultivation.commit(var1, var3);
      }
   }

   @SubscribeEvent
   public static void onTrack(StartTracking var0) {
      if (var0.getTarget() instanceof ServerPlayer var1 && var0.getEntity() instanceof ServerPlayer var2) {
         CultivationData var5 = CultivationData.get(var1);
         if (var5.swordFlight) {
            Net.flightTo(var2, var1);
         }

         if (var5.meditating) {
            Net.meditationTo(var2, var1);
         }
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent var0) {
      if (var0.phase == Phase.END && var0.player instanceof ServerPlayer var1) {
         Cultivation.tick(var1);
      }
   }

   @SubscribeEvent
   public static void onHurt(LivingHurtEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         CultivationData var4 = CultivationData.get(var1);
         boolean var3 = var4.path == CultivationPath.BUDDHIST && var0.getAmount() < var1.getMaxHealth() * 0.1F;
         if (var4.meditating && !var3) {
            Cultivation.stopMeditation(var1, var4, "message.jalandao.meditate_broken");
            Cultivation.commit(var1, var4);
         }
      }
   }

   @SubscribeEvent
   public static void onDamage(LivingDamageEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         if (var0.getSource().getEntity() instanceof CultivatorEntity var4 && var4.isDueling(var1)) {
            float var5 = var1.getMaxHealth() * 0.3F;
            if (var1.getHealth() - var0.getAmount() > var5) {
               return;
            }

            var0.setAmount(Math.max(0.0F, var1.getHealth() - var5));
            var4.endDuel();
            if (!DuelManager.playerYielded(var1)) {
               Cultivation.say(var1, ChatFormatting.RED, "message.jalandao.duel.lose", var4.getDisplayName());
            }

            return;
         }
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent var0) {
      LivingEntity var1 = var0.getEntity();
      if (var1 instanceof ServerPlayer var4) {
         CultivationData var6 = CultivationData.get(var4);
         if (var6.tribulationLeft > 0) {
            Cultivation.say(var4, ChatFormatting.DARK_RED, "message.jalandao.tribulation_fail");
         }

         var6.progress = var6.progress * (var6.tribulationLeft > 0 ? 0.5 : 0.9);
         Cultivation.resetTransient(var4, var6);
         var6.save(var4);
      } else {
         if (var1 instanceof Enemy && var0.getSource().getEntity() instanceof ServerPlayer var2) {
            CultivationData var5 = CultivationData.get(var2);
            var5.addProgress(killProgress(var5, Math.min(200.0, (double)var1.getMaxHealth() * 0.6)));
            NpcQuests.onKill(var5);
            QuestBoard.onKill(var2);
            SectDuties.onKill(var5, var2.level().getGameTime());
            Cultivation.commit(var2, var5);
         }
      }
   }

   public static double killProgress(CultivationData var0, double var1) {
      double var3 = var1 * var0.root.speed() * var0.realm.gain;
      if (var0.path != null) {
         var3 *= var0.path.killGain;
      }

      if (var0.origin == Origin.PLAINS) {
         var3 *= 1.2;
      }

      return var3;
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent var0) {
      LivingEntity var1 = var0.getEntity();
      if (var1 instanceof Enemy && var0.getSource().getEntity() instanceof ServerPlayer var2) {
         float var5 = Math.min(1.0F, var1.getMaxHealth() / 200.0F);
         if (CultivationData.get(var2).origin == Origin.SWAMP) {
            var5 *= 1.5F;
         }

         if (var1.getRandom().nextFloat() < var5) {
            int var4 = var1.getMaxHealth() >= 150.0F ? 3 : 1;
            var0.getDrops()
               .add(
                  new ItemEntity(var1.level(), var1.getX(), var1.getY(), var1.getZ(), new ItemStack((ItemLike)ModContent.BEAST_CORE.get(), var4))
               );
         }
      }
   }

   @SubscribeEvent
   public static void onJump(LivingJumpEvent var0) {
      if (var0.getEntity() instanceof Player var1) {
         double var4 = var1.level().isClientSide ? Net.clientPower : CultivationData.get(var1).realm.power(CultivationData.get(var1).stage);
         if (var4 > 1.0 && var1.isSprinting()) {
            var1.setDeltaMovement(var1.getDeltaMovement().add(0.0, Math.min(0.35, (var4 - 1.0) * 0.1), 0.0));
         }
      }
   }

   @SubscribeEvent
   public static void onFall(LivingFallEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         CultivationData var5 = CultivationData.get(var1);
         double var3 = var5.realm.power(var5.stage);
         var0.setDistance((float)Math.max(0.0, (double)var0.getDistance() - var3 * 4.0));
      }
   }

   @SubscribeEvent
   public static void onCommands(RegisterCommandsEvent var0) {
      LiteralArgumentBuilder var1 = (LiteralArgumentBuilder)Commands.literal("ranah").requires(var0x -> var0x.hasPermission(2));

      for (Realm var5 : Realm.values()) {
         var1.then(
            ((LiteralArgumentBuilder)Commands.literal(var5.id()).executes(var1x -> setRealm(((CommandSourceStack)var1x.getSource()).getPlayerOrException(), var5, 0)))
               .then(
                  Commands.argument("lapis", IntegerArgumentType.integer(1, var5.stages()))
                     .executes(var1x -> setRealm(((CommandSourceStack)var1x.getSource()).getPlayerOrException(), var5, IntegerArgumentType.getInteger(var1x, "lapis") - 1))
               )
         );
      }

      LiteralArgumentBuilder var10 = (LiteralArgumentBuilder)Commands.literal("jalan").requires(var0x -> var0x.hasPermission(2));

      for (CultivationPath var6 : CultivationPath.values()) {
         var10.then(Commands.literal(var6.id()).executes(var1x -> {
            ServerPlayer var2 = ((CommandSourceStack)var1x.getSource()).getPlayerOrException();
            CultivationData var3 = CultivationData.get(var2);
            var3.path = var6;
            var3.technique = 0;
            Cultivation.commit(var2, var3);
            return 1;
         }));
      }

      LiteralArgumentBuilder var12 = (LiteralArgumentBuilder)Commands.literal("asal").requires(var0x -> var0x.hasPermission(2));

      for (Origin var7 : Origin.values()) {
         var12.then(Commands.literal(var7.id()).executes(var1x -> {
            ServerLevel var2 = ((CommandSourceStack)var1x.getSource()).getServer().overworld();
            SpawnSites.Result var3 = SpawnSites.create(var2, var7, var2.getSharedSpawnPos());
            ((CommandSourceStack)var1x.getSource()).sendSuccess(() -> Component.literal(var3.report(var7)), false);
            return 1;
         }));
      }

      LiteralArgumentBuilder var15 = (LiteralArgumentBuilder)Commands.literal("bos").requires(var0x -> var0x.hasPermission(2));

      for (BossKind var8 : BossKind.values()) {
         var15.then(Commands.literal(var8.id).executes(var1x -> {
            ServerPlayer var2 = ((CommandSourceStack)var1x.getSource()).getPlayerOrException();
            Vec3 var3 = var2.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
            BlockPos var4 = BlockPos.containing(var2.position().add(var3.scale(6.0)));
            return BossSummoning.summon(var2.serverLevel(), var4, var8, null, var2) ? 1 : 0;
         }));
      }

      LiteralArgumentBuilder var19 = (LiteralArgumentBuilder)Commands.literal("npc").requires(var0x -> var0x.hasPermission(2));
      var19.then(Commands.literal("semua").executes(var0x -> showAll(((CommandSourceStack)var0x.getSource()).getPlayerOrException())));

      for (NpcKind var9 : NpcKind.values()) {
         var19.then(Commands.literal(var9.id).executes(var1x -> {
            ServerPlayer var2 = ((CommandSourceStack)var1x.getSource()).getPlayerOrException();
            summonNpc(var2, var9, var2.position().add(forward(var2).scale(3.0)), false);
            return 1;
         }));
      }

      var0.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                                "kultivasi"
                                             )
                                             .then(
                                                Commands.literal("sekte")
                                                   .executes(
                                                      var0x -> {
                                                         CommandSourceStack var1x = (CommandSourceStack)var0x.getSource();
                                                         ServerLevel var2 = var1x.getServer().overworld();
                                                         ServerPlayer var3 = var1x.getPlayer();
                                                         int var4 = 0;

                                                         for (SectLayout.Place var6x : SectLayout.all(var2.getSeed())) {
                                                            boolean var7x = Arrays.stream(Sect.values())
                                                               .anyMatch(var1xx -> var1xx.starter && var1xx.title.equals(var6x.name()));
                                                            if (var7x || var3 == null || var1x.hasPermission(2) || SectBuilder.discovered(var2, var3, var6x)) {
                                                               var1x.sendSuccess(
                                                                  () -> Component.translatable(var6x.region().nameKey())
                                                                        .append(": " + var6x.name() + "  x=" + var6x.x() + " z=" + var6x.z()),
                                                                  false
                                                               );
                                                               var4++;
                                                            }
                                                         }

                                                         return var4;
                                                      }
                                                   )
                                             ))
                                          .then(Commands.literal("peta").executes(var0x -> {
                                             CommandSourceStack var1x = (CommandSourceStack)var0x.getSource();
                                             List var2 = MapPlan.SETTLEMENTS;

                                             for (MapPlan.Settlement var4 : var2) {
                                                if (var4.kind() != MapPlan.Kind.VILLAGE) {
                                                   var1x.sendSuccess(() -> Component.literal(var4.title() + "  x=" + var4.x() + " z=" + var4.z()), false);
                                                }
                                             }

                                             return var2.size();
                                          })))
                                       .then(
                                          Commands.literal("info")
                                             .executes(
                                                var0x -> {
                                                   ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                                                   CultivationData var2 = CultivationData.get(var1x);
                                                   var1x.sendSystemMessage(
                                                      Component.translatable(
                                                         "message.jalandao.info",
                                                         new Object[]{
                                                            Cultivation.rootName(var2.root),
                                                            Cultivation.realmName(var2.realm, var2.stage),
                                                            (int)var2.progress,
                                                            var2.needed(),
                                                            (int)var2.qi,
                                                            var2.maxQi()
                                                         }
                                                      )
                                                   );
                                                   var1x.sendSystemMessage(
                                                      Component.translatable(
                                                         "message.jalandao.info_marks", new Object[]{var2.markCount(), BossKind.values().length}
                                                      )
                                                   );
                                                   return 1;
                                                }
                                             )
                                       ))
                                    .then(((LiteralArgumentBuilder)Commands.literal("isi").requires(var0x -> var0x.hasPermission(2))).executes(var0x -> {
                                       ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                                       CultivationData var2 = CultivationData.get(var1x);
                                       var2.progress = (double)var2.needed();
                                       var2.qi = (double)var2.maxQi();
                                       Cultivation.commit(var1x, var2);
                                       return 1;
                                    })))
                                 .then(((LiteralArgumentBuilder)Commands.literal("akar").requires(var0x -> var0x.hasPermission(2))).executes(var0x -> {
                                    ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                                    CultivationData var2 = CultivationData.get(var1x);
                                    Cultivation.awaken(var1x, var2);
                                    Cultivation.commit(var1x, var2);
                                    return 1;
                                 })))
                              .then(Commands.literal("karakter").executes(var0x -> {
                                 CharacterCreation.open(((CommandSourceStack)var0x.getSource()).getPlayerOrException());
                                 return 1;
                              })))
                           .then(var10))
                        .then(var12))
                     .then(var1))
                  .then(var15))
               .then(var19)
         );
   }

   private static Vec3 forward(ServerPlayer var0) {
      return Vec3.directionFromRotation(0.0F, var0.getYRot());
   }

   private static void summonNpc(ServerPlayer var0, NpcKind var1, Vec3 var2, boolean var3) {
      CultivatorEntity var4 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var0.serverLevel());
      if (var4 != null) {
         float var5 = var0.getYRot() + 180.0F;
         var4.moveTo(var2.x, var2.y, var2.z, var5, 0.0F);
         var4.setYHeadRot(var5);
         var4.setYBodyRot(var5);
         var4.setKind(var1);
         var4.setNoAi(var3);
         var0.serverLevel().addFreshEntity(var4);
      }
   }

   private static int showAll(ServerPlayer var0) {
      Vec3 var1 = forward(var0);
      Vec3 var2 = new Vec3(-var1.z, 0.0, var1.x);
      NpcKind[] var3 = NpcKind.values();

      for (int var4 = 0; var4 < var3.length; var4++) {
         Vec3 var5 = var0.position()
            .add(var1.scale((double)(7 + var4 / 10 * 3)))
            .add(var2.scale(((double)(var4 % 10) - 4.5) * 1.5 + (double)(var4 / 10) * 0.75));
         summonNpc(var0, var3[var4], var5, true);
      }

      return var3.length;
   }

   private static int setRealm(ServerPlayer var0, Realm var1, int var2) {
      CultivationData var3 = CultivationData.get(var0);
      var3.realm = var1;
      var3.stage = var2;
      var3.progress = 0.0;
      var3.insight = 0.0;
      var3.tribulationLeft = 0;
      var3.qi = (double)var3.maxQi();
      Cultivation.applyAttributes(var0, var3);
      var0.setHealth(var0.getMaxHealth());
      Cultivation.commit(var0, var3);
      return 1;
   }
}

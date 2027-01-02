package com.mrlowpr.jalandao.network;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.alchemy.Alchemy;
import com.mrlowpr.jalandao.client.ClientHooks;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.combat.duel.DuelTerms;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
import com.mrlowpr.jalandao.cultivation.Techniques;
import com.mrlowpr.jalandao.guide.Guide;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.SectDuties;
import com.mrlowpr.jalandao.quest.QuestBoard;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkEvent.Context;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Net {
   private static final String VERSION = "8";
   private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(JalanDao.id("main"), () -> "8", "8"::equals, "8"::equals);
   public static volatile double clientPower;
   private static final int GUIDE_MAX = 200000;

   private Net() {
   }

   public static void register() {
      CHANNEL.registerMessage(
         0,
         Net.ActionPacket.class,
         (var0, var1) -> var1.writeEnum(var0.action()),
         var0 -> new Net.ActionPacket((Net.Action)var0.readEnum(Net.Action.class)),
         Net::handleAction,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(
         1,
         Net.SyncPacket.class,
         (var0, var1) -> var1.writeNbt(var0.data()),
         var0 -> new Net.SyncPacket(var0.readNbt()),
         Net::handleSync,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(2, Net.FlightPacket.class, (var0, var1) -> {
         var1.writeVarInt(var0.entityId());
         var1.writeBoolean(var0.flying());
      }, var0 -> new Net.FlightPacket(var0.readVarInt(), var0.readBoolean()), Net::handleFlight, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(3, Net.MeditationPacket.class, (var0, var1) -> {
         var1.writeVarInt(var0.entityId());
         var1.writeBoolean(var0.meditating());
      }, var0 -> new Net.MeditationPacket(var0.readVarInt(), var0.readBoolean()), Net::handleMeditation, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(
         4,
         Net.DialogPacket.class,
         (var0, var1) -> {
            var1.writeVarInt(var0.entityId());
            var1.writeVarInt(var0.kind());
            var1.writeVarInt(var0.line());
            var1.writeVarInt(var0.status());
            var1.writeVarInt(var0.step());
            var1.writeVarInt(var0.progress());
            var1.writeVarInt(var0.needed());
         },
         var0 -> new Net.DialogPacket(
               var0.readVarInt(), var0.readVarInt(), var0.readVarInt(), var0.readVarInt(), var0.readVarInt(), var0.readVarInt(), var0.readVarInt()
            ),
         Net::handleDialog,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         5,
         Net.NpcActionPacket.class,
         (var0, var1) -> {
            var1.writeVarInt(var0.entityId());
            var1.writeEnum(var0.action());
         },
         var0 -> new Net.NpcActionPacket(var0.readVarInt(), (NpcKind.Cap)var0.readEnum(NpcKind.Cap.class)),
         Net::handleNpcAction,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(
         6,
         Net.OpenCreationPacket.class,
         (var0, var1) -> var1.writeBoolean(var0.mayStay()),
         var0 -> new Net.OpenCreationPacket(var0.readBoolean()),
         Net::handleOpenCreation,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         7,
         Net.CreatePacket.class,
         (var0, var1) -> {
            var1.writeUtf(var0.fullName(), 64);
            var1.writeUtf(var0.nickname(), 64);
            var1.writeUtf(var0.path(), 32);
            var1.writeUtf(var0.sect(), 32);
            var1.writeUtf(var0.origin(), 32);
         },
         var0 -> new Net.CreatePacket(var0.readUtf(64), var0.readUtf(64), var0.readUtf(32), var0.readUtf(32), var0.readUtf(32)),
         Net::handleCreate,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(8, Net.CreationClosedPacket.class, (var0, var1) -> {
      }, var0 -> new Net.CreationClosedPacket(), Net::handleCreationClosed, Optional.of(NetworkDirection.PLAY_TO_SERVER));
      CHANNEL.registerMessage(
         9,
         Net.NamePacket.class,
         (var0, var1) -> {
            var1.writeUUID(var0.id());
            var1.writeUtf(var0.nickname(), 64);
            var1.writeEnum(var0.profile().title());
            var1.writeEnum(var0.profile().job());
         },
         var0 -> new Net.NamePacket(
               var0.readUUID(),
               var0.readUtf(64),
               new PlayerProfile((PlayerProfile.Title)var0.readEnum(PlayerProfile.Title.class), (PlayerProfile.Job)var0.readEnum(PlayerProfile.Job.class))
            ),
         Net::handleName,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         10,
         Net.SectPacket.class,
         (var0, var1) -> var1.writeEnum(var0.action()),
         var0 -> new Net.SectPacket((Net.SectAction)var0.readEnum(Net.SectAction.class)),
         Net::handleSect,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(
         11,
         Net.DuelOfferPacket.class,
         (var0, var1) -> {
            DuelTerms var2 = var0.terms();
            var1.writeVarInt(var0.entityId());
            var1.writeVarInt(var0.kind());
            var1.writeVarInt(var2.seconds());
            var1.writeVarInt(var2.yieldPercent());
            var1.writeBoolean(var2.rewardAvailable());
            var1.writeVarInt(var2.rewardProgress());
            var1.writeVarInt(var2.rewardStones());
            var1.writeVarInt(var2.penaltyProgress());
            var1.writeVarInt(var2.penaltyStones());
            var1.writeVarInt(var2.cooldownSeconds());
         },
         var0 -> new Net.DuelOfferPacket(
               var0.readVarInt(),
               var0.readVarInt(),
               new DuelTerms(
                  var0.readVarInt(),
                  var0.readVarInt(),
                  var0.readBoolean(),
                  var0.readVarInt(),
                  var0.readVarInt(),
                  var0.readVarInt(),
                  var0.readVarInt(),
                  var0.readVarInt()
               )
            ),
         Net::handleDuelOffer,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         12,
         Net.DuelAcceptPacket.class,
         (var0, var1) -> var1.writeVarInt(var0.entityId()),
         var0 -> new Net.DuelAcceptPacket(var0.readVarInt()),
         Net::handleDuelAccept,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(
         13,
         Net.GuidePacket.class,
         (var0, var1) -> var1.writeUtf(var0.json(), 200000),
         var0 -> new Net.GuidePacket(var0.readUtf(200000)),
         Net::handleGuide,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         14,
         Net.AlchemyPacket.class,
         (var0, var1) -> var1.writeNbt(var0.state()),
         var0 -> new Net.AlchemyPacket(var0.readNbt()),
         Net::handleAlchemy,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(15, Net.AlchemyActionPacket.class, (var0, var1) -> {
         var1.writeVarInt(var0.action());
         var1.writeVarInt(var0.value());
      }, var0 -> new Net.AlchemyActionPacket(var0.readVarInt(), var0.readVarInt()), Net::handleAlchemyAction, Optional.of(NetworkDirection.PLAY_TO_SERVER));
      CHANNEL.registerMessage(
         16,
         Net.BoardPacket.class,
         (var0, var1) -> var1.writeNbt(var0.state()),
         var0 -> new Net.BoardPacket(var0.readNbt()),
         Net::handleBoard,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(17, Net.BoardActionPacket.class, (var0, var1) -> {
         var1.writeVarInt(var0.action());
         var1.writeVarInt(var0.value());
      }, var0 -> new Net.BoardActionPacket(var0.readVarInt(), var0.readVarInt()), Net::handleBoardAction, Optional.of(NetworkDirection.PLAY_TO_SERVER));
   }

   public static void alchemy(ServerPlayer var0, CompoundTag var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), new Net.AlchemyPacket(var1));
   }

   public static void alchemyAction(int var0, int var1) {
      CHANNEL.sendToServer(new Net.AlchemyActionPacket(var0, var1));
   }

   public static void board(ServerPlayer var0, CompoundTag var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), new Net.BoardPacket(var1));
   }

   public static void boardAction(int var0, int var1) {
      CHANNEL.sendToServer(new Net.BoardActionPacket(var0, var1));
   }

   private static void handleAlchemy(Net.AlchemyPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.alchemy(var0.state())));
      var1.get().setPacketHandled(true);
   }

   private static void handleAlchemyAction(Net.AlchemyActionPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> {
         ServerPlayer var2 = ((Context)var1.get()).getSender();
         if (var2 != null && var2.isAlive() && !var2.isSpectator()) {
            Alchemy.act(var2, var0.action(), var0.value());
         }
      });
      var1.get().setPacketHandled(true);
   }

   private static void handleBoard(Net.BoardPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.board(var0.state())));
      var1.get().setPacketHandled(true);
   }

   private static void handleBoardAction(Net.BoardActionPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> {
         ServerPlayer var2 = ((Context)var1.get()).getSender();
         if (var2 != null && var2.isAlive() && !var2.isSpectator()) {
            QuestBoard.act(var2, var0.action(), var0.value());
         }
      });
      var1.get().setPacketHandled(true);
   }

   public static void duelOffer(ServerPlayer var0, Net.DuelOfferPacket var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), var1);
   }

   public static void duelAccept(int var0) {
      CHANNEL.sendToServer(new Net.DuelAcceptPacket(var0));
   }

   public static void guide(ServerPlayer var0, String var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), new Net.GuidePacket(var1));
   }

   private static void handleDuelOffer(Net.DuelOfferPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.duelOffer(var0)));
      var1.get().setPacketHandled(true);
   }

   private static void handleDuelAccept(Net.DuelAcceptPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> {
         ServerPlayer var2 = ((Context)var1.get()).getSender();
         if (var2 != null && var2.isAlive() && !var2.isSpectator()) {
            DuelManager.accept(var2, var0.entityId());
         }
      });
      var1.get().setPacketHandled(true);
   }

   private static void handleGuide(Net.GuidePacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.guide(var0.json())));
      var1.get().setPacketHandled(true);
   }

   public static void openCreation(ServerPlayer var0, boolean var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), new Net.OpenCreationPacket(var1));
   }

   public static void create(Net.CreatePacket var0) {
      CHANNEL.sendToServer(var0);
   }

   public static void creationClosed() {
      CHANNEL.sendToServer(new Net.CreationClosedPacket());
   }

   public static void sect(Net.SectAction var0) {
      CHANNEL.sendToServer(new Net.SectPacket(var0));
   }

   public static void name(ServerPlayer var0, CultivationData var1) {
      CHANNEL.send(PacketDistributor.ALL.noArg(), new Net.NamePacket(var0.getUUID(), var1.nickname, PlayerProfile.from(var1)));
   }

   public static void nameTo(ServerPlayer var0, UUID var1, CultivationData var2) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), new Net.NamePacket(var1, var2.nickname, PlayerProfile.from(var2)));
   }

   private static void handleOpenCreation(Net.OpenCreationPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.offerCreation(var0.mayStay())));
      var1.get().setPacketHandled(true);
   }

   private static void handleName(Net.NamePacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.name(var0)));
      var1.get().setPacketHandled(true);
   }

   private static void handleCreate(Net.CreatePacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> {
         ServerPlayer var2 = ((Context)var1.get()).getSender();
         if (var2 != null && var2.isAlive() && !var2.isSpectator()) {
            CharacterCreation.create(var2, var0.fullName(), var0.nickname(), var0.path(), var0.sect(), var0.origin());
         }
      });
      var1.get().setPacketHandled(true);
   }

   private static void handleCreationClosed(Net.CreationClosedPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> {
         ServerPlayer var1x = ((Context)var1.get()).getSender();
         if (var1x != null) {
            CharacterCreation.closed(var1x);
         }
      });
      var1.get().setPacketHandled(true);
   }

   private static void handleSect(Net.SectPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> {
         ServerPlayer var2 = ((Context)var1.get()).getSender();
         if (var2 != null && var2.isAlive() && !var2.isSpectator()) {
            switch (var0.action()) {
               case SUBMIT:
                  SectDuties.submit(var2);
                  break;
               case STIPEND:
                  SectDuties.stipend(var2);
            }
         }
      });
      var1.get().setPacketHandled(true);
   }

   public static void dialog(ServerPlayer var0, Net.DialogPacket var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), var1);
   }

   public static void npcAction(int var0, NpcKind.Cap var1) {
      CHANNEL.sendToServer(new Net.NpcActionPacket(var0, var1));
   }

   private static void handleDialog(Net.DialogPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.dialog(var0)));
      var1.get().setPacketHandled(true);
   }

   private static void handleNpcAction(Net.NpcActionPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> {
         ServerPlayer var2 = ((Context)var1.get()).getSender();
         if (var2 != null && var2.isAlive() && !var2.isSpectator()) {
            NpcInteraction.act(var2, var0.entityId(), var0.action());
         }
      });
      var1.get().setPacketHandled(true);
   }

   public static void send(Net.Action var0) {
      CHANNEL.sendToServer(new Net.ActionPacket(var0));
   }

   public static void sync(ServerPlayer var0, CultivationData var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), new Net.SyncPacket(var1.write()));
   }

   public static void flight(ServerPlayer var0, boolean var1) {
      CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> var0), new Net.FlightPacket(var0.getId(), var1));
   }

   public static void flightTo(ServerPlayer var0, ServerPlayer var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), new Net.FlightPacket(var1.getId(), true));
   }

   public static void meditation(ServerPlayer var0, boolean var1) {
      CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> var0), new Net.MeditationPacket(var0.getId(), var1));
   }

   public static void meditationTo(ServerPlayer var0, ServerPlayer var1) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> var0), new Net.MeditationPacket(var1.getId(), true));
   }

   private static void handleMeditation(Net.MeditationPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.meditation(var0.entityId(), var0.meditating())));
      var1.get().setPacketHandled(true);
   }

   private static void handleAction(Net.ActionPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> {
         ServerPlayer var2 = ((Context)var1.get()).getSender();
         if (var2 != null && var2.isAlive() && !var2.isSpectator()) {
            switch (var0.action()) {
               case MEDITATE:
                  Cultivation.toggleMeditation(var2);
                  break;
               case BREAKTHROUGH:
                  Cultivation.breakthrough(var2);
                  break;
               case CAST:
                  Techniques.cast(var2);
                  break;
               case CYCLE:
                  Techniques.cycle(var2);
                  break;
               case GUIDE:
                  Guide.open(var2);
            }
         }
      });
      var1.get().setPacketHandled(true);
   }

   private static void handleSync(Net.SyncPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.sync(var0.data())));
      var1.get().setPacketHandled(true);
   }

   private static void handleFlight(Net.FlightPacket var0, Supplier<Context> var1) {
      var1.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.flight(var0.entityId(), var0.flying())));
      var1.get().setPacketHandled(true);
   }

   public static enum Action {
      MEDITATE,
      BREAKTHROUGH,
      CAST,
      CYCLE,
      GUIDE;
   }

   public static record ActionPacket(Net.Action action) {
   }

   public static record AlchemyActionPacket(int action, int value) {
   }

   public static record AlchemyPacket(CompoundTag state) {
   }

   public static record BoardActionPacket(int action, int value) {
   }

   public static record BoardPacket(CompoundTag state) {
   }

   public static record CreatePacket(String fullName, String nickname, String path, String sect, String origin) {
   }

   public static record CreationClosedPacket() {
   }

   public static record DialogPacket(int entityId, int kind, int line, int status, int step, int progress, int needed) {
   }

   public static record DuelAcceptPacket(int entityId) {
   }

   public static record DuelOfferPacket(int entityId, int kind, DuelTerms terms) {
   }

   public static record FlightPacket(int entityId, boolean flying) {
   }

   public static record GuidePacket(String json) {
   }

   public static record MeditationPacket(int entityId, boolean meditating) {
   }

   public static record NamePacket(UUID id, String nickname, PlayerProfile profile) {
   }

   public static record NpcActionPacket(int entityId, NpcKind.Cap action) {
   }

   public static record OpenCreationPacket(boolean mayStay) {
   }

   public static enum SectAction {
      SUBMIT,
      STIPEND;
   }

   public static record SectPacket(Net.SectAction action) {
   }

   public static record SyncPacket(CompoundTag data) {
   }
}

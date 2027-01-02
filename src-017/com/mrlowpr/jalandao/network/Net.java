package com.mrlowpr.jalandao.network;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.alchemy.Alchemy;
import com.mrlowpr.jalandao.client.ClientHooks;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.combat.duel.DuelTerms;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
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
   private static final String VERSION = "7";
   private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(JalanDao.id("main"), () -> "7", "7"::equals, "7"::equals);
   public static volatile double clientPower;
   private static final int GUIDE_MAX = 200000;

   private Net() {
   }

   public static void register() {
      CHANNEL.registerMessage(
         0,
         Net.ActionPacket.class,
         (m, buf) -> buf.writeEnum(m.action()),
         buf -> new Net.ActionPacket((Net.Action)buf.readEnum(Net.Action.class)),
         Net::handleAction,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(
         1,
         Net.SyncPacket.class,
         (m, buf) -> buf.writeNbt(m.data()),
         buf -> new Net.SyncPacket(buf.readNbt()),
         Net::handleSync,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(2, Net.FlightPacket.class, (m, buf) -> {
         buf.writeVarInt(m.entityId());
         buf.writeBoolean(m.flying());
      }, buf -> new Net.FlightPacket(buf.readVarInt(), buf.readBoolean()), Net::handleFlight, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(3, Net.MeditationPacket.class, (m, buf) -> {
         buf.writeVarInt(m.entityId());
         buf.writeBoolean(m.meditating());
      }, buf -> new Net.MeditationPacket(buf.readVarInt(), buf.readBoolean()), Net::handleMeditation, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(
         4,
         Net.DialogPacket.class,
         (m, buf) -> {
            buf.writeVarInt(m.entityId());
            buf.writeVarInt(m.kind());
            buf.writeVarInt(m.line());
            buf.writeVarInt(m.status());
            buf.writeVarInt(m.step());
            buf.writeVarInt(m.progress());
            buf.writeVarInt(m.needed());
         },
         buf -> new Net.DialogPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()),
         Net::handleDialog,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         5,
         Net.NpcActionPacket.class,
         (m, buf) -> {
            buf.writeVarInt(m.entityId());
            buf.writeEnum(m.action());
         },
         buf -> new Net.NpcActionPacket(buf.readVarInt(), (NpcKind.Cap)buf.readEnum(NpcKind.Cap.class)),
         Net::handleNpcAction,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(
         6,
         Net.OpenCreationPacket.class,
         (m, buf) -> buf.writeBoolean(m.mayStay()),
         buf -> new Net.OpenCreationPacket(buf.readBoolean()),
         Net::handleOpenCreation,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         7,
         Net.CreatePacket.class,
         (m, buf) -> {
            buf.writeUtf(m.fullName(), 64);
            buf.writeUtf(m.nickname(), 64);
            buf.writeUtf(m.path(), 32);
            buf.writeUtf(m.sect(), 32);
            buf.writeUtf(m.origin(), 32);
         },
         buf -> new Net.CreatePacket(buf.readUtf(64), buf.readUtf(64), buf.readUtf(32), buf.readUtf(32), buf.readUtf(32)),
         Net::handleCreate,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(8, Net.CreationClosedPacket.class, (m, buf) -> {
      }, buf -> new Net.CreationClosedPacket(), Net::handleCreationClosed, Optional.of(NetworkDirection.PLAY_TO_SERVER));
      CHANNEL.registerMessage(9, Net.NamePacket.class, (m, buf) -> {
         buf.writeUUID(m.id());
         buf.writeUtf(m.nickname(), 64);
      }, buf -> new Net.NamePacket(buf.readUUID(), buf.readUtf(64)), Net::handleName, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(
         10,
         Net.SectPacket.class,
         (m, buf) -> buf.writeEnum(m.action()),
         buf -> new Net.SectPacket((Net.SectAction)buf.readEnum(Net.SectAction.class)),
         Net::handleSect,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(
         11,
         Net.DuelOfferPacket.class,
         (m, buf) -> {
            DuelTerms t = m.terms();
            buf.writeVarInt(m.entityId());
            buf.writeVarInt(m.kind());
            buf.writeVarInt(t.seconds());
            buf.writeVarInt(t.yieldPercent());
            buf.writeBoolean(t.rewardAvailable());
            buf.writeVarInt(t.rewardProgress());
            buf.writeVarInt(t.rewardStones());
            buf.writeVarInt(t.penaltyProgress());
            buf.writeVarInt(t.penaltyStones());
            buf.writeVarInt(t.cooldownSeconds());
         },
         buf -> new Net.DuelOfferPacket(
               buf.readVarInt(),
               buf.readVarInt(),
               new DuelTerms(
                  buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()
               )
            ),
         Net::handleDuelOffer,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         12,
         Net.DuelAcceptPacket.class,
         (m, buf) -> buf.writeVarInt(m.entityId()),
         buf -> new Net.DuelAcceptPacket(buf.readVarInt()),
         Net::handleDuelAccept,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
      CHANNEL.registerMessage(
         13,
         Net.GuidePacket.class,
         (m, buf) -> buf.writeUtf(m.json(), 200000),
         buf -> new Net.GuidePacket(buf.readUtf(200000)),
         Net::handleGuide,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         14,
         Net.AlchemyPacket.class,
         (m, buf) -> buf.writeNbt(m.state()),
         buf -> new Net.AlchemyPacket(buf.readNbt()),
         Net::handleAlchemy,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(15, Net.AlchemyActionPacket.class, (m, buf) -> {
         buf.writeVarInt(m.action());
         buf.writeVarInt(m.value());
      }, buf -> new Net.AlchemyActionPacket(buf.readVarInt(), buf.readVarInt()), Net::handleAlchemyAction, Optional.of(NetworkDirection.PLAY_TO_SERVER));
      CHANNEL.registerMessage(
         16,
         Net.BoardPacket.class,
         (m, buf) -> buf.writeNbt(m.state()),
         buf -> new Net.BoardPacket(buf.readNbt()),
         Net::handleBoard,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(17, Net.BoardActionPacket.class, (m, buf) -> {
         buf.writeVarInt(m.action());
         buf.writeVarInt(m.value());
      }, buf -> new Net.BoardActionPacket(buf.readVarInt(), buf.readVarInt()), Net::handleBoardAction, Optional.of(NetworkDirection.PLAY_TO_SERVER));
   }

   public static void alchemy(ServerPlayer player, CompoundTag state) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Net.AlchemyPacket(state));
   }

   public static void alchemyAction(int action, int value) {
      CHANNEL.sendToServer(new Net.AlchemyActionPacket(action, value));
   }

   public static void board(ServerPlayer player, CompoundTag state) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Net.BoardPacket(state));
   }

   public static void boardAction(int action, int value) {
      CHANNEL.sendToServer(new Net.BoardActionPacket(action, value));
   }

   private static void handleAlchemy(Net.AlchemyPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.alchemy(packet.state())));
      context.get().setPacketHandled(true);
   }

   private static void handleAlchemyAction(Net.AlchemyActionPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         ServerPlayer player = context.get().getSender();
         if (player != null && player.isAlive() && !player.isSpectator()) {
            Alchemy.act(player, packet.action(), packet.value());
         }
      });
      context.get().setPacketHandled(true);
   }

   private static void handleBoard(Net.BoardPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.board(packet.state())));
      context.get().setPacketHandled(true);
   }

   private static void handleBoardAction(Net.BoardActionPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         ServerPlayer player = context.get().getSender();
         if (player != null && player.isAlive() && !player.isSpectator()) {
            QuestBoard.act(player, packet.action(), packet.value());
         }
      });
      context.get().setPacketHandled(true);
   }

   public static void duelOffer(ServerPlayer player, Net.DuelOfferPacket packet) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
   }

   public static void duelAccept(int entityId) {
      CHANNEL.sendToServer(new Net.DuelAcceptPacket(entityId));
   }

   public static void guide(ServerPlayer player, String json) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Net.GuidePacket(json));
   }

   private static void handleDuelOffer(Net.DuelOfferPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.duelOffer(packet)));
      context.get().setPacketHandled(true);
   }

   private static void handleDuelAccept(Net.DuelAcceptPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         ServerPlayer player = context.get().getSender();
         if (player != null && player.isAlive() && !player.isSpectator()) {
            DuelManager.accept(player, packet.entityId());
         }
      });
      context.get().setPacketHandled(true);
   }

   private static void handleGuide(Net.GuidePacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.guide(packet.json())));
      context.get().setPacketHandled(true);
   }

   public static void openCreation(ServerPlayer player, boolean mayStay) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Net.OpenCreationPacket(mayStay));
   }

   public static void create(Net.CreatePacket packet) {
      CHANNEL.sendToServer(packet);
   }

   public static void creationClosed() {
      CHANNEL.sendToServer(new Net.CreationClosedPacket());
   }

   public static void sect(Net.SectAction action) {
      CHANNEL.sendToServer(new Net.SectPacket(action));
   }

   public static void name(ServerPlayer player, String nickname) {
      CHANNEL.send(PacketDistributor.ALL.noArg(), new Net.NamePacket(player.getUUID(), nickname));
   }

   public static void nameTo(ServerPlayer watcher, UUID id, String nickname) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> watcher), new Net.NamePacket(id, nickname));
   }

   private static void handleOpenCreation(Net.OpenCreationPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.offerCreation(packet.mayStay())));
      context.get().setPacketHandled(true);
   }

   private static void handleName(Net.NamePacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.name(packet.id(), packet.nickname())));
      context.get().setPacketHandled(true);
   }

   private static void handleCreate(Net.CreatePacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         ServerPlayer player = context.get().getSender();
         if (player != null && player.isAlive() && !player.isSpectator()) {
            CharacterCreation.create(player, packet.fullName(), packet.nickname(), packet.path(), packet.sect(), packet.origin());
         }
      });
      context.get().setPacketHandled(true);
   }

   private static void handleCreationClosed(Net.CreationClosedPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         ServerPlayer player = context.get().getSender();
         if (player != null) {
            CharacterCreation.closed(player);
         }
      });
      context.get().setPacketHandled(true);
   }

   private static void handleSect(Net.SectPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         ServerPlayer player = context.get().getSender();
         if (player != null && player.isAlive() && !player.isSpectator()) {
            switch (packet.action()) {
               case SUBMIT:
                  SectDuties.submit(player);
                  break;
               case STIPEND:
                  SectDuties.stipend(player);
            }
         }
      });
      context.get().setPacketHandled(true);
   }

   public static void dialog(ServerPlayer player, Net.DialogPacket packet) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
   }

   public static void npcAction(int entityId, NpcKind.Cap action) {
      CHANNEL.sendToServer(new Net.NpcActionPacket(entityId, action));
   }

   private static void handleDialog(Net.DialogPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.dialog(packet)));
      context.get().setPacketHandled(true);
   }

   private static void handleNpcAction(Net.NpcActionPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         ServerPlayer player = context.get().getSender();
         if (player != null && player.isAlive() && !player.isSpectator()) {
            NpcInteraction.act(player, packet.entityId(), packet.action());
         }
      });
      context.get().setPacketHandled(true);
   }

   public static void send(Net.Action action) {
      CHANNEL.sendToServer(new Net.ActionPacket(action));
   }

   public static void sync(ServerPlayer player, CultivationData data) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Net.SyncPacket(data.write()));
   }

   public static void flight(ServerPlayer player, boolean flying) {
      CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new Net.FlightPacket(player.getId(), flying));
   }

   public static void flightTo(ServerPlayer watcher, ServerPlayer flyer) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> watcher), new Net.FlightPacket(flyer.getId(), true));
   }

   public static void meditation(ServerPlayer player, boolean meditating) {
      CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new Net.MeditationPacket(player.getId(), meditating));
   }

   public static void meditationTo(ServerPlayer watcher, ServerPlayer meditator) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> watcher), new Net.MeditationPacket(meditator.getId(), true));
   }

   private static void handleMeditation(Net.MeditationPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.meditation(packet.entityId(), packet.meditating())));
      context.get().setPacketHandled(true);
   }

   private static void handleAction(Net.ActionPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> {
         ServerPlayer player = context.get().getSender();
         if (player != null && player.isAlive() && !player.isSpectator()) {
            switch (packet.action()) {
               case MEDITATE:
                  Cultivation.toggleMeditation(player);
                  break;
               case BREAKTHROUGH:
                  Cultivation.breakthrough(player);
                  break;
               case CAST:
                  Techniques.cast(player);
                  break;
               case CYCLE:
                  Techniques.cycle(player);
                  break;
               case GUIDE:
                  Guide.open(player);
            }
         }
      });
      context.get().setPacketHandled(true);
   }

   private static void handleSync(Net.SyncPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.sync(packet.data())));
      context.get().setPacketHandled(true);
   }

   private static void handleFlight(Net.FlightPacket packet, Supplier<Context> context) {
      context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.flight(packet.entityId(), packet.flying())));
      context.get().setPacketHandled(true);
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

   public static record NamePacket(UUID id, String nickname) {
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

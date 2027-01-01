package com.mrlowpr.jalandao.network;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.client.ClientHooks;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.combat.duel.DuelTerms;
import com.mrlowpr.jalandao.guide.Guide;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Techniques;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.SectDuties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import com.mrlowpr.jalandao.alchemy.Alchemy;
import com.mrlowpr.jalandao.quest.QuestBoard;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public final class Net {
    private static final String VERSION = "7";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            JalanDao.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    /** Dipakai client untuk menghitung lompatan; diisi dari paket sinkronisasi. */
    public static volatile double clientPower;

    public enum Action { MEDITATE, BREAKTHROUGH, CAST, CYCLE, GUIDE }

    public record ActionPacket(Action action) {}
    public record SyncPacket(CompoundTag data) {}
    public record FlightPacket(int entityId, boolean flying) {}
    public record MeditationPacket(int entityId, boolean meditating) {}
    public record DialogPacket(int entityId, int kind, int line, int status, int step, int progress, int needed) {}
    public record NpcActionPacket(int entityId, NpcKind.Cap action) {}
    public record OpenCreationPacket(boolean mayStay) {}
    public record CreatePacket(String fullName, String nickname, String path, String sect, String origin) {}
    public record CreationClosedPacket() {}
    public record NamePacket(UUID id, String nickname) {}
    public record SectPacket(SectAction action) {}

    public record DuelOfferPacket(int entityId, int kind, DuelTerms terms) {}
    public record DuelAcceptPacket(int entityId) {}
    public record GuidePacket(String json) {}
    public record AlchemyPacket(CompoundTag state) {}
    public record AlchemyActionPacket(int action, int value) {}
    public record BoardPacket(CompoundTag state) {}
    public record BoardActionPacket(int action, int value) {}

    public enum SectAction { SUBMIT, STIPEND }
    private static final int GUIDE_MAX = 200_000;

    private Net() {}

    public static void register() {
        CHANNEL.registerMessage(0, ActionPacket.class,
                (m, buf) -> buf.writeEnum(m.action()),
                buf -> new ActionPacket(buf.readEnum(Action.class)),
                Net::handleAction, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, SyncPacket.class,
                (m, buf) -> buf.writeNbt(m.data()),
                buf -> new SyncPacket(buf.readNbt()),
                Net::handleSync, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, FlightPacket.class,
                (FlightPacket m, FriendlyByteBuf buf) -> {
                    buf.writeVarInt(m.entityId());
                    buf.writeBoolean(m.flying());
                },
                buf -> new FlightPacket(buf.readVarInt(), buf.readBoolean()),
                Net::handleFlight, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(3, MeditationPacket.class,
                (MeditationPacket m, FriendlyByteBuf buf) -> {
                    buf.writeVarInt(m.entityId());
                    buf.writeBoolean(m.meditating());
                },
                buf -> new MeditationPacket(buf.readVarInt(), buf.readBoolean()),
                Net::handleMeditation, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4, DialogPacket.class,
                (DialogPacket m, FriendlyByteBuf buf) -> {
                    buf.writeVarInt(m.entityId());
                    buf.writeVarInt(m.kind());
                    buf.writeVarInt(m.line());
                    buf.writeVarInt(m.status());
                    buf.writeVarInt(m.step());
                    buf.writeVarInt(m.progress());
                    buf.writeVarInt(m.needed());
                },
                buf -> new DialogPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarInt()),
                Net::handleDialog, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(5, NpcActionPacket.class,
                (NpcActionPacket m, FriendlyByteBuf buf) -> {
                    buf.writeVarInt(m.entityId());
                    buf.writeEnum(m.action());
                },
                buf -> new NpcActionPacket(buf.readVarInt(), buf.readEnum(NpcKind.Cap.class)),
                Net::handleNpcAction, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(6, OpenCreationPacket.class,
                (OpenCreationPacket m, FriendlyByteBuf buf) -> buf.writeBoolean(m.mayStay()),
                buf -> new OpenCreationPacket(buf.readBoolean()),
                Net::handleOpenCreation, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(7, CreatePacket.class,
                (CreatePacket m, FriendlyByteBuf buf) -> {
                    buf.writeUtf(m.fullName(), 64);
                    buf.writeUtf(m.nickname(), 64);
                    buf.writeUtf(m.path(), 32);
                    buf.writeUtf(m.sect(), 32);
                    buf.writeUtf(m.origin(), 32);
                },
                buf -> new CreatePacket(buf.readUtf(64), buf.readUtf(64), buf.readUtf(32), buf.readUtf(32), buf.readUtf(32)),
                Net::handleCreate, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(8, CreationClosedPacket.class,
                (CreationClosedPacket m, FriendlyByteBuf buf) -> {},
                buf -> new CreationClosedPacket(),
                Net::handleCreationClosed, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(9, NamePacket.class,
                (NamePacket m, FriendlyByteBuf buf) -> {
                    buf.writeUUID(m.id());
                    buf.writeUtf(m.nickname(), 64);
                },
                buf -> new NamePacket(buf.readUUID(), buf.readUtf(64)),
                Net::handleName, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(10, SectPacket.class,
                (SectPacket m, FriendlyByteBuf buf) -> buf.writeEnum(m.action()),
                buf -> new SectPacket(buf.readEnum(SectAction.class)),
                Net::handleSect, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(11, DuelOfferPacket.class,
                (DuelOfferPacket m, FriendlyByteBuf buf) -> {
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
                buf -> new DuelOfferPacket(buf.readVarInt(), buf.readVarInt(), new DuelTerms(buf.readVarInt(), buf.readVarInt(),
                        buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt())),
                Net::handleDuelOffer, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(12, DuelAcceptPacket.class,
                (DuelAcceptPacket m, FriendlyByteBuf buf) -> buf.writeVarInt(m.entityId()),
                buf -> new DuelAcceptPacket(buf.readVarInt()),
                Net::handleDuelAccept, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(13, GuidePacket.class,
                (GuidePacket m, FriendlyByteBuf buf) -> buf.writeUtf(m.json(), GUIDE_MAX),
                buf -> new GuidePacket(buf.readUtf(GUIDE_MAX)),
                Net::handleGuide, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(14, AlchemyPacket.class,
                (AlchemyPacket m, FriendlyByteBuf buf) -> buf.writeNbt(m.state()),
                buf -> new AlchemyPacket(buf.readNbt()),
                Net::handleAlchemy, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(15, AlchemyActionPacket.class,
                (AlchemyActionPacket m, FriendlyByteBuf buf) -> {
                    buf.writeVarInt(m.action());
                    buf.writeVarInt(m.value());
                },
                buf -> new AlchemyActionPacket(buf.readVarInt(), buf.readVarInt()),
                Net::handleAlchemyAction, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(16, BoardPacket.class,
                (BoardPacket m, FriendlyByteBuf buf) -> buf.writeNbt(m.state()),
                buf -> new BoardPacket(buf.readNbt()),
                Net::handleBoard, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(17, BoardActionPacket.class,
                (BoardActionPacket m, FriendlyByteBuf buf) -> {
                    buf.writeVarInt(m.action());
                    buf.writeVarInt(m.value());
                },
                buf -> new BoardActionPacket(buf.readVarInt(), buf.readVarInt()),
                Net::handleBoardAction, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void alchemy(ServerPlayer player, CompoundTag state) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new AlchemyPacket(state));
    }

    public static void alchemyAction(int action, int value) {
        CHANNEL.sendToServer(new AlchemyActionPacket(action, value));
    }

    public static void board(ServerPlayer player, CompoundTag state) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BoardPacket(state));
    }

    public static void boardAction(int action, int value) {
        CHANNEL.sendToServer(new BoardActionPacket(action, value));
    }

    private static void handleAlchemy(AlchemyPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.alchemy(packet.state())));
        context.get().setPacketHandled(true);
    }

    private static void handleAlchemyAction(AlchemyActionPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            Alchemy.act(player, packet.action(), packet.value());
        });
        context.get().setPacketHandled(true);
    }

    private static void handleBoard(BoardPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.board(packet.state())));
        context.get().setPacketHandled(true);
    }

    private static void handleBoardAction(BoardActionPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            QuestBoard.act(player, packet.action(), packet.value());
        });
        context.get().setPacketHandled(true);
    }

    public static void duelOffer(ServerPlayer player, DuelOfferPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void duelAccept(int entityId) {
        CHANNEL.sendToServer(new DuelAcceptPacket(entityId));
    }

    public static void guide(ServerPlayer player, String json) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new GuidePacket(json));
    }

    private static void handleDuelOffer(DuelOfferPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.duelOffer(packet)));
        context.get().setPacketHandled(true);
    }

    private static void handleDuelAccept(DuelAcceptPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            DuelManager.accept(player, packet.entityId());
        });
        context.get().setPacketHandled(true);
    }

    private static void handleGuide(GuidePacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.guide(packet.json())));
        context.get().setPacketHandled(true);
    }

    public static void openCreation(ServerPlayer player, boolean mayStay) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenCreationPacket(mayStay));
    }

    public static void create(CreatePacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void creationClosed() {
        CHANNEL.sendToServer(new CreationClosedPacket());
    }

    public static void sect(SectAction action) {
        CHANNEL.sendToServer(new SectPacket(action));
    }

    public static void name(ServerPlayer player, String nickname) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new NamePacket(player.getUUID(), nickname));
    }

    public static void nameTo(ServerPlayer watcher, UUID id, String nickname) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> watcher), new NamePacket(id, nickname));
    }

    private static void handleOpenCreation(OpenCreationPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.offerCreation(packet.mayStay())));
        context.get().setPacketHandled(true);
    }

    private static void handleName(NamePacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.name(packet.id(), packet.nickname())));
        context.get().setPacketHandled(true);
    }

    private static void handleCreate(CreatePacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            CharacterCreation.create(player, packet.fullName(), packet.nickname(), packet.path(), packet.sect(), packet.origin());
        });
        context.get().setPacketHandled(true);
    }

    private static void handleCreationClosed(CreationClosedPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null) CharacterCreation.closed(player);
        });
        context.get().setPacketHandled(true);
    }

    private static void handleSect(SectPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            switch (packet.action()) {
                case SUBMIT -> SectDuties.submit(player);
                case STIPEND -> SectDuties.stipend(player);
            }
        });
        context.get().setPacketHandled(true);
    }

    public static void dialog(ServerPlayer player, DialogPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void npcAction(int entityId, NpcKind.Cap action) {
        CHANNEL.sendToServer(new NpcActionPacket(entityId, action));
    }

    private static void handleDialog(DialogPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.dialog(packet)));
        context.get().setPacketHandled(true);
    }

    private static void handleNpcAction(NpcActionPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            NpcInteraction.act(player, packet.entityId(), packet.action());
        });
        context.get().setPacketHandled(true);
    }

    public static void send(Action action) {
        CHANNEL.sendToServer(new ActionPacket(action));
    }

    public static void sync(ServerPlayer player, CultivationData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncPacket(data.write()));
    }

    public static void flight(ServerPlayer player, boolean flying) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new FlightPacket(player.getId(), flying));
    }

    public static void flightTo(ServerPlayer watcher, ServerPlayer flyer) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> watcher), new FlightPacket(flyer.getId(), true));
    }

    public static void meditation(ServerPlayer player, boolean meditating) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new MeditationPacket(player.getId(), meditating));
    }

    public static void meditationTo(ServerPlayer watcher, ServerPlayer meditator) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> watcher), new MeditationPacket(meditator.getId(), true));
    }

    private static void handleMeditation(MeditationPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.meditation(packet.entityId(), packet.meditating())));
        context.get().setPacketHandled(true);
    }

    private static void handleAction(ActionPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            switch (packet.action()) {
                case MEDITATE -> Cultivation.toggleMeditation(player);
                case BREAKTHROUGH -> Cultivation.breakthrough(player);
                case CAST -> Techniques.cast(player);
                case CYCLE -> Techniques.cycle(player);
                case GUIDE -> Guide.open(player);
            }
        });
        context.get().setPacketHandled(true);
    }

    private static void handleSync(SyncPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.sync(packet.data())));
        context.get().setPacketHandled(true);
    }

    private static void handleFlight(FlightPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.flight(packet.entityId(), packet.flying())));
        context.get().setPacketHandled(true);
    }
}

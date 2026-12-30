package com.mrlowpr.jalandao.network;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.client.ClientHooks;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Techniques;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.npc.NpcKind;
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

import java.util.Optional;
import java.util.function.Supplier;

public final class Net {
    private static final String VERSION = "3";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            JalanDao.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    /** Dipakai client untuk menghitung lompatan; diisi dari paket sinkronisasi. */
    public static volatile double clientPower;

    public enum Action { MEDITATE, BREAKTHROUGH, CAST, CYCLE }

    public record ActionPacket(Action action) {}
    public record SyncPacket(CompoundTag data) {}
    public record FlightPacket(int entityId, boolean flying) {}
    public record MeditationPacket(int entityId, boolean meditating) {}
    public record DialogPacket(int entityId, int kind, int line, int status, int step, int progress, int needed) {}
    public record NpcActionPacket(int entityId, NpcKind.Cap action) {}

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

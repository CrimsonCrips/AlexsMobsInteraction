package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.message.UrsaUpdateBossBarMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class AMIPacketHandler {

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            AlexsMobsInteraction.prefix("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    private static int id = 0;

    public static void register() {
        toClient(AlterPacket.class, AlterPacket::encode, AlterPacket::decode, AlterPacket::handle);
        toClient(StabilizedPacket.class, StabilizedPacket::encode, StabilizedPacket::decode, StabilizedPacket::handle);
        toClient(UrsaUpdateBossBarMessage.class, UrsaUpdateBossBarMessage::encode, UrsaUpdateBossBarMessage::decode, UrsaUpdateBossBarMessage::handle);
        toClient(ToastPacket.class, ToastPacket::encode, ToastPacket::decode, ToastPacket::handle);
        toServer(EagleBombPacket.class, EagleBombPacket::encode, EagleBombPacket::decode, EagleBombPacket::handle);
        toClient(MimicChatPacket.class, MimicChatPacket::encode, MimicChatPacket::decode, MimicChatPacket::handle);
        toClient(WelcomeToastPacket.class, WelcomeToastPacket::encode, WelcomeToastPacket::decode, WelcomeToastPacket::handle);
        toClient(PotooForecastPacket.class, PotooForecastPacket::encode, PotooForecastPacket::decode, PotooForecastPacket::handle);
        toClient(SingularityScreenPacket.class, SingularityScreenPacket::encode, SingularityScreenPacket::decode, SingularityScreenPacket::handle);
        toClient(AttachmentSyncPacket.class, AttachmentSyncPacket::encode, AttachmentSyncPacket::decode, AttachmentSyncPacket::handle);
    }

    private static <T> void toClient(Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> handler) {
        CHANNEL.registerMessage(id++, type, encoder, decoder, handler, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private static <T> void toServer(Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> handler) {
        CHANNEL.registerMessage(id++, type, encoder, decoder, handler, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToPlayersTrackingEntity(Entity entity, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), message);
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), message);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}

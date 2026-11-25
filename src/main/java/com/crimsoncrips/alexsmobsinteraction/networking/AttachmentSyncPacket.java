package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.client.AMIClientAttachmentSync;
import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import com.crimsoncrips.alexsmobsinteraction.server.attachment.AttachmentType;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record AttachmentSyncPacket(int entityId, List<Entry> entries) {

    public record Entry(String id, byte[] data) {
    }

    public static <T> Entry entry(AttachmentType<T> type, T value) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        type.syncCodec().encode(buf, value);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        buf.release();
        return new Entry(type.id(), bytes);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeVarInt(entries.size());
        for (Entry entry : entries) {
            buf.writeUtf(entry.id());
            buf.writeByteArray(entry.data());
        }
    }

    public static AttachmentSyncPacket decode(FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        int size = buf.readVarInt();
        List<Entry> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            entries.add(new Entry(buf.readUtf(), buf.readByteArray()));
        }
        return new AttachmentSyncPacket(entityId, entries);
    }

    public static void handle(AttachmentSyncPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> AMIClientAttachmentSync.apply(packet));
        context.get().setPacketHandled(true);
    }

    public static <T> void applyEntry(Entity entity, AttachmentType<T> type, byte[] data) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        T value = type.syncCodec().decode(buf);
        AMIAttachments.setLocal(entity, type, value);
    }
}

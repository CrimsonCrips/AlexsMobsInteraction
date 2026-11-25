package com.crimsoncrips.alexsmobsinteraction.client;

import com.crimsoncrips.alexsmobsinteraction.networking.AttachmentSyncPacket;
import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import com.crimsoncrips.alexsmobsinteraction.server.attachment.AttachmentType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class AMIClientAttachmentSync {

    public static void apply(AttachmentSyncPacket packet) {
        if (Minecraft.getInstance().level == null) {
            return;
        }
        Entity entity = Minecraft.getInstance().level.getEntity(packet.entityId());
        if (entity == null) {
            return;
        }
        for (AttachmentSyncPacket.Entry entry : packet.entries()) {
            AttachmentType<?> type = AMIAttachments.byId(entry.id());
            if (type != null && type.isSynced()) {
                AttachmentSyncPacket.applyEntry(entity, type, entry.data());
            }
        }
    }
}

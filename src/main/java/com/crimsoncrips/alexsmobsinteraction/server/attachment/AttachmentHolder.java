package com.crimsoncrips.alexsmobsinteraction.server.attachment;

import java.util.Map;

public interface AttachmentHolder {

    Map<AttachmentType<?>, Object> alexsMobsInteraction$getAttachments(boolean create);
}

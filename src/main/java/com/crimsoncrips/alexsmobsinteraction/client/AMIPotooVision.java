package com.crimsoncrips.alexsmobsinteraction.client;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class AMIPotooVision {

    private static final int FADE_TICKS = AMIUtils.seconds(10);

    public static boolean isActive(LivingEntity entity) {
        return remaining(entity) > 0L;
    }

    public static float getScale(LivingEntity entity, float partialTicks) {
        long remaining = remaining(entity);
        if (remaining <= 0L)
            return 0.0F;
        return remaining > FADE_TICKS ? 1.0F : 0.7F + Mth.sin(((float) remaining - partialTicks) * (float) Math.PI * 0.2F) * 0.3F;
    }

    private static long remaining(LivingEntity entity) {
        return AMIAttachments.getData(entity, AMIAttachments.POTOO_VISION_END) - entity.level().getGameTime();
    }
}

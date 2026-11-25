package com.crimsoncrips.alexsmobsinteraction.server;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.github.alexthe666.alexsmobs.entity.EntityMimicube;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class AMIMimicubeMitosis {

    public static final int DURATION = AMIUtils.seconds(1.5F);
    public static final int PINCH_TICKS = AMIUtils.seconds(0.9F);
    public static final float SPLIT_DISTANCE = 0.6F;
    private static final float SUCCESS_CHANCE = 0.2F;
    private static final float CHANCE_PER_FAIL = 0.1F;
    private static final double BOUNCE_UP = 0.4D;
    private static final double BOUNCE_OUT = 0.15D;

    public static boolean enabled() {
        return AlexsMobsInteraction.COMMON_CONFIG.MIMICUBE_MITOSIS_ENABLED.get();
    }

    public static boolean isSplitting(Entity mimicube) {
        return AMIAttachments.getData(mimicube, AMIAttachments.MITOSIS_START) != 0L;
    }

    public static float getAge(Entity mimicube, float partialTick) {
        long start = AMIAttachments.getData(mimicube, AMIAttachments.MITOSIS_START);
        return start == 0L ? -1.0F : mimicube.level().getGameTime() - start + partialTick;
    }

    public static Vec3 getSplitAxis(float bodyYaw) {
        float radians = bodyYaw * Mth.DEG_TO_RAD;
        return new Vec3(Mth.cos(radians), 0.0D, Mth.sin(radians));
    }

    public static void start(EntityMimicube mimicube) {
        float chance = SUCCESS_CHANCE + CHANCE_PER_FAIL * AMIAttachments.getData(mimicube, AMIAttachments.MITOSIS_FAILS);
        AMIAttachments.setData(mimicube, AMIAttachments.MITOSIS_SUCCESS, mimicube.getRandom().nextFloat() < chance);
        AMIAttachments.setData(mimicube, AMIAttachments.MITOSIS_START, mimicube.level().getGameTime());
        if (!mimicube.isNoAi()) {
            mimicube.setNoAi(true);
            AMIAttachments.setData(mimicube, AMIAttachments.MITOSIS_FROZE, true);
        }
        mimicube.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 0.6F);
    }

    public static void tick(EntityMimicube mimicube) {
        if (!isSplitting(mimicube)) {
            if (AMIAttachments.getData(mimicube, AMIAttachments.MITOSIS_FROZE))
                unfreeze(mimicube);
            return;
        }
        if (getAge(mimicube, 0.0F) < DURATION)
            return;
        boolean success = AMIAttachments.getData(mimicube, AMIAttachments.MITOSIS_SUCCESS);
        AMIAttachments.setData(mimicube, AMIAttachments.MITOSIS_START, 0L);
        AMIAttachments.setData(mimicube, AMIAttachments.MITOSIS_SUCCESS, false);
        unfreeze(mimicube);
        if (success && mimicube.level() instanceof ServerLevel level) {
            AMIAttachments.setData(mimicube, AMIAttachments.MITOSIS_FAILS, 0);
            split(level, mimicube);
        } else {
            AMIAttachments.setData(mimicube, AMIAttachments.MITOSIS_FAILS, AMIAttachments.getData(mimicube, AMIAttachments.MITOSIS_FAILS) + 1);
            mimicube.playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.0F, 1.2F);
        }
    }

    private static void unfreeze(EntityMimicube mimicube) {
        mimicube.setNoAi(false);
        AMIAttachments.setData(mimicube, AMIAttachments.MITOSIS_FROZE, false);
    }

    private static void split(ServerLevel level, EntityMimicube mimicube) {
        EntityMimicube daughter = AMEntityRegistry.MIMICUBE.get().create(level);
        if (daughter == null)
            return;
        Vec3 axis = getSplitAxis(mimicube.yBodyRot);
        Vec3 center = mimicube.position();
        Vec3 left = center.subtract(axis.scale(SPLIT_DISTANCE));
        Vec3 right = center.add(axis.scale(SPLIT_DISTANCE));
        daughter.moveTo(right.x, right.y, right.z, mimicube.getYRot(), 0.0F);
        daughter.yBodyRot = mimicube.yBodyRot;
        daughter.yHeadRot = mimicube.yHeadRot;
        daughter.finalizeSpawn(level, level.getCurrentDifficultyAt(daughter.blockPosition()), MobSpawnType.BREEDING, null, null);
        mimicube.moveTo(left.x, left.y, left.z, mimicube.getYRot(), mimicube.getXRot());
        level.addFreshEntity(daughter);
        mimicube.setDeltaMovement(axis.scale(-BOUNCE_OUT).add(0.0D, BOUNCE_UP, 0.0D));
        daughter.setDeltaMovement(axis.scale(BOUNCE_OUT).add(0.0D, BOUNCE_UP, 0.0D));
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(AMItemRegistry.MIMICREAM.get())), center.x, center.y + 0.45D, center.z, 20, 0.4D, 0.3D, 0.4D, 0.08D);
        mimicube.playSound(SoundEvents.SLIME_JUMP, 1.0F, 0.8F);
        mimicube.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 1.3F);
    }
}

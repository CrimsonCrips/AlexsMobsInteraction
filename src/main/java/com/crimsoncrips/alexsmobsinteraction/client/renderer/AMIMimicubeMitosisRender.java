package com.crimsoncrips.alexsmobsinteraction.client.renderer;

import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import com.crimsoncrips.alexsmobsinteraction.server.AMIMimicubeMitosis;
import com.github.alexthe666.alexsmobs.entity.EntityMimicube;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class AMIMimicubeMitosisRender {

    public static boolean renderingLobe;

    private static float smooth(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    private static float pinchProgress(float age) {
        return Mth.clamp((age - AMIMimicubeMitosis.PINCH_TICKS) / (AMIMimicubeMitosis.DURATION - AMIMimicubeMitosis.PINCH_TICKS), 0.0F, 1.0F);
    }

    public static boolean isSplittingApart(EntityMimicube mimicube, float partialTick) {
        float age = AMIMimicubeMitosis.getAge(mimicube, partialTick);
        return age >= AMIMimicubeMitosis.PINCH_TICKS && age < AMIMimicubeMitosis.DURATION && AMIAttachments.getData(mimicube, AMIAttachments.MITOSIS_SUCCESS);
    }

    public static Vec3 getLobeOffset(EntityMimicube mimicube, float partialTick) {
        float age = AMIMimicubeMitosis.getAge(mimicube, partialTick);
        float distance = Mth.lerp(smooth(pinchProgress(age)), 0.2F, AMIMimicubeMitosis.SPLIT_DISTANCE);
        return AMIMimicubeMitosis.getSplitAxis(Mth.rotLerp(partialTick, mimicube.yBodyRotO, mimicube.yBodyRot)).scale(distance);
    }

    public static void applyScale(EntityMimicube mimicube, PoseStack poseStack, float partialTick) {
        float age = AMIMimicubeMitosis.getAge(mimicube, partialTick);
        if (age < 0.0F || age >= AMIMimicubeMitosis.DURATION)
            return;
        float stretch;
        if (age < AMIMimicubeMitosis.PINCH_TICKS) {
            float elongate = smooth(age / AMIMimicubeMitosis.PINCH_TICKS);
            stretch = elongate + 0.09F * Mth.sin(age * 1.6F) * elongate;
        } else if (renderingLobe) {
            float split = smooth(pinchProgress(age));
            float bounce = Mth.sin(split * Mth.PI) * 0.12F;
            poseStack.scale(Mth.lerp(split, 0.95F, 1.0F), Mth.lerp(split, 0.7F, 1.0F) + bounce, Mth.lerp(split, 0.9F, 1.0F));
            return;
        } else {
            float settle = pinchProgress(age);
            stretch = (float) (Math.exp(-5.0F * settle) * Math.cos(10.0F * settle)) * (1.0F - settle);
        }
        poseStack.scale(1.0F + 0.45F * stretch, 1.0F - 0.3F * stretch, 1.0F - 0.1F * stretch);
    }
}

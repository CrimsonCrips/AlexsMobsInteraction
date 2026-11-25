package com.crimsoncrips.alexsmobsinteraction.client.particle;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.server.AMIPotooForecast;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class PotooForecastParticle extends Particle {

    public static final ResourceLocation RAIN_TEXTURE = MissingTextureAtlasSprite.getLocation();
    public static final ResourceLocation THUNDER_TEXTURE = MissingTextureAtlasSprite.getLocation();

    private static final float SIZE = 0.3F;
    private static final int LIFETIME = AMIUtils.seconds(3);
    private static final int POP_IN_TICKS = AMIUtils.seconds(0.25F);
    private static final int SHRINK_TICKS = AMIUtils.seconds(0.5F);
    private static final double LAUNCH_SPEED = 0.12D;
    private static final double LAUNCH_LIFT = 0.06D;
    private static final double DRAG = 0.85D;
    private static final double HOVER_SPEED = 0.008D;
    private static final double MOUTH_HEIGHT = 0.75D;
    private static final double MOUTH_FORWARD = 0.5D;

    private final ResourceLocation texture;
    private float scale;
    private float prevScale;

    public PotooForecastParticle(ClientLevel level, double x, double y, double z, Vec3 facing, ResourceLocation texture) {
        super(level, x, y, z);
        this.texture = texture;
        this.lifetime = LIFETIME;
        this.hasPhysics = false;
        this.xd = facing.x * LAUNCH_SPEED;
        this.yd = LAUNCH_LIFT;
        this.zd = facing.z * LAUNCH_SPEED;
    }

    public static void spawnFromMouth(int entityId, int forecast) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null)
            return;
        Entity entity = level.getEntity(entityId);
        if (entity == null)
            return;
        float yaw = entity instanceof LivingEntity living ? living.getYHeadRot() : entity.getYRot();
        Vec3 facing = Vec3.directionFromRotation(0.0F, yaw);
        Vec3 mouth = entity.position().add(facing.scale(entity.getBbWidth() * MOUTH_FORWARD)).add(0.0D, entity.getBbHeight() * MOUTH_HEIGHT, 0.0D);
        ResourceLocation texture = forecast == AMIPotooForecast.THUNDER ? THUNDER_TEXTURE : RAIN_TEXTURE;
        Minecraft.getInstance().particleEngine.add(new PotooForecastParticle(level, mouth.x, mouth.y, mouth.z, facing, texture));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.prevScale = this.scale;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.xd *= DRAG;
        this.zd *= DRAG;
        this.yd = Mth.lerp(0.15D, this.yd, HOVER_SPEED);
        this.move(this.xd, this.yd, this.zd);
        if (this.age <= POP_IN_TICKS) {
            float progress = this.age / (float) POP_IN_TICKS;
            float overshoot = 1.70158F;
            float eased = progress - 1;
            this.scale = 1 + (overshoot + 1) * eased * eased * eased + overshoot * eased * eased;
        } else {
            this.scale = Mth.clamp((this.lifetime - this.age) / (float) SHRINK_TICKS, 0.0F, 1.0F);
        }
    }

    @Override
    public void render(VertexConsumer consumer, Camera camera, float partialTicks) {
        if (this.texture == null)
            return;
        float size = Mth.lerp(partialTicks, this.prevScale, this.scale) * SIZE;
        if (size <= 0.0F)
            return;
        Vec3 cameraPos = camera.getPosition();
        PoseStack poseStack = new PoseStack();
        poseStack.translate(Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x, Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y, Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z);
        poseStack.mulPose(camera.rotation());
        poseStack.scale(size, size, size);
        Matrix4f pose = poseStack.last().pose();
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucent(this.texture));
        vertex(buffer, pose, 1.0F, -1.0F, 1.0F, 1.0F);
        vertex(buffer, pose, 1.0F, 1.0F, 1.0F, 0.0F);
        vertex(buffer, pose, -1.0F, 1.0F, 0.0F, 0.0F);
        vertex(buffer, pose, -1.0F, -1.0F, 0.0F, 1.0F);
        bufferSource.endBatch();
    }

    private static void vertex(VertexConsumer buffer, Matrix4f pose, float x, float y, float u, float v) {
        buffer.vertex(pose, x, y, 0.0F).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }
}

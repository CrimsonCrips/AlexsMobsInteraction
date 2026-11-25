package com.crimsoncrips.alexsmobsinteraction.client.particle;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SleepZParticle extends Particle {

    private static final FormattedCharSequence LETTER = FormattedCharSequence.forward("z", Style.EMPTY);
    private static final int TEXT_COLOR = 0xE3EEFF;
    private static final int OUTLINE_COLOR = 0x2B3245;
    private static final float TEXT_SCALE = 0.03F;
    private static final int LIFETIME = AMIUtils.seconds(2.2F);
    private static final int SHRINK_TICKS = AMIUtils.seconds(0.4F);
    private static final double RISE_SPEED = 0.018D;
    private static final double SWAY = 0.012D;

    private final float phase;
    private float scale;
    private float prevScale;

    public SleepZParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.lifetime = LIFETIME;
        this.hasPhysics = false;
        this.phase = level.random.nextFloat() * Mth.TWO_PI;
    }

    public static void spawn(Vec3 position) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null)
            Minecraft.getInstance().particleEngine.add(new SleepZParticle(level, position.x, position.y, position.z));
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
        float sway = Mth.sin(this.age * 0.15F + this.phase);
        this.move(sway * SWAY, RISE_SPEED, Mth.cos(this.age * 0.15F + this.phase) * SWAY);
        float grow = 0.55F + 0.65F * Math.min(1.0F, this.age / (float) (this.lifetime - SHRINK_TICKS));
        this.scale = grow * Mth.clamp((this.lifetime - this.age) / (float) SHRINK_TICKS, 0.0F, 1.0F);
    }

    @Override
    public void render(VertexConsumer consumer, Camera camera, float partialTicks) {
        float size = Mth.lerp(partialTicks, this.prevScale, this.scale) * TEXT_SCALE;
        if (size <= 0.0F)
            return;
        Vec3 cameraPos = camera.getPosition();
        PoseStack poseStack = new PoseStack();
        poseStack.translate(Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x, Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y, Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z);
        poseStack.mulPose(camera.rotation());
        poseStack.scale(size, -size, size);
        Font font = Minecraft.getInstance().font;
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        font.drawInBatch8xOutline(LETTER, -font.width(LETTER) / 2.0F, -font.lineHeight / 2.0F, TEXT_COLOR, OUTLINE_COLOR, poseStack.last().pose(), bufferSource, LightTexture.FULL_BRIGHT);
        bufferSource.endBatch();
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

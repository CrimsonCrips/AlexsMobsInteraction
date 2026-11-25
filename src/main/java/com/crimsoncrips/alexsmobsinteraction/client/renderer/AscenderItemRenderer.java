package com.crimsoncrips.alexsmobsinteraction.client.renderer;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.pipeline.VertexConsumerWrapper;

@OnlyIn(Dist.CLIENT)
public class AscenderItemRenderer extends BlockEntityWithoutLevelRenderer {

    public static final ResourceLocation STATIC_MODEL = AlexsMobsInteraction.prefix("item/ascender_static");
    public static final ResourceLocation BORDER_MODEL = AlexsMobsInteraction.prefix("item/ascender_border");
    private static final float BORDER_DEPTH_SCALE = 1.02F;
    private static final float STATIC_ZOOM = 1.0F;

    private static AscenderItemRenderer instance;

    public AscenderItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(STATIC_MODEL);
        event.register(BORDER_MODEL);
    }

    public static AscenderItemRenderer getInstance() {
        if (instance == null) {
            instance = new AscenderItemRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        ModelManager modelManager = Minecraft.getInstance().getModelManager();
        BakedModel staticModel = modelManager.getModel(STATIC_MODEL);
        BakedModel borderModel = modelManager.getModel(BORDER_MODEL);

        itemRenderer.renderModelLists(staticModel, stack, packedLight, packedOverlay, poseStack, buffer.getBuffer(Sheets.cutoutBlockSheet()));
        if (!AlexsMobsInteraction.CLIENT_CONFIG.PHOTOSENSITIVITY_ENABLED.get()) {
            itemRenderer.renderModelLists(staticModel, stack, packedLight, packedOverlay, poseStack, new SpriteLocalUvConsumer(buffer.getBuffer(AMRenderTypes.STATIC_ENTITY), staticModel.getParticleIcon(), STATIC_ZOOM));
        }

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(1.0F, 1.0F, BORDER_DEPTH_SCALE);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        itemRenderer.renderModelLists(borderModel, stack, packedLight, packedOverlay, poseStack, buffer.getBuffer(Sheets.cutoutBlockSheet()));
        poseStack.popPose();
    }

    private static class SpriteLocalUvConsumer extends VertexConsumerWrapper {
        private final TextureAtlasSprite sprite;
        private final float zoom;

        private SpriteLocalUvConsumer(VertexConsumer parent, TextureAtlasSprite sprite, float zoom) {
            super(parent);
            this.sprite = sprite;
            this.zoom = zoom;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            float localU = (u - this.sprite.getU0()) / (this.sprite.getU1() - this.sprite.getU0());
            float localV = (v - this.sprite.getV0()) / (this.sprite.getV1() - this.sprite.getV0());
            return super.uv(localU * this.zoom, localV * this.zoom);
        }
    }
}

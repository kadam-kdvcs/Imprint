package org.kdvcs.imprint.compat.jei.multiblock;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class BakedModelPreviewRenderer {

    private BakedModelPreviewRenderer() {
    }

    public static void render(
            PoseStack poseStack,
            ResourceLocation modelLocation,
            int centerX,
            int centerY,
            float scale,
            float rotationX,
            float rotationY
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        BlockRenderDispatcher blockRenderer = minecraft.getBlockRenderer();

        var model = minecraft.getModelManager().getModel(modelLocation);
        BlockState dummyState = Blocks.AIR.defaultBlockState();

        MultiBufferSource.BufferSource bufferSource =
                minecraft.renderBuffers().bufferSource();

        RenderSystem.enableDepthTest();

        poseStack.pushPose();
        try {
            poseStack.translate(centerX, centerY, 120.0F);

            poseStack.scale(scale, -scale, scale);

            poseStack.mulPose(Axis.XP.rotationDegrees(rotationX));
            poseStack.mulPose(Axis.YP.rotationDegrees(rotationY));

            poseStack.translate(-0.5F, -0.5F, -0.5F);

            blockRenderer.getModelRenderer().renderModel(
                    poseStack.last(),
                    bufferSource.getBuffer(RenderType.cutout()),
                    dummyState,
                    model,
                    1.0F,
                    1.0F,
                    1.0F,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY
            );

            bufferSource.endBatch();
        } finally {
            poseStack.popPose();
        }

        RenderSystem.disableDepthTest();
    }
}
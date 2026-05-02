package org.kdvcs.imprint.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.blockentity.component.KnowledgeCrystalBlockEntity;

public class KnowledgeCrystalRenderer implements BlockEntityRenderer<KnowledgeCrystalBlockEntity> {

    private static final ResourceLocation GLOW_MODEL =
            new ResourceLocation(Imprint.MODID, "block/knowledge_crystal_glow");

    private final BlockRenderDispatcher blockRenderer;

    public KnowledgeCrystalRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(
            KnowledgeCrystalBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        float ratio = be.getCharge() / (float) be.getMaxCharge();

        if (ratio <= 0.0F) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        BakedModel glowModel = minecraft.getModelManager().getModel(GLOW_MODEL);

        long gameTime = be.getLevel() == null ? 0L : be.getLevel().getGameTime();
        float time = gameTime + partialTick;

        float pulse = 0.85F + 0.15F * (float) Math.sin(time * 0.12F);

        float alpha = clamp(0.20F + ratio * 0.65F, 0.0F, 0.85F) * pulse;

        float r = lerp(0.35F, 0.75F, ratio);
        float g = lerp(0.15F, 0.35F, ratio);
        float b = lerp(0.55F, 1.00F, ratio);

        int light = LightTexture.FULL_BRIGHT;

        poseStack.pushPose();
        try {
            poseStack.translate(0.5D, 0.0D, 0.5D);

            float scale = 1.0F + ratio * 0.035F;
            poseStack.scale(scale, scale, scale);

            poseStack.translate(-0.5D, 0.0D, -0.5D);

            BlockState dummyState = Blocks.AIR.defaultBlockState();

            blockRenderer.getModelRenderer().renderModel(
                    poseStack.last(),
                    buffer.getBuffer(RenderType.translucent()),
                    dummyState,
                    glowModel,
                    r,
                    g,
                    b,
                    light,
                    packedOverlay
            );
        } finally {
            poseStack.popPose();
        }
    }

    private static float lerp(float from, float to, float t) {
        return from + (to - from) * clamp(t, 0.0F, 1.0F);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
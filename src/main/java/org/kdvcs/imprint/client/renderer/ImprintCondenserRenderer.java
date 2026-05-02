package org.kdvcs.imprint.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.block.machine.ImprintCondenserBlock;
import org.kdvcs.imprint.blockentity.multiblock.ImprintCondenserBlockEntity;
import org.kdvcs.imprint.client.sound.ClientCondenserSoundManager;
import org.kdvcs.imprint.init.ModBlocks;

public class ImprintCondenserRenderer implements BlockEntityRenderer<ImprintCondenserBlockEntity> {

    private final BlockRenderDispatcher blockRenderer;

    public ImprintCondenserRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(ImprintCondenserBlockEntity be,
                       float partialTick,
                       PoseStack poseStack,
                       MultiBufferSource buffer,
                       int packedLight,
                       int packedOverlay) {

        BlockState condenserState = be.getBlockState();

        if (!condenserState.hasProperty(ImprintCondenserBlock.FORMED)
                || !condenserState.getValue(ImprintCondenserBlock.FORMED)) {
            return;
        }

        if (condenserState.hasProperty(ImprintCondenserBlock.WORKING)
                && condenserState.getValue(ImprintCondenserBlock.WORKING)) {
            ClientCondenserSoundManager.playIfNeeded(be);
        }

        Level level = be.getLevel();

        if (level == null) {
            return;
        }

        BlockState visualState = ModBlocks.MACHINE_CASING.get().defaultBlockState();

        for (var entry : ImprintCondenserBlockEntity.STRUCTURE.blocks().entrySet()) {
            BlockPos offset = be.rotateOffset(entry.getKey());

            poseStack.pushPose();

            poseStack.translate(offset.getX(), offset.getY(), offset.getZ());

            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.scale(1.002f, 1.002f, 1.002f);
            poseStack.translate(-0.5, -0.5, -0.5);

            blockRenderer.renderSingleBlock(
                    visualState,
                    poseStack,
                    buffer,
                    0x00F000F0,
                    packedOverlay
            );

            poseStack.popPose();
        }
    }

}
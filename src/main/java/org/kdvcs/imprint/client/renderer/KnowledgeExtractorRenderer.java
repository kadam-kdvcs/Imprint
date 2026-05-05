package org.kdvcs.imprint.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.block.machine.base.AbstractMultiblockMachineBlock;
import org.kdvcs.imprint.blockentity.interface_node.InterfaceMode;
import org.kdvcs.imprint.blockentity.interface_node.StructureInterfaceNodeBlockEntity;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;
import org.kdvcs.imprint.client.ClientModelEvents;
import org.kdvcs.imprint.client.sound.ClientKnowledgeExtractorSoundManager;
import org.kdvcs.imprint.init.ModBlocks;

public class KnowledgeExtractorRenderer implements BlockEntityRenderer<KnowledgeExtractorBlockEntity> {

    private final BlockRenderDispatcher blockRenderer;
    private final BakedModel ventModel;
    private final BakedModel inputInterfaceModel;
    private final BakedModel outputInterfaceModel;

    public KnowledgeExtractorRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();

        this.ventModel = Minecraft.getInstance()
                .getModelManager()
                .getModel(ClientModelEvents.EXPERIENCE_VENT_OVERLAY);

        this.inputInterfaceModel = Minecraft.getInstance()
                .getModelManager()
                .getModel(ClientModelEvents.KNOWLEDGE_EXTRACTOR_INPUT_OVERLAY);

        this.outputInterfaceModel = Minecraft.getInstance()
                .getModelManager()
                .getModel(ClientModelEvents.KNOWLEDGE_EXTRACTOR_OUTPUT_OVERLAY);
    }

    @Override
    public void render(
            KnowledgeExtractorBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = be.getBlockState();

        boolean formedByState = state.hasProperty(AbstractMultiblockMachineBlock.FORMED)
                && state.getValue(AbstractMultiblockMachineBlock.FORMED);

        if (!formedByState && !be.isFormed()) {
            return;
        }

        boolean working = state.hasProperty(AbstractMultiblockMachineBlock.WORKING)
                && state.getValue(AbstractMultiblockMachineBlock.WORKING);

        if (working) {
            ClientKnowledgeExtractorSoundManager.playIfNeeded(be);
        }

        BlockState visualState = working
                ? ModBlocks.KNOWLEDGE_EXTRACTOR_FORMED_WORKING.get().defaultBlockState()
                : ModBlocks.KNOWLEDGE_EXTRACTOR_FORMED.get().defaultBlockState();

        poseStack.pushPose();
        try {
            rotateToFacing(state, poseStack);

            blockRenderer.renderSingleBlock(
                    visualState,
                    poseStack,
                    buffer,
                    0x00F000F0,
                    packedOverlay
            );
        } finally {
            poseStack.popPose();
        }

        renderVentOverlay(be, poseStack, buffer, packedOverlay);
        renderInterfaceOverlay(be, poseStack, buffer, packedOverlay);
    }

    private void renderVentOverlay(
            KnowledgeExtractorBlockEntity be,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedOverlay
    ) {
        if (be.getLevel() == null) return;

        for (BlockPos offset : be.getRotatedVentOffsets()) {
            poseStack.pushPose();
            try {
                poseStack.translate(
                        offset.getX(),
                        offset.getY(),
                        offset.getZ()
                );

                blockRenderer.getModelRenderer().renderModel(
                        poseStack.last(),
                        buffer.getBuffer(RenderType.cutout()),
                        be.getBlockState(),
                        ventModel,
                        1f, 1f, 1f,
                        0x00F000F0,
                        packedOverlay
                );
            } finally {
                poseStack.popPose();
            }
        }
    }


    private void renderInterfaceOverlay(
            KnowledgeExtractorBlockEntity be,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedOverlay
    ) {
        if (be.getLevel() == null) {
            return;
        }

        for (BlockPos offset : be.getRotatedInterfaceOffsets()) {
            BlockPos interfaceWorldPos = be.getBlockPos().offset(offset);

            if (!(be.getLevel().getBlockEntity(interfaceWorldPos) instanceof StructureInterfaceNodeBlockEntity node)) {
                continue;
            }

            BakedModel model = node.getMode() == InterfaceMode.INPUT
                    ? inputInterfaceModel
                    : outputInterfaceModel;

            poseStack.pushPose();
            try {
                poseStack.translate(
                        offset.getX(),
                        offset.getY(),
                        offset.getZ()
                );

                blockRenderer.getModelRenderer().renderModel(
                        poseStack.last(),
                        buffer.getBuffer(RenderType.cutout()),
                        be.getBlockState(),
                        model,
                        1f, 1f, 1f,
                        0x00F000F0,
                        packedOverlay
                );
            } finally {
                poseStack.popPose();
            }
        }
    }

    private void rotateToFacing(BlockState state, PoseStack poseStack) {
        if (!state.hasProperty(AbstractMultiblockMachineBlock.FACING)) {
            return;
        }

        Direction facing = state.getValue(AbstractMultiblockMachineBlock.FACING);

        poseStack.translate(0.5, 0.0, 0.5);

        switch (facing) {
            case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
            case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
            case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(-90));
            default -> {}
        }

        poseStack.translate(-0.5, 0.0, -0.5);
    }
}
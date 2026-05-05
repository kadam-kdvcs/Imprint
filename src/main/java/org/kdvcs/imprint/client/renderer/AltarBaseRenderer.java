package org.kdvcs.imprint.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.client.model.data.ModelData;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.blockentity.multiblock.altar_base.AltarBaseBlockEntity;

public class AltarBaseRenderer implements BlockEntityRenderer<AltarBaseBlockEntity> {

    private static final ResourceLocation CRYSTAL_MODEL =
            new ResourceLocation(Imprint.MODID, "block/altar_base_crystal");

    private static final float Y_ROTATION_SPEED = 4.0F;
    private static final float X_ROTATION_SPEED = 3.5F;
    private static final float Z_ROTATION_SPEED = 1.2F;

    private static final float PROCESSING_Y_ROTATION_SPEED = 16.0F;
    private static final float PROCESSING_X_ROTATION_SPEED = 12.0F;
    private static final float PROCESSING_Z_ROTATION_SPEED = 8.0F;

    private static final float SHATTER_Y_ROTATION_SPEED = 11.0F;
    private static final float SHATTER_X_ROTATION_SPEED = 7.0F;
    private static final float SHATTER_Z_ROTATION_SPEED = 5.5F;

    private static final float BOB_SPEED = 0.08F;
    private static final float BOB_HEIGHT = 0.075F;

    private static final double CRYSTAL_CENTER_Y = 9.0D / 16.0D;
    private static final double HEIGHT_OFFSET = 0.12D;

    private float currentRed = 0.70F;
    private float currentGreen = 0.25F;
    private float currentBlue = 1.0F;

    public AltarBaseRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            AltarBaseBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (blockEntity.getLevel() == null) {
            return;
        }

        float grow = blockEntity.getCrystalGrowProgress(partialTick);
        float shatter = blockEntity.getCrystalShatterProgress(partialTick);

        if (grow <= 0.0F && shatter <= 0.0F) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        BlockRenderDispatcher dispatcher = minecraft.getBlockRenderer();
        BakedModel model = minecraft.getModelManager().getModel(CRYSTAL_MODEL);

        float time = blockEntity.getLevel().getGameTime() + partialTick;
        boolean processing = blockEntity.isProcessing();
        boolean shattering = shatter > 0.0F;

        float visible = shattering ? shatter : grow;

        float ySpeed = shattering ? SHATTER_Y_ROTATION_SPEED : processing ? PROCESSING_Y_ROTATION_SPEED : Y_ROTATION_SPEED;
        float xSpeed = shattering ? SHATTER_X_ROTATION_SPEED : processing ? PROCESSING_X_ROTATION_SPEED : X_ROTATION_SPEED;
        float zSpeed = shattering ? SHATTER_Z_ROTATION_SPEED : processing ? PROCESSING_Z_ROTATION_SPEED : Z_ROTATION_SPEED;

        float yRotation = time * ySpeed;
        float xRotation = time * xSpeed;
        float zRotation = time * zSpeed;

        float bob = (float) Math.sin(time * BOB_SPEED) * BOB_HEIGHT;

        float scale = shattering
                ? 0.18F + 0.82F * visible
                : 0.35F + 0.65F * grow;

        float rise = shattering
                ? (1.0F - visible) * 0.28F
                : 0.0F;

        poseStack.pushPose();

        poseStack.translate(
                0.5D,
                CRYSTAL_CENTER_Y + HEIGHT_OFFSET + bob + rise,
                0.5D
        );

        poseStack.mulPose(Axis.YP.rotationDegrees(yRotation));
        poseStack.mulPose(Axis.XP.rotationDegrees(xRotation));
        poseStack.mulPose(Axis.ZP.rotationDegrees(zRotation));

        poseStack.scale(scale, scale, scale);

        poseStack.translate(
                -0.5D,
                -CRYSTAL_CENTER_Y,
                -0.5D
        );

        float targetRed = blockEntity.getCrystalRed(partialTick);
        float targetGreen = blockEntity.getCrystalGreen(partialTick);
        float targetBlue = blockEntity.getCrystalBlue(partialTick);

        float colorLerpSpeed = blockEntity.isProcessing() ? 0.18F : 0.08F;

        currentRed = approachColor(currentRed, targetRed, colorLerpSpeed);
        currentGreen = approachColor(currentGreen, targetGreen, colorLerpSpeed);
        currentBlue = approachColor(currentBlue, targetBlue, colorLerpSpeed);

        dispatcher.getModelRenderer().renderModel(
                poseStack.last(),
                bufferSource.getBuffer(RenderType.translucent()),
                Blocks.CALCITE.defaultBlockState(),
                model,
                currentRed,
                currentGreen,
                currentBlue,
                0xF000F0,
                packedOverlay,
                ModelData.EMPTY,
                null
        );

        poseStack.popPose();

        renderOrbitingRitualItem(
                blockEntity,
                partialTick,
                poseStack,
                bufferSource,
                0xF000F0,
                packedOverlay
        );
    }

    private float approachColor(float current, float target, float speed) {
        return current + (target - current) * speed;
    }

    private void renderOrbitingRitualItem(
            AltarBaseBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        ItemStack stack = blockEntity.getDisplayedRitualItem();

        if (stack.isEmpty() || blockEntity.getLevel() == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        ItemRenderer itemRenderer = minecraft.getItemRenderer();

        float time = blockEntity.getLevel().getGameTime() + partialTick;

        boolean processing = blockEntity.isProcessing();

        float orbitSpeed = processing ? 8.0F : 3.2F;
        float selfSpinSpeed = processing ? 14.0F : 6.0F;

        double angle = time * orbitSpeed * 0.04D;
        double radius = processing ? 0.46D : 0.34D;

        double x = 0.5D + Math.cos(angle) * radius;
        double z = 0.5D + Math.sin(angle) * radius;
        double y = CRYSTAL_CENTER_Y + HEIGHT_OFFSET + 0.12D
                + Math.sin(time * 0.08F) * 0.045D;

        poseStack.pushPose();

        poseStack.translate(x, y, z);

        poseStack.mulPose(Axis.YP.rotationDegrees(time * selfSpinSpeed));
        poseStack.mulPose(Axis.XP.rotationDegrees(25.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(time * selfSpinSpeed * 0.45F));

        float scale = processing ? 0.42F : 0.36F;
        poseStack.scale(scale, scale, scale);

        itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.GROUND,
                packedLight,
                packedOverlay,
                poseStack,
                bufferSource,
                blockEntity.getLevel(),
                0
        );

        poseStack.popPose();
    }
}
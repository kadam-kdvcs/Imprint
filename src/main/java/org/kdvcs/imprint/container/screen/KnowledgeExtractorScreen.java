package org.kdvcs.imprint.container.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.container.menu.KnowledgeExtractorMenu;
import org.kdvcs.imprint.container.screen.base.AbstractMachineScreen;
import org.kdvcs.imprint.network.ModMessages;
import org.kdvcs.imprint.network.packet.KnowledgeExtractorExperienceBarClickC2SPacket;

import java.util.List;

public class KnowledgeExtractorScreen extends AbstractMachineScreen<KnowledgeExtractorMenu> {

    private static final ResourceLocation GUI =
            new ResourceLocation(Imprint.MODID, "textures/container/knowledge_extractor.png");

    private static final int EXPERIENCE_BAR_X = 15;
    private static final int EXPERIENCE_BAR_Y = 73;
    private static final int EXPERIENCE_BAR_WIDTH = 146;
    private static final int EXPERIENCE_BAR_HEIGHT = 5;

    private static final int EXPERIENCE_BAR_TEXTURE_X = 0;
    private static final int EXPERIENCE_BAR_TEXTURE_Y = 184;

    public KnowledgeExtractorScreen(KnowledgeExtractorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected int getMaxAcceleratorCountForTitle() {
        return 3;
    }

    @Override
    protected boolean supportsAcceleratorTitle() {
        return true;
    }

    @Override
    protected int getAcceleratorCountForTitle() {
        return menu.getAcceleratorCount();
    }

    @Override
    protected ResourceLocation getTexture() {
        return GUI;
    }

    @Override
    protected int getImageWidth() {
        return 176;
    }

    @Override
    protected int getImageHeight() {
        return 184;
    }

    @Override
    protected int getInventoryLabelX() {
        return 8;
    }

    @Override
    protected int getInventoryLabelY() {
        return 90;
    }

    @Override
    protected boolean shouldRenderProgress() {
        return menu.isCrafting();
    }

    @Override
    protected int getProgressX() {
        return 58;
    }

    @Override
    protected int getProgressY() {
        return 35;
    }

    @Override
    protected int getProgressTextureX() {
        return 176;
    }

    @Override
    protected int getProgressTextureY() {
        return 0;
    }

    @Override
    protected int getProgressWidth() {
        return 61;
    }

    @Override
    protected int getProgressHeight() {
        return 23;
    }

    @Override
    protected void renderProgress(GuiGraphics guiGraphics, int x, int y) {
        super.renderProgress(guiGraphics, x, y);
        renderExperienceBar(guiGraphics, x, y);
    }

    private void renderExperienceBar(GuiGraphics guiGraphics, int x, int y) {
        int width = menu.getScaledExperienceWidth(EXPERIENCE_BAR_WIDTH);

        if (width <= 0) {
            return;
        }

        guiGraphics.blit(
                GUI,
                x + EXPERIENCE_BAR_X,
                y + EXPERIENCE_BAR_Y,
                EXPERIENCE_BAR_TEXTURE_X,
                EXPERIENCE_BAR_TEXTURE_Y,
                width,
                EXPERIENCE_BAR_HEIGHT
        );
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        boolean hoveringExperienceBar =
                mouseX >= x + EXPERIENCE_BAR_X
                        && mouseX < x + EXPERIENCE_BAR_X + EXPERIENCE_BAR_WIDTH
                        && mouseY >= y + EXPERIENCE_BAR_Y
                        && mouseY < y + EXPERIENCE_BAR_Y + EXPERIENCE_BAR_HEIGHT;

        if (hoveringExperienceBar) {
            graphics.renderComponentTooltip(
                    font,
                    List.of(
                            Component.translatable(
                                    "tooltip.imprint.knowledge_extractor.liquid_experience",
                                    menu.getExperienceAmount(),
                                    menu.getExperienceCapacity()
                            ),
                            Component.translatable("tooltip.imprint.knowledge_extractor.glass_bottle"),
                            Component.translatable("tooltip.imprint.knowledge_extractor.bucket")
                    ),
                    mouseX,
                    mouseY
            );
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        boolean hoveringExperienceBar =
                mouseX >= x + EXPERIENCE_BAR_X
                        && mouseX < x + EXPERIENCE_BAR_X + EXPERIENCE_BAR_WIDTH
                        && mouseY >= y + EXPERIENCE_BAR_Y
                        && mouseY < y + EXPERIENCE_BAR_Y + EXPERIENCE_BAR_HEIGHT;

        if (hoveringExperienceBar && button == 0) {
            ItemStack carried = menu.getCarried();

            if (carried.is(Items.GLASS_BOTTLE) || carried.is(Items.BUCKET)) {
                ModMessages.sendToServer(
                        new KnowledgeExtractorExperienceBarClickC2SPacket(
                                menu.getBlockEntity().getBlockPos()
                        )
                );

                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }
}
package org.kdvcs.imprint.container.screen.base;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.kdvcs.imprint.container.menu.base.AbstractMachineMenu;

public abstract class AbstractMachineScreen<M extends AbstractMachineMenu<?>> extends AbstractContainerScreen<M> {

    protected AbstractMachineScreen(M menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        this.imageWidth = getImageWidth();
        this.imageHeight = getImageHeight();
    }

    protected int getImageWidth() {
        return 176;
    }

    protected int getImageHeight() {
        return 198;
    }

    protected int getInventoryLabelX() {
        return 8;
    }

    protected int getInventoryLabelY() {
        return 104;
    }

    protected abstract ResourceLocation getTexture();

    protected boolean shouldRenderProgress() {
        return menu.isCrafting();
    }

    protected int getProgressX() {
        return 64;
    }

    protected int getProgressY() {
        return 70;
    }

    protected int getProgressTextureX() {
        return 176;
    }

    protected int getProgressTextureY() {
        return 0;
    }

    protected int getProgressWidth() {
        return 48;
    }

    protected int getProgressHeight() {
        return 16;
    }

    protected Component getBaseTitle() {
        return this.title;
    }

    protected boolean supportsAcceleratorTitle() {
        return false;
    }

    protected int getAcceleratorCountForTitle() {
        return 0;
    }

    protected Component getDynamicTitle() {
        Component base = getBaseTitle();

        if (!supportsAcceleratorTitle()) {
            return base;
        }

        int count = getAcceleratorCountForTitle();

        if (count <= 0) {
            return base.copy().append(
                    Component.translatable("suffix.imprint.standard")
            );
        }

        Component suffix = Component.translatable(
                "suffix.imprint.multiplier",
                count
        );

        return base.copy().append(colorizeAcceleratorSuffix(count, suffix));
    }

    protected Component colorizeAcceleratorSuffix(int count, Component component) {
        int max = getMaxAcceleratorCountForTitle();

        if (count >= max && max > 0) {
            return component.copy().withStyle(style ->
                    style.withColor(0xCC2222).withBold(true)
            );
        }

        return switch (count) {
            case 1 -> component.copy().withStyle(style -> style.withColor(0xFFFF55));
            case 2 -> component.copy().withStyle(style -> style.withColor(0x55FFFF));
            case 3 -> component.copy().withStyle(style -> style.withColor(0xCC6600));
            case 4 -> component.copy().withStyle(style -> style.withColor(0xFF7777));
            default -> component;
        };
    }

    protected int getMaxAcceleratorCountForTitle() {
        return 0;
    }

    @Override
    protected void init() {
        super.init();

        this.inventoryLabelX = getInventoryLabelX();
        this.inventoryLabelY = getInventoryLabelY();
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(
                font,
                getDynamicTitle(),
                this.titleLabelX,
                this.titleLabelY,
                0x404040,
                false
        );

        guiGraphics.drawString(
                font,
                this.playerInventoryTitle,
                this.inventoryLabelX,
                this.inventoryLabelY,
                0x404040,
                false
        );
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        ResourceLocation texture = getTexture();

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.setShaderTexture(0, texture);

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(texture, x, y, 0, 0, imageWidth, imageHeight);

        renderProgress(guiGraphics, x, y);
    }

    protected void renderProgress(GuiGraphics guiGraphics, int x, int y) {
        if (!shouldRenderProgress()) {
            return;
        }

        ResourceLocation texture = getTexture();

        guiGraphics.blit(
                texture,
                x + getProgressX(),
                y + getProgressY(),
                getProgressTextureX(),
                getProgressTextureY(),
                menu.getScaledProgress(getProgressWidth()),
                getProgressHeight()
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
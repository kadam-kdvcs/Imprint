package org.kdvcs.imprint.container.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.container.menu.ImprintCondenserMenu;

public class ImprintCondenserScreen extends AbstractContainerScreen<ImprintCondenserMenu> {
    private static final ResourceLocation GUI =
            new ResourceLocation(Imprint.MODID, "textures/container/imprint_condenser.png");

    public ImprintCondenserScreen(ImprintCondenserMenu menu,
                                          Inventory playerInventory,
                                          Component title) {
        super(menu, playerInventory, title);

        this.imageWidth = 176;
        this.imageHeight = 198;
    }

    @Override
    protected void init() {
        super.init();

        this.inventoryLabelX = 8;
        this.inventoryLabelY = 104;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.setShaderTexture(0, GUI);

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(GUI, x, y, 0, 0, imageWidth, imageHeight);
        renderProgressArrow(guiGraphics, x, y);
    }

    private void renderProgressArrow(GuiGraphics guiGraphics, int x, int y) {
        if (menu.isCrafting()) {
            guiGraphics.blit(GUI, x + 64, y + 70, 176, 0, menu.getScaledProgress(), 16);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {

        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
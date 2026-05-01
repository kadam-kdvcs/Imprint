package org.kdvcs.imprint.container.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.container.menu.ImprintCondenserMenu;
import org.kdvcs.imprint.container.screen.base.AbstractMachineScreen;

public class ImprintCondenserScreen extends AbstractMachineScreen<ImprintCondenserMenu> {

    private static final ResourceLocation GUI =
            new ResourceLocation(Imprint.MODID, "textures/container/imprint_condenser.png");

    public ImprintCondenserScreen(ImprintCondenserMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected int getMaxAcceleratorCountForTitle() {
        return 4;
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
    protected int getProgressX() {
        return 64;
    }

    @Override
    protected int getProgressY() {
        return 70;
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
        return 48;
    }

    @Override
    protected int getProgressHeight() {
        return 16;
    }
}
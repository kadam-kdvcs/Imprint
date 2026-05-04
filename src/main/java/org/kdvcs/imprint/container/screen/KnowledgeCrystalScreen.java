package org.kdvcs.imprint.container.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.blockentity.component.system.KnowledgeCrystalRepairRules;
import org.kdvcs.imprint.container.menu.KnowledgeCrystalMenu;
import org.kdvcs.imprint.network.ModMessages;
import org.kdvcs.imprint.network.packet.SetKnowledgeCrystalRecoveryThresholdC2SPacket;

public class KnowledgeCrystalScreen extends AbstractContainerScreen<KnowledgeCrystalMenu> {

    private static final ResourceLocation GUI =
            new ResourceLocation(Imprint.MODID, "textures/container/knowledge_crystal.png");
    private static final ResourceLocation BAR_EMPTY =
            new ResourceLocation(Imprint.MODID, "textures/gui/crystal_bar.png");
    private static final ResourceLocation BAR_FULL =
            new ResourceLocation(Imprint.MODID, "textures/overlay/crystal_bar_full.png");
    private static final ResourceLocation SCALE_ARROW =
            new ResourceLocation(Imprint.MODID, "textures/overlay/scale_arrow.png");

    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 132;

    private static final int DELTA = 6;
    private static final int DELTA_Y = 4;

    private static final int BAR_X = 24;
    private static final int BAR_Y = 42;
    private static final int BAR_WIDTH = 128;
    private static final int BAR_HEIGHT = 8;
    private static final int BAR_INNER_WIDTH = 126;
    private static final int BAR_INNER_HEIGHT = 6;
    private static final int BAR_INNER_OFFSET = 1;

    private static final int ARROW_WIDTH = 5;
    private static final int ARROW_HEIGHT = 6;
    private static final int ARROW_OFFSET_Y = 12;

    private static final int TEXT_CHARGE_CENTER_X = 88;
    private static final int TEXT_CHARGE_Y = 27;

    private static final int TEXT_THRESHOLD_X = 24 - DELTA;
    private static final int TEXT_THRESHOLD_Y = 71 - DELTA_Y;

    private static final int TEXT_STATUS_X = 24 - DELTA;
    private static final int TEXT_STATUS_Y = 86;

    private static final int TEXT_REPAIR_X = 24 - DELTA;
    private static final int TEXT_REPAIR_Y = 98;

    private static final int TEXT_HINT_X = 24 - DELTA;
    private static final int TEXT_HINT_Y = 110;

    private static final int INPUT_X = 74 - DELTA;
    private static final int INPUT_Y = 67 - DELTA_Y;
    private static final int INPUT_W = 54;
    private static final int INPUT_H = 18;

    private static final int BUTTON_X = 132 - DELTA;
    private static final int BUTTON_Y = 66 - DELTA_Y;
    private static final int BUTTON_W = 34;
    private static final int BUTTON_H = 20;

    private EditBox thresholdInput;

    public KnowledgeCrystalScreen(KnowledgeCrystalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);

        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;

        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelY = 10_000;
    }

    @Override
    protected void init() {
        super.init();

        thresholdInput = new EditBox(
                font,
                leftPos + INPUT_X,
                topPos + INPUT_Y,
                INPUT_W,
                INPUT_H,
                Component.translatable("screen.imprint.knowledge_crystal.recovery_threshold")
        );

        thresholdInput.setMaxLength(4);
        thresholdInput.setFilter(text -> text.matches("\\d*"));
        thresholdInput.setValue(String.valueOf(menu.getRecoveryThreshold()));

        addRenderableWidget(thresholdInput);

        addRenderableWidget(Button.builder(
                Component.translatable("screen.imprint.knowledge_crystal.apply"),
                button -> applyThreshold()
        ).bounds(
                leftPos + BUTTON_X,
                topPos + BUTTON_Y,
                BUTTON_W,
                BUTTON_H
        ).build());
    }

    private void applyThreshold() {
        String text = thresholdInput.getValue();

        if (text.isBlank()) {
            thresholdInput.setValue(String.valueOf(menu.getRecoveryThreshold()));
            return;
        }

        int value;

        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException ignored) {
            thresholdInput.setValue(String.valueOf(menu.getRecoveryThreshold()));
            return;
        }

        value = Math.max(1, Math.min(menu.getMaxCharge(), value));
        thresholdInput.setValue(String.valueOf(value));

        ModMessages.sendToServer(
                new SetKnowledgeCrystalRecoveryThresholdC2SPacket(
                        menu.getBlockEntity().getBlockPos(),
                        value
                )
        );
    }

    private void drawCenteredString(GuiGraphics graphics, Component text, int centerX, int y, int color) {
        int x = centerX - font.width(text) / 2;
        graphics.drawString(font, text, x, y, color, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        graphics.blit(GUI, x, y, 0, 0, imageWidth, imageHeight);

        int barX = x + BAR_X;
        int barY = y + BAR_Y;

        graphics.blit(
                BAR_EMPTY,
                barX,
                barY,
                0,
                0,
                BAR_WIDTH,
                BAR_HEIGHT,
                BAR_WIDTH,
                BAR_HEIGHT
        );

        float ratio = menu.getCharge() / (float) menu.getMaxCharge();
        int filled = Math.max(0, Math.min(BAR_INNER_WIDTH, (int) (BAR_INNER_WIDTH * ratio)));

        if (filled > 0) {
            graphics.blit(
                    BAR_FULL,
                    barX + BAR_INNER_OFFSET,
                    barY + BAR_INNER_OFFSET,
                    0,
                    0,
                    filled,
                    BAR_INNER_HEIGHT,
                    BAR_INNER_WIDTH,
                    BAR_INNER_HEIGHT
            );
        }

        int thresholdX = barX + (int) (BAR_WIDTH * (menu.getRecoveryThreshold() / (float) menu.getMaxCharge()));

        graphics.blit(
                SCALE_ARROW,
                thresholdX - ARROW_WIDTH / 2,
                barY - ARROW_HEIGHT + ARROW_OFFSET_Y,
                0,
                0,
                ARROW_WIDTH,
                ARROW_HEIGHT,
                ARROW_WIDTH,
                ARROW_HEIGHT
        );
    }

    private Component getStatusText() {

        if (menu.getCharge() <= 0) {
            return Component.translatable("screen.imprint.knowledge_crystal.status.depleted");
        }

        if (menu.isSupplying()) {
            return Component.translatable("screen.imprint.knowledge_crystal.status.supplying");
        }

        if (menu.isRepairing()) {
            return Component.translatable("screen.imprint.knowledge_crystal.status.recovering");
        }

        return Component.translatable("screen.imprint.knowledge_crystal.status.ready");
    }

    private int getStatusColor() {

        if (menu.getCharge() <= 0) {
            return 0xFF5555; // RED
        }

        if (menu.isSupplying()) {
            return 0x55FFFF; // AQUA
        }

        if (menu.isRepairing()) {
            return 0x6AFF9C; // GREEN
        }

        return 0xFFFF55; // YELLOW
    }

    private Component getRepairRateText() {
        Level level = Minecraft.getInstance().level;

        if (level == null) {
            return Component.translatable(
                    "screen.imprint.knowledge_crystal.repair_rate",
                    0
            );
        }

        BlockPos belowPos = menu.getBlockEntity().getBlockPos().below();
        BlockState belowState = level.getBlockState(belowPos);

        int repairAmount = KnowledgeCrystalRepairRules.getRepairAmount(belowState);

        return Component.translatable(
                "screen.imprint.knowledge_crystal.repair_rate",
                repairAmount
        );
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);

        drawCenteredString(
                graphics,
                Component.translatable(
                        "screen.imprint.knowledge_crystal.charge",
                        menu.getCharge(),
                        menu.getMaxCharge()
                ),
                TEXT_CHARGE_CENTER_X,
                TEXT_CHARGE_Y,
                0xE0D2FF
        );

        graphics.drawString(
                font,
                Component.translatable("screen.imprint.knowledge_crystal.recovery_threshold"),
                TEXT_THRESHOLD_X,
                TEXT_THRESHOLD_Y,
                0xC6B8E8,
                false
        );

        graphics.drawString(
                font,
                getStatusText(),
                TEXT_STATUS_X,
                TEXT_STATUS_Y,
                getStatusColor(),
                false
        );

        graphics.drawString(
                font,
                getRepairRateText(),
                TEXT_REPAIR_X,
                TEXT_REPAIR_Y,
                0xE0D2FF,
                false
        );

        graphics.drawString(
                font,
                Component.translatable("screen.imprint.knowledge_crystal.hint"),
                TEXT_HINT_X,
                TEXT_HINT_Y,
                0x9A8FBF,
                false
        );
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 || keyCode == this.minecraft.options.keyInventory.getKey().getValue()) {
            this.minecraft.player.closeContainer();
            return true;
        }

        if (thresholdInput.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (thresholdInput.charTyped(codePoint, modifiers)) {
            return true;
        }

        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean clicked = super.mouseClicked(mouseX, mouseY, button);
        thresholdInput.setFocused(thresholdInput.isMouseOver(mouseX, mouseY));
        return clicked;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
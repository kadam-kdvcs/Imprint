package org.kdvcs.imprint.container.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.blockentity.interface_node.InterfaceMode;
import org.kdvcs.imprint.blockentity.interface_node.SideMode;
import org.kdvcs.imprint.container.menu.StructureInterfaceNodeMenu;

public class StructureInterfaceNodeScreen extends net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<StructureInterfaceNodeMenu> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Imprint.MODID, "textures/container/structure_interface_node.png");

    private static final int BUTTON_SIZE = 22;

    public StructureInterfaceNodeScreen(
            StructureInterfaceNodeMenu menu,
            Inventory inventory,
            Component title
    ) {
        super(menu, inventory, title);

        this.imageWidth = 176;
        this.imageHeight = 198;
    }

    @Override
    protected void init() {
        super.init();

        this.inventoryLabelX = 8;
        this.inventoryLabelY = 104;

        addSideButton(Direction.UP, StructureInterfaceNodeMenu.BUTTON_UP, 77, 24);
        addSideButton(Direction.NORTH, StructureInterfaceNodeMenu.BUTTON_NORTH, 77, 50);
        addSideButton(Direction.WEST, StructureInterfaceNodeMenu.BUTTON_WEST, 37, 50);
        addSideButton(Direction.EAST, StructureInterfaceNodeMenu.BUTTON_EAST, 117, 50);
        addSideButton(Direction.SOUTH, StructureInterfaceNodeMenu.BUTTON_SOUTH, 117, 76);
        addSideButton(Direction.DOWN, StructureInterfaceNodeMenu.BUTTON_DOWN, 77, 76);
    }

    private void addSideButton(Direction direction, int buttonId, int relX, int relY) {
        addRenderableWidget(new SideIconButton(
                leftPos + relX,
                topPos + relY,
                direction,
                buttonId
        ));
    }

    private SideMode getSideMode(Direction direction) {
        SideMode[] values = SideMode.values();
        int ordinal = menu.getSideModeOrdinal(direction);
        return values[Math.floorMod(ordinal, values.length)];
    }

    private InterfaceMode getInterfaceMode() {
        InterfaceMode[] values = InterfaceMode.values();
        int ordinal = menu.getInterfaceModeOrdinal();
        return values[Math.floorMod(ordinal, values.length)];
    }

    private Component getSideTooltip(Direction direction) {
        SideMode sideMode = getSideMode(direction);
        InterfaceMode interfaceMode = getInterfaceMode();

        ChatFormatting modeColor = interfaceMode == InterfaceMode.INPUT
                ? ChatFormatting.GREEN
                : ChatFormatting.RED;

        ChatFormatting sideColor = switch (sideMode) {
            case DISABLED -> ChatFormatting.DARK_GRAY;
            case ITEM -> ChatFormatting.GOLD;
            case FLUID -> ChatFormatting.AQUA;
            case BOTH -> ChatFormatting.LIGHT_PURPLE;
        };

        Component line1 = Component.literal(direction.getName().toUpperCase())
                .withStyle(ChatFormatting.GRAY);

        Component line2 = Component.literal(interfaceMode.name())
                .withStyle(modeColor)
                .append(Component.literal(" / ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(sideMode.name()).withStyle(sideColor));

        return line1.copy().append(Component.literal("\n")).append(line2);
    }

    private ItemStack getAdjacentBlockIcon(Direction direction) {
        Level level = Minecraft.getInstance().level;

        if (level == null) {
            return ItemStack.EMPTY;
        }

        BlockPos center = menu.getBlockEntity().getBlockPos();
        BlockPos targetPos = center.relative(direction);

        BlockState state = level.getBlockState(targetPos);

        if (state.isAir()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = new ItemStack(state.getBlock().asItem());

        if (stack.isEmpty() || stack.is(Items.AIR)) {
            return ItemStack.EMPTY;
        }

        return stack;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.setShaderTexture(0, TEXTURE);

        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);

        Component modeText = Component.translatable(
                "screen.imprint.structure_interface_node.mode",
                getInterfaceMode().name()
        );

        guiGraphics.drawString(font, modeText, 8, 18, 0x404040, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    private class SideIconButton extends Button {

        private final Direction direction;
        private final int buttonId;

        private SideIconButton(int x, int y, Direction direction, int buttonId) {
            super(
                    x,
                    y,
                    BUTTON_SIZE,
                    BUTTON_SIZE,
                    Component.empty(),
                    button -> {
                    },
                    DEFAULT_NARRATION
            );

            this.direction = direction;
            this.buttonId = buttonId;

            setTooltip(Tooltip.create(getSideTooltip(direction)));
        }

        @Override
        public void onPress() {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
            }

            setTooltip(Tooltip.create(getSideTooltip(direction)));
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            setTooltip(Tooltip.create(getSideTooltip(direction)));

            int fillColor = isHoveredOrFocused()
                    ? 0xAAFFFFFF
                    : 0xAA202020;

            int borderColor = switch (getSideMode(direction)) {
                case DISABLED -> 0xFF555555;
                case ITEM -> 0xFFFFAA00;
                case FLUID -> 0xFF33CCFF;
                case BOTH -> 0xFFCC66FF;
            };

            graphics.fill(getX(), getY(), getX() + width, getY() + height, fillColor);

            graphics.fill(getX(), getY(), getX() + width, getY() + 1, borderColor);
            graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, borderColor);
            graphics.fill(getX(), getY(), getX() + 1, getY() + height, borderColor);
            graphics.fill(getX() + width - 1, getY(), getX() + width, getY() + height, borderColor);

            ItemStack stack = getAdjacentBlockIcon(direction);

            if (!stack.isEmpty()) {
                graphics.renderFakeItem(stack, getX() + 3, getY() + 3);
                graphics.renderItemDecorations(font, stack, getX() + 3, getY() + 3);
            } else {
                graphics.drawString(
                        font,
                        "×",
                        getX() + 8,
                        getY() + 7,
                        0xFF777777,
                        false
                );
            }
        }
    }
}
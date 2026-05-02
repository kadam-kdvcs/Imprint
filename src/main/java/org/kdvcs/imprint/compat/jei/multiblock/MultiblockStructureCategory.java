package org.kdvcs.imprint.compat.jei.multiblock;

import com.mojang.blaze3d.platform.InputConstants;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.kdvcs.imprint.Imprint;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class MultiblockStructureCategory implements IRecipeCategory<MultiblockStructureInfo> {

    public static final RecipeType<MultiblockStructureInfo> TYPE =
            RecipeType.create(Imprint.MODID, "multiblock_structure", MultiblockStructureInfo.class);

    private static final int WIDTH = 176;
    private static final int HEIGHT = 140;

    private static final int BUTTON_Y = 20;

    private static final Rect FORMED_BUTTON = new Rect(6, BUTTON_Y, 72, 14);
    private static final Rect GUIDE_BUTTON = new Rect(98, BUTTON_Y, 72, 14);

    private static final Rect PREV_LAYER_BUTTON = new Rect(22, 122, 36, 14);
    private static final Rect NEXT_LAYER_BUTTON = new Rect(118, 122, 36, 14);

    private static final int GRID_ORIGIN_X = 58;
    private static final int GRID_ORIGIN_Y = 52;
    private static final int CELL_SIZE = 22;

    private static final Rect MODEL_PREVIEW_AREA = new Rect(28, 44, 120, 68);

    private final IDrawable background;
    private final IDrawable icon;

    private MultiblockViewMode mode = MultiblockViewMode.FORMED_MODEL;
    private int layerIndex = 0;

    private float modelRotX = 25.0F;
    private float modelRotY = -35.0F;

    private boolean draggingModel = false;
    private double lastMouseX = 0;
    private double lastMouseY = 0;

    public MultiblockStructureCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(
                KnowledgeExtractorStructureInfo.create().icon()
        );
    }

    @Override
    public RecipeType<MultiblockStructureInfo> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.imprint.category.multiblock_structure");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            MultiblockStructureInfo recipe,
            IFocusGroup focuses
    ) {
        builder.addSlot(RecipeIngredientRole.CATALYST, 6, 1)
                .addItemStack(recipe.icon());
    }

    @Override
    public void draw(
            MultiblockStructureInfo recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics graphics,
            double mouseX,
            double mouseY
    ) {
        var font = Minecraft.getInstance().font;

        graphics.drawString(font, recipe.title(), 28, 6, 0x404040, false);

        drawModeButtons(graphics, mouseX, mouseY);

        if (mode == MultiblockViewMode.FORMED_MODEL) {
            drawFormedModel(recipe, graphics, mouseX, mouseY);
        } else {
            draggingModel = false;
            drawLayerGuide(recipe, graphics, mouseX, mouseY);
        }
    }

    private void drawModeButtons(GuiGraphics graphics, double mouseX, double mouseY) {
        drawButton(
                graphics,
                FORMED_BUTTON,
                Component.translatable("jei.imprint.mode.formed"),
                mode == MultiblockViewMode.FORMED_MODEL,
                mouseX,
                mouseY
        );

        drawButton(
                graphics,
                GUIDE_BUTTON,
                Component.translatable("jei.imprint.mode.guide"),
                mode == MultiblockViewMode.LAYER_GUIDE,
                mouseX,
                mouseY
        );
    }

    private void drawFormedModel(
            MultiblockStructureInfo recipe,
            GuiGraphics graphics,
            double mouseX,
            double mouseY
    ) {
        updateModelDragging(mouseX, mouseY);

        if (recipe.formedModel() != null) {
            BakedModelPreviewRenderer.render(
                    graphics.pose(),
                    recipe.formedModel(),
                    MODEL_PREVIEW_AREA.x() + MODEL_PREVIEW_AREA.w() / 2,
                    MODEL_PREVIEW_AREA.y() + MODEL_PREVIEW_AREA.h() / 2 - 4,
                    24.0F,
                    modelRotX,
                    modelRotY
            );
        }
    }

    private void updateModelDragging(double mouseX, double mouseY) {
        long window = Minecraft.getInstance().getWindow().getWindow();

        boolean mouseDown = GLFW.glfwGetMouseButton(
                window,
                GLFW.GLFW_MOUSE_BUTTON_LEFT
        ) == GLFW.GLFW_PRESS;

        if (mouseDown && MODEL_PREVIEW_AREA.contains(mouseX, mouseY)) {
            if (!draggingModel) {
                draggingModel = true;
                lastMouseX = mouseX;
                lastMouseY = mouseY;
                return;
            }

            double dx = mouseX - lastMouseX;
            double dy = mouseY - lastMouseY;

            modelRotY += (float) dx * 0.8F;
            modelRotX += (float) dy * 0.8F;

            modelRotX = Math.max(-80.0F, Math.min(80.0F, modelRotX));

            lastMouseX = mouseX;
            lastMouseY = mouseY;
        } else {
            draggingModel = false;
        }
    }

    private void drawLayerGuide(
            MultiblockStructureInfo recipe,
            GuiGraphics graphics,
            double mouseX,
            double mouseY
    ) {
        if (recipe.layers().isEmpty()) {
            return;
        }

        layerIndex = Math.max(0, Math.min(layerIndex, recipe.layers().size() - 1));

        MultiblockLayer layer = recipe.layers().get(layerIndex);

        var font = Minecraft.getInstance().font;

        int layerTitleX = WIDTH / 2 - font.width(layer.title()) / 2;

        graphics.drawString(
                font,
                layer.title(),
                layerTitleX,
                39,
                0x404040,
                false
        );

        for (MultiblockCell cell : layer.cells()) {
            drawCell(graphics, cell);
        }

        drawButton(
                graphics,
                PREV_LAYER_BUTTON,
                Component.literal("<"),
                false,
                mouseX,
                mouseY
        );

        drawButton(
                graphics,
                NEXT_LAYER_BUTTON,
                Component.literal(">"),
                false,
                mouseX,
                mouseY
        );
    }

    private void drawCell(GuiGraphics graphics, MultiblockCell cell) {
        int x = getCellScreenX(cell);
        int y = getCellScreenY(cell);

        if (cell.replaceable()) {
            graphics.fill(x - 2, y - 2, x + 18, y + 18, 0x80FFD966);
        } else {
            graphics.fill(x - 1, y - 1, x + 17, y + 17, 0x40202020);
        }

        graphics.renderItem(cell.stack(), x, y);
        graphics.renderItemDecorations(Minecraft.getInstance().font, cell.stack(), x, y);

        if (cell.replaceable()) {
            graphics.drawString(
                    Minecraft.getInstance().font,
                    Component.literal("*"),
                    x + 13,
                    y - 2,
                    0xFFFF55,
                    false
            );
        }
    }

    private int getCellScreenX(MultiblockCell cell) {
        return GRID_ORIGIN_X + (cell.x() + 1) * CELL_SIZE;
    }

    private int getCellScreenY(MultiblockCell cell) {
        return GRID_ORIGIN_Y + (cell.z() + 1) * CELL_SIZE;
    }

    private void drawButton(
            GuiGraphics graphics,
            Rect rect,
            Component label,
            boolean selected,
            double mouseX,
            double mouseY
    ) {
        boolean hovered = rect.contains(mouseX, mouseY);

        int color;

        if (selected) {
            color = 0xFF6A4C8A;
        } else if (hovered) {
            color = 0xFF555555;
        } else {
            color = 0xFF333333;
        }

        graphics.fill(rect.x(), rect.y(), rect.x() + rect.w(), rect.y() + rect.h(), color);

        graphics.drawCenteredString(
                Minecraft.getInstance().font,
                label,
                rect.x() + rect.w() / 2,
                rect.y() + 3,
                0xFFFFFF
        );
    }

    @Override
    public List<Component> getTooltipStrings(
            MultiblockStructureInfo recipe,
            IRecipeSlotsView recipeSlotsView,
            double mouseX,
            double mouseY
    ) {
        List<Component> tooltip = new ArrayList<>();

        if (FORMED_BUTTON.contains(mouseX, mouseY)) {
            tooltip.add(Component.translatable("jei.imprint.tooltip.formed_mode"));
            return tooltip;
        }

        if (GUIDE_BUTTON.contains(mouseX, mouseY)) {
            tooltip.add(Component.translatable("jei.imprint.tooltip.guide_mode"));
            return tooltip;
        }

        if (mode == MultiblockViewMode.LAYER_GUIDE && !recipe.layers().isEmpty()) {
            MultiblockLayer layer = recipe.layers().get(layerIndex);

            for (MultiblockCell cell : layer.cells()) {
                int x = getCellScreenX(cell);
                int y = getCellScreenY(cell);

                if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                    tooltip.add(cell.stack().getHoverName());

                    if (!cell.tooltip().getString().isEmpty()) {
                        tooltip.add(cell.tooltip().copy().withStyle(ChatFormatting.GRAY));
                    }

                    if (cell.replaceable()) {
                        tooltip.add(Component.translatable("jei.imprint.tooltip.alternatives")
                                .withStyle(ChatFormatting.GOLD));

                        for (ItemStack alternative : cell.alternatives()) {
                            tooltip.add(Component.literal("- ")
                                    .append(alternative.getHoverName())
                                    .withStyle(ChatFormatting.YELLOW));
                        }
                    }

                    return tooltip;
                }
            }

            if (PREV_LAYER_BUTTON.contains(mouseX, mouseY)) {
                tooltip.add(Component.translatable("jei.imprint.tooltip.previous_layer"));
            }

            if (NEXT_LAYER_BUTTON.contains(mouseX, mouseY)) {
                tooltip.add(Component.translatable("jei.imprint.tooltip.next_layer"));
            }
        }

        return tooltip;
    }

    @Override
    public boolean handleInput(
            MultiblockStructureInfo recipe,
            double mouseX,
            double mouseY,
            InputConstants.Key input
    ) {
        if (input.getType() != InputConstants.Type.MOUSE || input.getValue() != 0) {
            return false;
        }

        if (FORMED_BUTTON.contains(mouseX, mouseY)) {
            mode = MultiblockViewMode.FORMED_MODEL;
            draggingModel = false;
            return true;
        }

        if (GUIDE_BUTTON.contains(mouseX, mouseY)) {
            mode = MultiblockViewMode.LAYER_GUIDE;
            draggingModel = false;
            return true;
        }

        if (mode == MultiblockViewMode.LAYER_GUIDE) {
            if (PREV_LAYER_BUTTON.contains(mouseX, mouseY)) {
                layerIndex--;

                if (layerIndex < 0) {
                    layerIndex = recipe.layers().size() - 1;
                }

                return true;
            }

            if (NEXT_LAYER_BUTTON.contains(mouseX, mouseY)) {
                layerIndex++;

                if (layerIndex >= recipe.layers().size()) {
                    layerIndex = 0;
                }

                return true;
            }
        }

        return mode == MultiblockViewMode.FORMED_MODEL && MODEL_PREVIEW_AREA.contains(mouseX, mouseY);
    }

    private record Rect(int x, int y, int w, int h) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        }
    }
}
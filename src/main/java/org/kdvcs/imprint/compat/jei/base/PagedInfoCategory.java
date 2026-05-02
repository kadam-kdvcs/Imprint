package org.kdvcs.imprint.compat.jei.base;

import com.mojang.blaze3d.platform.InputConstants;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public abstract class PagedInfoCategory<R> implements IRecipeCategory<R> {

    protected static final int WIDTH = 176;
    protected static final int HEIGHT = 130;

    protected static final int CENTER_X = WIDTH / 2;

    protected static final int TITLE_Y = 8;
    protected static final int PAGE_TITLE_Y = 27;

    protected static final int CONTENT_TOP = 44;

    protected static final int NAV_Y = 110;
    protected static final int PAGE_INDEX_Y = 114;

    protected static final Rect PREV_BUTTON = new Rect(8, NAV_Y, 28, 14);
    protected static final Rect NEXT_BUTTON = new Rect(WIDTH - 36, NAV_Y, 28, 14);

    protected final IDrawable background;
    protected final IDrawable icon;

    protected final List<DisplayItem> displayItems = new ArrayList<>();

    protected int pageIndex = 0;

    protected PagedInfoCategory(IGuiHelper guiHelper, ItemStack iconStack) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(iconStack);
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
    public void setRecipe(IRecipeLayoutBuilder builder, R recipe, IFocusGroup focuses) {
        builder.addInvisibleIngredients(RecipeIngredientRole.CATALYST)
                .addItemStack(getIconStack(recipe));
    }

    protected void drawPageIcon(GuiGraphics graphics, R recipe) {
        ItemStack stack = getIconStack(recipe);

        graphics.renderItem(stack, 6, 4);
        graphics.renderItemDecorations(Minecraft.getInstance().font, stack, 6, 4);
    }

    @Override
    public void draw(
            R recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics graphics,
            double mouseX,
            double mouseY
    ) {
        if (getPageCount(recipe) <= 0) {
            return;
        }

        displayItems.clear();

        pageIndex = Math.max(0, Math.min(pageIndex, getPageCount(recipe) - 1));

        drawPageIcon(graphics, recipe);

        drawCentered(graphics, getMainTitle(recipe), TITLE_Y, 0x404040);

        drawPage(recipe, graphics, pageIndex, mouseX, mouseY);

        drawNavigation(graphics, recipe, mouseX, mouseY);
    }

    protected abstract ItemStack getIconStack(R recipe);

    protected abstract Component getMainTitle(R recipe);

    protected abstract int getPageCount(R recipe);

    protected abstract void drawPage(
            R recipe,
            GuiGraphics graphics,
            int pageIndex,
            double mouseX,
            double mouseY
    );

    protected void drawNavigation(GuiGraphics graphics, R recipe, double mouseX, double mouseY) {
        drawButton(graphics, PREV_BUTTON, Component.literal("<"), mouseX, mouseY);
        drawButton(graphics, NEXT_BUTTON, Component.literal(">"), mouseX, mouseY);

        Component pageText = Component.literal((pageIndex + 1) + " / " + getPageCount(recipe));
        drawCentered(graphics, pageText, PAGE_INDEX_Y, 0x404040);
    }

    protected void drawDisplayItem(
            GuiGraphics graphics,
            ItemStack stack,
            int x,
            int y,
            List<Component> tooltip
    ) {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);

        displayItems.add(new DisplayItem(stack, x, y, tooltip));
    }

    protected void drawCentered(GuiGraphics graphics, Component text, int y, int color) {
        var font = Minecraft.getInstance().font;

        graphics.drawString(
                font,
                text,
                CENTER_X - font.width(text) / 2,
                y,
                color,
                false
        );
    }

    protected void drawSmallLabel(GuiGraphics graphics, Component text, int x, int y) {
        graphics.drawString(
                Minecraft.getInstance().font,
                text,
                x,
                y,
                0x404040,
                false
        );
    }

    protected void drawPlus(GuiGraphics graphics, int x, int y) {
        graphics.drawString(
                Minecraft.getInstance().font,
                Component.literal("+"),
                x,
                y,
                0x404040,
                false
        );
    }

    protected void drawButton(GuiGraphics graphics, Rect rect, Component label, double mouseX, double mouseY) {
        boolean hovered = rect.contains(mouseX, mouseY);
        int color = hovered ? 0xFF555555 : 0xFF333333;

        graphics.fill(
                rect.x(),
                rect.y(),
                rect.x() + rect.w(),
                rect.y() + rect.h(),
                color
        );

        var font = Minecraft.getInstance().font;

        graphics.drawString(
                font,
                label,
                rect.x() + rect.w() / 2 - font.width(label) / 2,
                rect.y() + 3,
                0xFFFFFF,
                false
        );
    }

    protected Component gray(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.GRAY);
    }

    @Override
    public List<Component> getTooltipStrings(
            R recipe,
            IRecipeSlotsView recipeSlotsView,
            double mouseX,
            double mouseY
    ) {
        List<Component> tooltip = new ArrayList<>();

        for (DisplayItem item : displayItems) {
            if (item.contains(mouseX, mouseY)) {
                if (!item.stack().isEmpty()) {
                    tooltip.add(item.stack().getHoverName());
                }

                tooltip.addAll(item.tooltip());
                return tooltip;
            }
        }

        if (PREV_BUTTON.contains(mouseX, mouseY)) {
            tooltip.add(Component.translatable("jei.imprint.tooltip.previous_page"));
            return tooltip;
        }

        if (NEXT_BUTTON.contains(mouseX, mouseY)) {
            tooltip.add(Component.translatable("jei.imprint.tooltip.next_page"));
            return tooltip;
        }

        return tooltip;
    }

    @Override
    public boolean handleInput(
            R recipe,
            double mouseX,
            double mouseY,
            InputConstants.Key input
    ) {
        if (input.getType() != InputConstants.Type.MOUSE || input.getValue() != 0) {
            return false;
        }

        if (PREV_BUTTON.contains(mouseX, mouseY)) {
            pageIndex--;

            if (pageIndex < 0) {
                pageIndex = getPageCount(recipe) - 1;
            }

            return true;
        }

        if (NEXT_BUTTON.contains(mouseX, mouseY)) {
            pageIndex++;

            if (pageIndex >= getPageCount(recipe)) {
                pageIndex = 0;
            }

            return true;
        }

        return false;
    }

    public record Rect(int x, int y, int w, int h) {
        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        }
    }

    public record DisplayItem(ItemStack stack, int x, int y, List<Component> tooltip) {
        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;
        }
    }
}
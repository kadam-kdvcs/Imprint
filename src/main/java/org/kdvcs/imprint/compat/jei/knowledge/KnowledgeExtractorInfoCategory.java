package org.kdvcs.imprint.compat.jei.knowledge;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.compat.jei.base.PagedInfoCategory;
import org.kdvcs.imprint.compat.jei.multiblock.BakedModelPreviewRenderer;
import org.kdvcs.imprint.fluid.ModFluids;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.init.ModItems;

import java.util.List;

public class KnowledgeExtractorInfoCategory extends PagedInfoCategory<KnowledgeExtractorInfoRecipe> {

    public static final RecipeType<KnowledgeExtractorInfoRecipe> TYPE =
            RecipeType.create(Imprint.MODID, "knowledge_extractor_info", KnowledgeExtractorInfoRecipe.class);

    // ====== 贴图资源 ======

    private static final ResourceLocation KNOWLEDGE_FLUID_TEXTURE =
            new ResourceLocation(Imprint.MODID, "textures/block/fluid/experience.png");
    private static final ResourceLocation ARROW_TEXTURE =
            new ResourceLocation(Imprint.MODID, "textures/gui/jei_arrow.png");
    private static final ResourceLocation KNOWLEDGE_EXTRACTOR_FORMED_MODEL =
            new ResourceLocation(Imprint.MODID, "block/knowledge_extractor_formed");

    //
    private final IDrawable modelIcon;

    // ====== 自定义箭头尺寸 ======

    private static final int ARROW_WIDTH = 17;
    private static final int ARROW_HEIGHT = 15;

    // ====== 流体动画参数 ======
    // experience.png 是 20 帧纵向贴图：16 * 20 = 320 高。

    private static final int FLUID_FRAME_SIZE = 16;
    private static final int FLUID_TEXTURE_WIDTH = 16;
    private static final int FLUID_TEXTURE_HEIGHT = 320;

    // 对应 .mcmeta 中的 frames: 0 -> 19 -> 1 的往返动画。
    private static final int[] KNOWLEDGE_FLUID_FRAMES = {
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9,
            10, 11, 12, 13, 14, 15, 16, 17, 18, 19,
            18, 17, 16, 15, 14, 13, 12, 11, 10, 9,
            8, 7, 6, 5, 4, 3, 2, 1
    };

    // ====== 页面布局：通用坐标 ======

    private static final int PAGE_CONTENT_TITLE_Y = PAGE_TITLE_Y;
    private static final int DELTA = 4;

    // 总览页：输入 -> 机器 -> 输出
    private static final int OVERVIEW_ROW_Y = 54;
    private static final int OVERVIEW_INPUT_X = 20;
    private static final int OVERVIEW_ARROW_1_X = 45;
    private static final int OVERVIEW_MACHINE_X = 78;
    private static final int OVERVIEW_ARROW_2_X = 109;
    private static final int OVERVIEW_OUTPUT_X = 136;
    private static final int OVERVIEW_OUTPUT_TOP_Y = 43;
    private static final int OVERVIEW_OUTPUT_BOTTOM_Y = 64;

    // 产出规则页：附魔书 -> 两种动态产出
    private static final int RULE_INPUT_X = 16 - DELTA;
    private static final int RULE_INPUT_Y = 58;
    private static final int RULE_ARROW_X = 47 - DELTA;
    private static final int RULE_ARROW_Y = 58;
    private static final int RULE_OUTPUT_X = 80 - DELTA;
    private static final int RULE_RESIDUE_Y = 46;
    private static final int RULE_KNOWLEDGE_Y = 70;
    private static final int RULE_LABEL_X = 107 - DELTA;
    private static final int RULE_LEVEL_LABEL_Y = 51;
    private static final int RULE_RARITY_LABEL_Y = 75;

    // 灌装页：两行公式
    private static final int BOTTLING_ROW_1_Y = 44;
    private static final int BOTTLING_ROW_2_Y = 74;
    private static final int BOTTLING_INPUT_X = 28;
    private static final int BOTTLING_PLUS_X = 56;
    private static final int BOTTLING_FLUID_X = 74;
    private static final int BOTTLING_ARROW_X = 104;
    private static final int BOTTLING_RESULT_X = 132;

    // 模块页：两个模块并列
    private static final int MODULE_ITEM_Y = 52;
    private static final int MODULE_ACCELERATOR_X = 38;
    private static final int MODULE_VENT_X = 122;

    public KnowledgeExtractorInfoCategory(IGuiHelper guiHelper) {
        super(guiHelper, new ItemStack(ModBlocks.KNOWLEDGE_EXTRACTOR.get()));

        this.modelIcon = new IDrawable() {
            @Override
            public int getWidth() {
                return 16;
            }

            @Override
            public int getHeight() {
                return 16;
            }

            @Override
            public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
                BakedModelPreviewRenderer.render(
                        graphics.pose(),
                        KNOWLEDGE_EXTRACTOR_FORMED_MODEL,
                        xOffset + 8,
                        yOffset + 6,
                        4.0F,
                        25.0F,
                        -45.0F
                );
            }
        };
    }

    @Override
    public RecipeType<KnowledgeExtractorInfoRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.imprint.knowledge_extractor_info.category");
    }

    @Override
    protected ItemStack getIconStack(KnowledgeExtractorInfoRecipe recipe) {
        return recipe.icon();
    }

    @Override
    public IDrawable getIcon() {
        return modelIcon;
    }

    @Override
    protected Component getMainTitle(KnowledgeExtractorInfoRecipe recipe) {
        return Component.translatable("jei.imprint.knowledge_extractor_info.title");
    }

    @Override
    protected int getPageCount(KnowledgeExtractorInfoRecipe recipe) {
        return recipe.pages().size();
    }

    @Override
    protected void drawPageIcon(GuiGraphics graphics, KnowledgeExtractorInfoRecipe recipe) {
        BakedModelPreviewRenderer.render(
                graphics.pose(),
                KNOWLEDGE_EXTRACTOR_FORMED_MODEL,
                16,
                9,
                6.0F,
                25.0F,
                -45.0F
        );
    }

    @Override
    protected void drawPage(
            KnowledgeExtractorInfoRecipe recipe,
            GuiGraphics graphics,
            int pageIndex,
            double mouseX,
            double mouseY
    ) {
        KnowledgeExtractorInfoPage page = recipe.pages().get(pageIndex);

        switch (page) {
            case OVERVIEW -> drawOverview(graphics);
            case OUTPUT_RULE -> drawOutputRule(graphics);
            case BOTTLING -> drawBottling(graphics);
            case MODULES -> drawModules(graphics);
        }
    }

    // ======================================================================
    // Page 1: 总览
    //
    // 布局：
    // [附魔书] -> [知识采撷者] -> [余烬残粉]
    //                              [知识流体]
    // ======================================================================

    private void drawOverview(GuiGraphics graphics) {
        drawCentered(
                graphics,
                Component.translatable("jei.imprint.knowledge_extractor_info.page.overview"),
                PAGE_CONTENT_TITLE_Y,
                0x6A4C8A
        );

        drawDisplayItem(
                graphics,
                new ItemStack(Items.ENCHANTED_BOOK),
                OVERVIEW_INPUT_X,
                OVERVIEW_ROW_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.enchanted_book.1")
                )
        );

        drawArrow(graphics, OVERVIEW_ARROW_1_X, OVERVIEW_ROW_Y);

        drawKnowledgeExtractorModelDisplay(
                graphics,
                OVERVIEW_MACHINE_X,
                OVERVIEW_ROW_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.machine.1")
                )
        );

        drawArrow(graphics, OVERVIEW_ARROW_2_X, OVERVIEW_ROW_Y);

        drawDisplayItem(
                graphics,
                new ItemStack(ModItems.EMBER_POWDER.get()),
                OVERVIEW_OUTPUT_X,
                OVERVIEW_OUTPUT_TOP_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.ember_residue.1")
                )
        );

        drawKnowledgeFluidDisplay(
                graphics,
                OVERVIEW_OUTPUT_X,
                OVERVIEW_OUTPUT_BOTTOM_Y,
                List.of(
                        Component.translatable("jei.imprint.knowledge_extractor_info.tooltip.knowledge_fluid")
                                .withStyle(ChatFormatting.AQUA),
                        gray("jei.imprint.knowledge_extractor_info.tooltip.knowledge.1")
                )
        );
    }

    // ======================================================================
    // Page 2: 产出规则
    //
    // 布局：
    // [附魔书] -> [余烬残粉]  等级越高
    //             [知识流体]  稀有度越高
    // ======================================================================

    private void drawOutputRule(GuiGraphics graphics) {
        drawCentered(
                graphics,
                Component.translatable("jei.imprint.knowledge_extractor_info.page.output_rule"),
                PAGE_CONTENT_TITLE_Y,
                0x6A4C8A
        );

        drawDisplayItem(
                graphics,
                new ItemStack(Items.ENCHANTED_BOOK),
                RULE_INPUT_X,
                RULE_INPUT_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.score.1"),
                        gray("jei.imprint.knowledge_extractor_info.tooltip.score.2"),
                        gray("jei.imprint.knowledge_extractor_info.tooltip.score.3")
                )
        );

        drawArrow(graphics, RULE_ARROW_X, RULE_ARROW_Y);

        drawDisplayItem(
                graphics,
                new ItemStack(ModItems.EMBER_POWDER.get()),
                RULE_OUTPUT_X,
                RULE_RESIDUE_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.output_residue.1")
                )
        );

        drawKnowledgeFluidDisplay(
                graphics,
                RULE_OUTPUT_X,
                RULE_KNOWLEDGE_Y,
                List.of(
                        Component.translatable("jei.imprint.knowledge_extractor_info.tooltip.knowledge_fluid")
                                .withStyle(ChatFormatting.AQUA),
                        gray("jei.imprint.knowledge_extractor_info.tooltip.output_knowledge.1")
                )
        );

        drawSmallLabel(
                graphics,
                Component.translatable("jei.imprint.knowledge_extractor_info.label.level"),
                RULE_LABEL_X,
                RULE_LEVEL_LABEL_Y
        );

        drawSmallLabel(
                graphics,
                Component.translatable("jei.imprint.knowledge_extractor_info.label.rarity"),
                RULE_LABEL_X,
                RULE_RARITY_LABEL_Y
        );
    }

    // ======================================================================
    // Page 3: 灌装
    //
    // 布局：
    // [玻璃瓶] + [知识流体] -> [附魔之瓶]
    // [桶]     + [知识流体] -> [知识桶]
    // ======================================================================

    private void drawBottling(GuiGraphics graphics) {
        drawCentered(
                graphics,
                Component.translatable("jei.imprint.knowledge_extractor_info.page.bottling"),
                PAGE_CONTENT_TITLE_Y,
                0x6A4C8A
        );

        drawDisplayItem(
                graphics,
                new ItemStack(Items.GLASS_BOTTLE),
                BOTTLING_INPUT_X,
                BOTTLING_ROW_1_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.glass_bottle.1")
                )
        );

        drawPlus(graphics, BOTTLING_PLUS_X, BOTTLING_ROW_1_Y + 4);

        drawKnowledgeFluidDisplay(
                graphics,
                BOTTLING_FLUID_X,
                BOTTLING_ROW_1_Y,
                List.of(
                        Component.translatable("jei.imprint.knowledge_extractor_info.tooltip.knowledge_fluid")
                                .withStyle(ChatFormatting.AQUA),
                        gray("jei.imprint.knowledge_extractor_info.tooltip.knowledge_250.1")
                )
        );

        drawArrow(graphics, BOTTLING_ARROW_X, BOTTLING_ROW_1_Y);

        drawDisplayItem(
                graphics,
                new ItemStack(Items.EXPERIENCE_BOTTLE),
                BOTTLING_RESULT_X,
                BOTTLING_ROW_1_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.experience_bottle.1")
                )
        );

        drawDisplayItem(
                graphics,
                new ItemStack(Items.BUCKET),
                BOTTLING_INPUT_X,
                BOTTLING_ROW_2_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.bucket.1")
                )
        );

        drawPlus(graphics, BOTTLING_PLUS_X, BOTTLING_ROW_2_Y + 4);

        drawKnowledgeFluidDisplay(
                graphics,
                BOTTLING_FLUID_X,
                BOTTLING_ROW_2_Y,
                List.of(
                        Component.translatable("jei.imprint.knowledge_extractor_info.tooltip.knowledge_fluid")
                                .withStyle(ChatFormatting.AQUA),
                        gray("jei.imprint.knowledge_extractor_info.tooltip.knowledge_1000.1")
                )
        );

        drawArrow(graphics, BOTTLING_ARROW_X, BOTTLING_ROW_2_Y);

        drawDisplayItem(
                graphics,
                new ItemStack(ModFluids.EXPERIENCE_BUCKET.get()),
                BOTTLING_RESULT_X,
                BOTTLING_ROW_2_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.knowledge_bucket.1")
                )
        );
    }

    // ======================================================================
    // Page 4: 结构模块
    //
    // 布局：
    // [效率增幅模块]        [知识方石]
    // ======================================================================

    private void drawModules(GuiGraphics graphics) {
        drawCentered(
                graphics,
                Component.translatable("jei.imprint.knowledge_extractor_info.page.modules"),
                PAGE_CONTENT_TITLE_Y,
                0x6A4C8A
        );

        drawDisplayItem(
                graphics,
                new ItemStack(ModBlocks.ACCELERATOR.get()),
                MODULE_ACCELERATOR_X,
                MODULE_ITEM_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.accelerator.1"),
                        gray("jei.imprint.knowledge_extractor_info.tooltip.accelerator.2")
                )
        );

        drawDisplayItem(
                graphics,
                new ItemStack(ModBlocks.EXPERIENCE_VENT.get()),
                MODULE_VENT_X,
                MODULE_ITEM_Y,
                List.of(
                        gray("jei.imprint.knowledge_extractor_info.tooltip.vent.1"),
                        gray("jei.imprint.knowledge_extractor_info.tooltip.vent.2")
                )
        );
    }

    // ======================================================================
    // 绘制工具：箭头、知识流体、动画帧
    // ======================================================================

    private void drawArrow(GuiGraphics graphics, int x, int y) {
        graphics.blit(
                ARROW_TEXTURE,
                x,
                y,
                0,
                0,
                ARROW_WIDTH,
                ARROW_HEIGHT,
                ARROW_WIDTH,
                ARROW_HEIGHT
        );
    }

    private void drawKnowledgeFluidDisplay(
            GuiGraphics graphics,
            int x,
            int y,
            List<Component> tooltip
    ) {
        drawFluidIcon(graphics, x, y);

        // ItemStack.EMPTY 表示这是“伪物品显示”，tooltip 不显示物品名，只显示自定义说明。
        displayItems.add(new DisplayItem(ItemStack.EMPTY, x, y, tooltip));
    }

    private void drawFluidIcon(GuiGraphics graphics, int x, int y) {
        long gameTime = Minecraft.getInstance().level == null
                ? System.currentTimeMillis() / 50L
                : Minecraft.getInstance().level.getGameTime();

        int sequenceIndex = (int) ((gameTime / 2) % KNOWLEDGE_FLUID_FRAMES.length);
        int frame = KNOWLEDGE_FLUID_FRAMES[sequenceIndex];

        graphics.blit(
                KNOWLEDGE_FLUID_TEXTURE,
                x,
                y,
                0,
                frame * FLUID_FRAME_SIZE,
                FLUID_FRAME_SIZE,
                FLUID_FRAME_SIZE,
                FLUID_TEXTURE_WIDTH,
                FLUID_TEXTURE_HEIGHT
        );
    }

    private void drawKnowledgeExtractorModelDisplay(
            GuiGraphics graphics,
            int x,
            int y,
            List<Component> tooltip
    ) {
        BakedModelPreviewRenderer.render(
                graphics.pose(),
                KNOWLEDGE_EXTRACTOR_FORMED_MODEL,
                x + 8,
                y + 4,
                6.0F,
                25.0F,
                -45.0F
        );

        displayItems.add(new DisplayItem(ItemStack.EMPTY, x, y, tooltip));
    }
}
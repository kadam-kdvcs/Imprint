package org.kdvcs.imprint.datagen;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.init.ModItems;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class RecipeProviderGenerator extends RecipeProvider implements IConditionBuilder {

    public RecipeProviderGenerator(PackOutput p_248933_) {
        super(p_248933_);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> p_251297_) {

        //recipe area
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.IMPRINT_CONDENSER.get())
                .pattern("ABA")
                .pattern("CDC")
                .pattern("EFE")
                .define('A', Items.AMETHYST_SHARD)
                .define('B', Items.BLAZE_ROD)
                .define('C', ModBlocks.IMPRINT_ASSEMBLY.get())
                .define('D', ModItems.EMBER_POWDER.get())
                .define('E', Items.DIAMOND)
                .define('F', Items.ENDER_EYE)
                .unlockedBy(getHasName(ModBlocks.IMPRINT_CONDENSER.get()), has(ModBlocks.IMPRINT_CONDENSER.get()))
                .save(p_251297_);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.KNOWLEDGE_EXTRACTOR.get())
                .pattern("ABA")
                .pattern("CDC")
                .pattern("EFE")
                .define('A', Items.QUARTZ)
                .define('B', Items.GRINDSTONE)
                .define('C', Items.BOOK)
                .define('D', ModBlocks.IMPRINT_ASSEMBLY.get())
                .define('E', Items.REDSTONE)
                .define('F', Items.LAPIS_LAZULI)
                .unlockedBy(getHasName(ModBlocks.IMPRINT_CONDENSER.get()), has(ModBlocks.IMPRINT_CONDENSER.get()))
                .save(p_251297_);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.KNOWLEDGE_CRYSTAL.get())
                .pattern("ADA")
                .pattern("CDC")
                .pattern("EEE")
                .define('A', ModItems.RESONITE_INGOT.get())
                .define('C', Items.BOOK)
                .define('D', Items.AMETHYST_SHARD)
                .define('E', Blocks.CALCITE)
                .unlockedBy(getHasName(ModBlocks.KNOWLEDGE_CRYSTAL.get()), has(ModBlocks.KNOWLEDGE_CRYSTAL.get()))
                .save(p_251297_);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RESONITE_CRYSTAL_ALLOY_INGOT.get(), 4)
                .pattern("ABA")
                .pattern("BAB")
                .pattern("ABA")
                .define('A', ModItems.RESONITE_INGOT.get())
                .define('B', Items.AMETHYST_SHARD)
                .unlockedBy(getHasName(ModItems.RESONITE_CRYSTAL_ALLOY_INGOT.get()), has(ModItems.RESONITE_CRYSTAL_ALLOY_INGOT.get()))
                .save(p_251297_);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.IMPRINT_ASSEMBLY.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .define('A', ModItems.RESONITE_CRYSTAL_ALLOY_INGOT.get())
                .define('B', Items.DIAMOND)
                .define('C', Items.GOLD_BLOCK)
                .unlockedBy(getHasName(ModBlocks.IMPRINT_ASSEMBLY.get()), has(ModBlocks.IMPRINT_ASSEMBLY.get()))
                .save(p_251297_);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RESONITE_INGOT.get())
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.RESONITE_NUGGET.get())
                .unlockedBy(getHasName(ModItems.RESONITE_INGOT.get()), has(ModItems.RESONITE_INGOT.get()))
                .save(p_251297_);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.RESONITE_NUGGET.get(),9)
                .requires(ModItems.RESONITE_INGOT.get())
                .unlockedBy(getHasName(ModItems.RESONITE_NUGGET.get()), has(ModItems.RESONITE_NUGGET.get()))
                .save(p_251297_);
    }

    protected static void oreSmelting(Consumer<FinishedRecipe> p_250654_, List<ItemLike> p_250172_,
                                      RecipeCategory p_250588_, ItemLike p_251868_, float p_250789_, int p_252144_, String p_251687_) {
        oreCooking(p_250654_, RecipeSerializer.SMELTING_RECIPE,
                p_250172_, p_250588_, p_251868_, p_250789_, p_252144_, p_251687_,
                "_from_smelting");
    }

    protected static void oreBlasting(Consumer<FinishedRecipe> p_248775_, List<ItemLike> p_251504_,
                                      RecipeCategory p_248846_, ItemLike p_249735_, float p_248783_, int p_250303_, String p_251984_) {
        oreCooking(p_248775_, RecipeSerializer.BLASTING_RECIPE, p_251504_, p_248846_, p_249735_, p_248783_, p_250303_, p_251984_,
                "_from_blasting");
    }

    protected static void oreCooking(Consumer<FinishedRecipe> p_250791_, RecipeSerializer<? extends AbstractCookingRecipe> p_251817_, List<ItemLike> p_249619_, RecipeCategory p_251154_, ItemLike p_250066_, float p_251871_, int p_251316_, String p_251450_, String p_249236_) {
        for(ItemLike itemlike : p_249619_) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemlike), p_251154_, p_250066_, p_251871_, p_251316_, p_251817_)
                    .group(p_251450_).unlockedBy(getHasName(itemlike), has(itemlike))
                    .save(p_250791_, Imprint.MODID + ":" + getItemName(p_250066_) + p_249236_ + "_" + getItemName(itemlike));
        }

    }

    private static void smeltingWithCount(
            Consumer<FinishedRecipe> out,
            Ingredient ingredient,
            ItemStack result,
            float xp,
            int time,
            ResourceLocation id
    ) {
        out.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(JsonObject json) {
                json.addProperty("type", "minecraft:smelting");
                json.add("ingredient", ingredient.toJson());

                JsonObject res = new JsonObject();
                res.addProperty("item", BuiltInRegistries.ITEM.getKey(result.getItem()).toString());
                if (result.getCount() != 1) res.addProperty("count", result.getCount());
                json.add("result", res);

                json.addProperty("experience", xp);
                json.addProperty("cookingtime", time);
            }

            @Override public ResourceLocation getId() { return id; }
            @Override public RecipeSerializer<?> getType() { return RecipeSerializer.SMELTING_RECIPE; }

            @Override public @Nullable JsonObject serializeAdvancement() { return null; }
            @Override public @Nullable ResourceLocation getAdvancementId() { return null; }
        });
    }
}

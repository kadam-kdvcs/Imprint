package org.kdvcs.imprint.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.Imprint;

import java.util.Map;

public class KnowledgeExtractorRecipe implements Recipe<SimpleContainer> {

    private final Ingredient input;
    private final ItemStack output;
    private final ResourceLocation id;

    private final int maxProgress;
    private final int baseExperience;
    private final int experiencePerPoint;

    private final int baseOutput;
    private final int outputScorePerItem;
    private final int maxOutput;

    public KnowledgeExtractorRecipe(
            Ingredient input,
            ItemStack output,
            ResourceLocation id,
            int maxProgress,
            int baseExperience,
            int experiencePerPoint,
            int baseOutput,
            int outputScorePerItem,
            int maxOutput
    ) {
        this.input = input;
        this.output = output;
        this.id = id;
        this.maxProgress = maxProgress;
        this.baseExperience = baseExperience;
        this.experiencePerPoint = experiencePerPoint;
        this.baseOutput = baseOutput;
        this.outputScorePerItem = outputScorePerItem;
        this.maxOutput = maxOutput;
    }

    public int getDynamicMaxProgress(ItemStack input) {
        int base = getMaxProgress();
        int producedExperience = getExperienceAmount(input);

        int tier = Math.max(1, producedExperience / 250);

        double multiplier = switch (tier) {
            case 1 -> 0.75D;
            case 2 -> 1.0D;
            case 3 -> 1.25D;
            case 4 -> 1.5D;
            case 5 -> 1.85D;
            default -> 2.0D + Math.min(1.0D, (tier - 5) * 0.15D);
        };

        return Math.max(80, (int) (base * multiplier));
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public int getExperienceAmount(ItemStack enchantedBook) {
        int score = getEnchantmentScore(enchantedBook);
        return baseExperience + score * experiencePerPoint;
    }

    public ItemStack getDynamicResult(ItemStack enchantedBook) {
        ItemStack result = output.copy();

        int score = getEnchantmentScore(enchantedBook);
        int count = baseOutput + score / Math.max(1, outputScorePerItem);

        count = Math.max(1, Math.min(maxOutput, count));
        result.setCount(count);

        return result;
    }

    private int getEnchantmentScore(ItemStack stack) {
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);

        int score = 0;

        for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
            Enchantment enchantment = entry.getKey();
            int level = entry.getValue();

            score += level * getRarityWeight(enchantment);
        }

        return Math.max(1, score);
    }

    private int getRarityWeight(Enchantment enchantment) {
        return switch (enchantment.getRarity()) {
            case COMMON -> 1;
            case UNCOMMON -> 2;
            case RARE -> 4;
            case VERY_RARE -> 8;
        };
    }

    @Override
    public boolean matches(SimpleContainer container, Level level) {
        if (level.isClientSide()) {
            return false;
        }

        ItemStack inputStack = container.getItem(0);
        return !inputStack.isEmpty() && input.test(inputStack);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, input);
    }

    @Override
    public ItemStack assemble(SimpleContainer container, RegistryAccess registryAccess) {
        return getDynamicResult(container.getItem(0));
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return output.copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<KnowledgeExtractorRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "knowledge_extractor";
    }

    public static class Serializer implements RecipeSerializer<KnowledgeExtractorRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                new ResourceLocation(Imprint.MODID, "knowledge_extractor");

        @Override
        public KnowledgeExtractorRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "input"));
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "output"));

            int maxProgress = GsonHelper.getAsInt(json, "maxProgress", 200);
            int baseExperience = GsonHelper.getAsInt(json, "baseExperience", 250);
            int experiencePerPoint = GsonHelper.getAsInt(json, "experiencePerPoint", 25);

            int baseOutput = GsonHelper.getAsInt(json, "baseOutput", 1);
            int outputScorePerItem = GsonHelper.getAsInt(json, "outputScorePerItem", 8);
            int maxOutput = GsonHelper.getAsInt(json, "maxOutput", 8);

            return new KnowledgeExtractorRecipe(
                    input,
                    output,
                    id,
                    maxProgress,
                    baseExperience,
                    experiencePerPoint,
                    baseOutput,
                    outputScorePerItem,
                    maxOutput
            );
        }

        @Override
        public @Nullable KnowledgeExtractorRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient input = Ingredient.fromNetwork(buf);
            ItemStack output = buf.readItem();

            int maxProgress = buf.readVarInt();
            int baseExperience = buf.readVarInt();
            int experiencePerPoint = buf.readVarInt();

            int baseOutput = buf.readVarInt();
            int outputScorePerItem = buf.readVarInt();
            int maxOutput = buf.readVarInt();

            return new KnowledgeExtractorRecipe(
                    input,
                    output,
                    id,
                    maxProgress,
                    baseExperience,
                    experiencePerPoint,
                    baseOutput,
                    outputScorePerItem,
                    maxOutput
            );
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, KnowledgeExtractorRecipe recipe) {
            recipe.input.toNetwork(buf);
            buf.writeItem(recipe.output);

            buf.writeVarInt(recipe.maxProgress);
            buf.writeVarInt(recipe.baseExperience);
            buf.writeVarInt(recipe.experiencePerPoint);

            buf.writeVarInt(recipe.baseOutput);
            buf.writeVarInt(recipe.outputScorePerItem);
            buf.writeVarInt(recipe.maxOutput);
        }
    }
}
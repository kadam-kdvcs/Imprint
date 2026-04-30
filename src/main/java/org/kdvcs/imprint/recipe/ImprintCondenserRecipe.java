package org.kdvcs.imprint.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.core.registries.Registries;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.Imprint;

public class ImprintCondenserRecipe implements Recipe<SimpleContainer> {

    private final CountedIngredient inputA;
    private final CountedIngredient inputB;
    private final ItemStack output;
    private final ResourceLocation id;
    private final int maxProgress;

    public ImprintCondenserRecipe(CountedIngredient inputA,
                                  CountedIngredient inputB,
                                  ItemStack output,
                                  ResourceLocation id,
                                  int maxProgress) {
        this.inputA = inputA;
        this.inputB = inputB;
        this.output = output;
        this.id = id;
        this.maxProgress = maxProgress;
    }

    public CountedIngredient getInputA() {
        return inputA;
    }

    public CountedIngredient getInputB() {
        return inputB;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    @Override
    public boolean matches(SimpleContainer container, Level level) {
        if (level.isClientSide()) {
            return false;
        }

        ItemStack slot0 = container.getItem(0);
        ItemStack slot1 = container.getItem(1);

        return matchesCountedIngredient(inputA, slot0)
                && matchesCountedIngredient(inputB, slot1);
    }

    private boolean matchesCountedIngredient(CountedIngredient input, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        boolean matched;

        if (input.tagId != null) {
            TagKey<Item> tagKey = TagKey.create(Registries.ITEM, input.tagId);
            matched = stack.is(tagKey);
        } else {
            matched = input.ingredient.test(stack);
        }

        return matched && stack.getCount() >= input.count;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, inputA.ingredient, inputB.ingredient);
    }

    @Override
    public ItemStack assemble(SimpleContainer container, RegistryAccess registryAccess) {
        return output.copy();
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

    public static class Type implements RecipeType<ImprintCondenserRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "imprint_condenser";
    }

    public static class Serializer implements RecipeSerializer<ImprintCondenserRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                new ResourceLocation(Imprint.MODID, "imprint_condenser");

        @Override
        public ImprintCondenserRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray ingredients = GsonHelper.getAsJsonArray(json, "ingredients");

            CountedIngredient inputA = CountedIngredient.fromJson(ingredients.get(0).getAsJsonObject());
            CountedIngredient inputB = CountedIngredient.fromJson(ingredients.get(1).getAsJsonObject());

            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "output"));
            int maxProgress = GsonHelper.getAsInt(json, "maxProgress", 200);

            return new ImprintCondenserRecipe(inputA, inputB, output, id, maxProgress);
        }

        @Override
        public @Nullable ImprintCondenserRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            CountedIngredient inputA = CountedIngredient.fromNetwork(buf);
            CountedIngredient inputB = CountedIngredient.fromNetwork(buf);
            ItemStack output = buf.readItem();
            int maxProgress = buf.readVarInt();

            return new ImprintCondenserRecipe(inputA, inputB, output, id, maxProgress);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, ImprintCondenserRecipe recipe) {
            recipe.inputA.toNetwork(buf);
            recipe.inputB.toNetwork(buf);
            buf.writeItem(recipe.output);
            buf.writeVarInt(recipe.maxProgress);
        }
    }
}
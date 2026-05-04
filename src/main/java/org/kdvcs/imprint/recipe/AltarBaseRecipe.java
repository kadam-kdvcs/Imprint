package org.kdvcs.imprint.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.init.ModRecipeTypes;

public class AltarBaseRecipe implements Recipe<SimpleContainer> {

    private final ResourceLocation id;
    private final Ingredient input;
    private final ItemStack output;
    private final int dangerLevel;

    public AltarBaseRecipe(
            ResourceLocation id,
            Ingredient input,
            ItemStack output,
            int dangerLevel
    ) {
        this.id = id;
        this.input = input;
        this.output = output;
        this.dangerLevel = Math.max(1, Math.min(5, dangerLevel));
    }

    public Ingredient getInput() {
        return input;
    }

    public int getDangerLevel() {
        return dangerLevel;
    }

    @Override
    public boolean matches(SimpleContainer container, Level level) {
        return input.test(container.getItem(0));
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

    public static class Type implements RecipeType<AltarBaseRecipe> {
        public static final AltarBaseRecipe.Type INSTANCE = new AltarBaseRecipe.Type();
        public static final String ID = "altar_base";
    }

    public static class Serializer implements RecipeSerializer<AltarBaseRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                new ResourceLocation(Imprint.MODID, "altar_base");

        @Override
        public AltarBaseRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "input"));
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "output"));
            int dangerLevel = GsonHelper.getAsInt(json, "danger_level", 1);

            return new AltarBaseRecipe(recipeId, input, output, dangerLevel);
        }

        @Override
        public AltarBaseRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            Ingredient input = Ingredient.fromNetwork(buffer);
            ItemStack output = buffer.readItem();
            int dangerLevel = buffer.readVarInt();

            return new AltarBaseRecipe(recipeId, input, output, dangerLevel);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, AltarBaseRecipe recipe) {
            recipe.input.toNetwork(buffer);
            buffer.writeItem(recipe.output);
            buffer.writeVarInt(recipe.dangerLevel);
        }
    }
}
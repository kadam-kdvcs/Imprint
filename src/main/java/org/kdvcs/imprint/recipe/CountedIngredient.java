package org.kdvcs.imprint.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

public class CountedIngredient {
    public final Ingredient ingredient;
    public final int count;

    @Nullable
    public final ResourceLocation tagId;

    public CountedIngredient(Ingredient ingredient, int count, @Nullable ResourceLocation tagId) {
        this.ingredient = ingredient;
        this.count = count;
        this.tagId = tagId;
    }

    public CountedIngredient(Ingredient ingredient, int count) {
        this(ingredient, count, null);
    }

    public static CountedIngredient fromJson(JsonObject json) {
        Ingredient ingredient = Ingredient.fromJson(json);
        int count = GsonHelper.getAsInt(json, "count", 1);

        ResourceLocation tagId = null;
        if (json.has("tag")) {
            tagId = new ResourceLocation(GsonHelper.getAsString(json, "tag"));
        }

        return new CountedIngredient(ingredient, count, tagId);
    }

    public void toNetwork(FriendlyByteBuf buf) {
        ingredient.toNetwork(buf);
        buf.writeVarInt(count);

        buf.writeBoolean(tagId != null);
        if (tagId != null) {
            buf.writeResourceLocation(tagId);
        }
    }

    public static CountedIngredient fromNetwork(FriendlyByteBuf buf) {
        Ingredient ingredient = Ingredient.fromNetwork(buf);
        int count = buf.readVarInt();

        ResourceLocation tagId = null;
        if (buf.readBoolean()) {
            tagId = buf.readResourceLocation();
        }

        return new CountedIngredient(ingredient, count, tagId);
    }
}
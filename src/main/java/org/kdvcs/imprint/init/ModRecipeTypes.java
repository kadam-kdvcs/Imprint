package org.kdvcs.imprint.init;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.recipe.AltarBaseRecipe;
import org.kdvcs.imprint.recipe.ImprintCondenserRecipe;
import org.kdvcs.imprint.recipe.KnowledgeExtractorRecipe;

public class ModRecipeTypes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Imprint.MODID);

    public static final RegistryObject<RecipeSerializer<ImprintCondenserRecipe>> IMPRINT_CONDENSER_SERIALIZER =
            SERIALIZERS.register("imprint_condenser", () -> ImprintCondenserRecipe.Serializer.INSTANCE);

    public static final RegistryObject<RecipeSerializer<KnowledgeExtractorRecipe>> KNOWLEDGE_EXTRACTOR_SERIALIZER =
            SERIALIZERS.register("knowledge_extractor", () -> KnowledgeExtractorRecipe.Serializer.INSTANCE);

    public static final RegistryObject<RecipeSerializer<AltarBaseRecipe>> ALTAR_BASE_SERIALIZER =
            SERIALIZERS.register("altar_base", () -> AltarBaseRecipe.Serializer.INSTANCE);

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}
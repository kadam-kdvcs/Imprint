package org.kdvcs.imprint.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.fluid.ModFluids;

import java.util.concurrent.CompletableFuture;

public class FluidTagProvider extends FluidTagsProvider {

    public FluidTagProvider(PackOutput packOutput,
                               CompletableFuture<HolderLookup.Provider> lookupProvider,
                               @Nullable ExistingFileHelper existingFileHelper) {
        super(packOutput, lookupProvider, Imprint.MODID, existingFileHelper);
    }

    private static TagKey<Fluid> forgeTag(String name) {
        return TagKey.create(Registries.FLUID, new ResourceLocation("forge", name));
    }

    public static final TagKey<Fluid> FORGE_EXPERIENCE = forgeTag("experience");

    @Override
    protected void addTags(HolderLookup.Provider lookupProvider) {

        this.tag(FORGE_EXPERIENCE)
                .add(ModFluids.SOURCE_EXPERIENCE.get());
    }
}

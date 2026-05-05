package org.kdvcs.imprint.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.fluid.ModFluids;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Imprint.MODID);

    public static final RegistryObject<CreativeModeTab> IMPRINT =
            CREATIVE_MODE_TABS.register("imprint",
                    () -> CreativeModeTab.builder()
                            .icon(() -> new ItemStack(ModItems.BLAZE_IMPRINT_FRAGMENT.get()))
                            .title(Component.translatable("tab.imprint"))
                            .displayItems((itemDisplayParameters, output) -> {

                                output.accept(ModItems.BLAZE_IMPRINT_FRAGMENT.get());
                                output.accept(ModItems.WITHER_SKELETON_IMPRINT_FRAGMENT.get());
                                output.accept(ModItems.ZOMBIE_IMPRINT_FRAGMENT.get());
                                output.accept(ModItems.SHULKER_IMPRINT_FRAGMENT.get());
                                output.accept(ModItems.SKELETON_IMPRINT_FRAGMENT.get());
                                output.accept(ModItems.GHAST_IMPRINT_FRAGMENT.get());
                                output.accept(ModItems.CREEPER_IMPRINT_FRAGMENT.get());

                                output.accept(ModItems.DORMANT_BLAZE_IMPRINT.get());
                                output.accept(ModItems.DORMANT_WITHER_SKELETON_IMPRINT.get());
                                output.accept(ModItems.DORMANT_ZOMBIE_IMPRINT.get());
                                output.accept(ModItems.DORMANT_SHULKER_IMPRINT.get());
                                output.accept(ModItems.DORMANT_SKELETON_IMPRINT.get());
                                output.accept(ModItems.DORMANT_GHAST_IMPRINT.get());
                                output.accept(ModItems.DORMANT_CREEPER_IMPRINT.get());

                                output.accept(ModItems.RESONITE_INGOT.get());
                                output.accept(ModItems.RESONITE_NUGGET.get());
                                output.accept(ModItems.RESONITE_CRYSTAL_ALLOY_INGOT.get());
                                output.accept(ModItems.EMBER_POWDER.get());
                                output.accept(ModBlocks.KNOWLEDGE_CRYSTAL.get());
                                output.accept(ModBlocks.IMPRINT_ASSEMBLY.get());
                                output.accept(ModBlocks.IMPRINT_CONDENSER.get());
                                output.accept(ModBlocks.KNOWLEDGE_EXTRACTOR.get());
                                output.accept(ModBlocks.SCHOLARLY_INSIGHT_COURT.get());
                                output.accept(ModBlocks.ALTAR_BASE.get());
                                output.accept(ModBlocks.AWAKENING_BOOKSHELF.get());
                                output.accept(ModBlocks.EXPERIENCE_VENT.get());
                                output.accept(ModBlocks.DEPLETED_KNOWLEDGE_STONE.get());
                                output.accept(ModBlocks.ACCELERATOR.get());
                                output.accept(ModBlocks.STRUCTURE_INTERFACE_NODE.get());
                                output.accept(ModFluids.EXPERIENCE_BUCKET.get());
                                output.accept(ModItems.INSIGHT_WAND.get());

                            })
                            .build());

    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
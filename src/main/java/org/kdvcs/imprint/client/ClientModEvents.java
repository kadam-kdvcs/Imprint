package org.kdvcs.imprint.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.client.renderer.AltarBaseRenderer;
import org.kdvcs.imprint.client.renderer.ImprintCondenserRenderer;
import org.kdvcs.imprint.client.renderer.KnowledgeCrystalRenderer;
import org.kdvcs.imprint.client.renderer.KnowledgeExtractorRenderer;
import org.kdvcs.imprint.container.screen.ImprintCondenserScreen;
import org.kdvcs.imprint.container.screen.KnowledgeCrystalScreen;
import org.kdvcs.imprint.container.screen.KnowledgeExtractorScreen;
import org.kdvcs.imprint.container.screen.StructureInterfaceNodeScreen;
import org.kdvcs.imprint.init.ModBlockEntities;
import org.kdvcs.imprint.init.ModMenuTypes;

@Mod.EventBusSubscriber(modid = Imprint.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        registerScreens();
    }

    private static void registerScreens() {
        MenuScreens.register(
                ModMenuTypes.IMPRINT_CONDENSER_MENU.get(),
                ImprintCondenserScreen::new
        );
        MenuScreens.register(
                ModMenuTypes.KNOWLEDGE_EXTRACTOR_MENU.get(),
                KnowledgeExtractorScreen::new
        );
        MenuScreens.register(
                ModMenuTypes.KNOWLEDGE_CRYSTAL_MENU.get(),
                KnowledgeCrystalScreen::new
        );
        MenuScreens.register(
                ModMenuTypes.STRUCTURE_INTERFACE_NODE_MENU.get(),
                StructureInterfaceNodeScreen::new
        );
    }

    @SubscribeEvent
    public static void registerBER(EntityRenderersEvent.RegisterRenderers event) {
        BlockEntityRenderers.register(
                ModBlockEntities.IMPRINT_CONDENSER_BE.get(),
                ImprintCondenserRenderer::new
        );
        BlockEntityRenderers.register(
                ModBlockEntities.KNOWLEDGE_EXTRACTOR_BE.get(),
                KnowledgeExtractorRenderer::new
        );
        BlockEntityRenderers.register(
                ModBlockEntities.KNOWLEDGE_CRYSTAL_BE.get(),
                KnowledgeCrystalRenderer::new
        );
        BlockEntityRenderers.register(
                ModBlockEntities.ALTAR_BASE_BE.get(),
                AltarBaseRenderer::new
        );
    }
}
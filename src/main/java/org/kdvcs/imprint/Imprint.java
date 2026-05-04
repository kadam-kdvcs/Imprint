package org.kdvcs.imprint;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.kdvcs.imprint.config.ImprintCommonConfig;
import org.kdvcs.imprint.event.RitualProtectionEvents;
import org.kdvcs.imprint.fluid.ModFluidTypes;
import org.kdvcs.imprint.fluid.ModFluids;
import org.kdvcs.imprint.init.*;
import org.kdvcs.imprint.loot.ModLootModifiers;
import org.kdvcs.imprint.network.ModMessages;
import org.slf4j.Logger;

@Mod(Imprint.MODID)
public class Imprint {

    public static final String MODID = "imprint";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Imprint() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModRecipeTypes.register(modEventBus);
        ModSounds.register(modEventBus);

        ModFluids.register(modEventBus);
        ModFluidTypes.register(modEventBus);

        ModMessages.register();

        ModLootModifiers.register(modEventBus);
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                ImprintCommonConfig.COMMON_SPEC
        );
        modEventBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(RitualProtectionEvents.class);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
        });
    }
}

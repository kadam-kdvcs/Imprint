package org.kdvcs.imprint.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.kdvcs.imprint.Imprint;

@Mod.EventBusSubscriber(
        modid = Imprint.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ClientModelEvents {

    public static final ResourceLocation EXPERIENCE_VENT_OVERLAY =
            new ResourceLocation(Imprint.MODID, "block/experience_vent_overlay");
    public static final ResourceLocation KNOWLEDGE_EXTRACTOR_FORMED =
            new ResourceLocation(Imprint.MODID, "block/knowledge_extractor_formed");
    public static final ResourceLocation KNOWLEDGE_CRYSTAL_GLOW =
            new ResourceLocation(Imprint.MODID, "block/knowledge_crystal_glow");

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(EXPERIENCE_VENT_OVERLAY);
        event.register(KNOWLEDGE_EXTRACTOR_FORMED);
        event.register(KNOWLEDGE_CRYSTAL_GLOW);
    }
}
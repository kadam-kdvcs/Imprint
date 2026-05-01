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

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(EXPERIENCE_VENT_OVERLAY);
    }
}
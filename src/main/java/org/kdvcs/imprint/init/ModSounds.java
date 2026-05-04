package org.kdvcs.imprint.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.Imprint;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Imprint.MODID);

    public static final RegistryObject<SoundEvent> IMPRINT_CONDENSER = registerSoundEvents("imprint_condenser");
    public static final RegistryObject<SoundEvent> KNOWLEDGE_EXTRACTOR = registerSoundEvents("knowledge_extractor");
    public static final RegistryObject<SoundEvent> SCHOLARLY_INSIGHT_COURT = registerSoundEvents("scholarly_insight_court");

    private static RegistryObject<SoundEvent> registerSoundEvents(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Imprint.MODID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}

package org.kdvcs.imprint.fluid;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.common.SoundAction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;
import org.kdvcs.imprint.Imprint;

public class ModFluidTypes {

    //region Fluid Textures
    public static final ResourceLocation EXPERIENCE_STILL_RL = new ResourceLocation(Imprint.MODID, "block/fluid/experience");
    public static final ResourceLocation EXPERIENCE_FLOWING_RL = new ResourceLocation(Imprint.MODID, "block/fluid/experience");
    public static final ResourceLocation EXPERIENCE_OVERLAY_RL = new ResourceLocation(Imprint.MODID, "block/fluid/experience");
    //endregion

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Imprint.MODID);

    private static RegistryObject<FluidType> register(String name,
                                                      ResourceLocation stillTexture,
                                                      ResourceLocation flowingTexture,
                                                      ResourceLocation overlayTexture,
                                                      int colorARGB,
                                                      Vector3f fogColor,
                                                      FluidType.Properties properties) {
        return FLUID_TYPES.register(name, () -> new BaseFluidType(
                stillTexture, flowingTexture, overlayTexture,
                colorARGB, fogColor, properties));
    }

    //region Fluid Types
    public static final RegistryObject<FluidType> EXPERIENCE_TYPE = register(
            "experience_fluidf",
            EXPERIENCE_STILL_RL,
            EXPERIENCE_FLOWING_RL,
            EXPERIENCE_OVERLAY_RL,
            0xFFFFFFFF,
            new Vector3f(1.0f, 1.0f, 1.0f),
            FluidType.Properties.create().lightLevel(2).density(100).viscosity(20).canSwim(false).canPushEntity(false)
                    .sound(SoundAction.get("drink"), SoundEvents.HONEY_DRINK)
    );
    //endregion

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
    }
}

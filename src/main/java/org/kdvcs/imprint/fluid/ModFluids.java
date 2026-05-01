package org.kdvcs.imprint.fluid;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.Imprint;

public class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, Imprint.MODID);
    public static final DeferredRegister<Item> FLUID_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Imprint.MODID);

    //region Fluid Block Registration
    public static final RegistryObject<FlowingFluid> SOURCE_EXPERIENCE = FLUIDS.register("experience_fluid",
            () -> new ForgeFlowingFluid.Source(ModFluids.EXPERIENCE_PROPERTIES));
    public static final RegistryObject<FlowingFluid> FLOWING_EXPERIENCE = FLUIDS.register("flowing_experience",
            () -> new ForgeFlowingFluid.Flowing(ModFluids.EXPERIENCE_PROPERTIES));
    //endregion

    //region BucketItem & Properties
    public static final RegistryObject<Item> EXPERIENCE_BUCKET =
            FLUID_ITEMS.register("experience_bucket",
                    () -> new BucketItem(SOURCE_EXPERIENCE,
                            new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final ForgeFlowingFluid.Properties EXPERIENCE_PROPERTIES = new ForgeFlowingFluid.Properties(
            ModFluidTypes.EXPERIENCE_TYPE, SOURCE_EXPERIENCE, FLOWING_EXPERIENCE)
            .slopeFindDistance(8).levelDecreasePerBlock(2)
            .bucket(EXPERIENCE_BUCKET);
    //endregion

    public static void register(IEventBus eventBus) {
        FLUIDS.register(eventBus);
        FLUID_ITEMS.register(eventBus);
    }
}

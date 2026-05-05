package org.kdvcs.imprint.init;

import net.minecraft.ChatFormatting;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.item.block.KnowledgeCrystalBlockItem;
import org.kdvcs.imprint.item.tool.InsightWand;
import org.kdvcs.imprint.util.inventory.TooltipItemBase;

import java.util.function.Consumer;
import java.util.function.Function;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Imprint.MODID);

    //region Item Area
    public static final RegistryObject<Item> BLAZE_IMPRINT_FRAGMENT = registerItem("blaze_imprint_fragment");
    public static final RegistryObject<Item> DORMANT_BLAZE_IMPRINT = registerItem("dormant_blaze_imprint");

    public static final RegistryObject<Item> ZOMBIE_IMPRINT_FRAGMENT = registerItem("zombie_imprint_fragment");
    public static final RegistryObject<Item> DORMANT_ZOMBIE_IMPRINT = registerItem("dormant_zombie_imprint");

    public static final RegistryObject<Item> WITHER_SKELETON_IMPRINT_FRAGMENT = registerItem("wither_skeleton_imprint_fragment");
    public static final RegistryObject<Item> DORMANT_WITHER_SKELETON_IMPRINT = registerItem("dormant_wither_skeleton_imprint");

    public static final RegistryObject<Item> SHULKER_IMPRINT_FRAGMENT = registerItem("shulker_imprint_fragment");
    public static final RegistryObject<Item> DORMANT_SHULKER_IMPRINT = registerItem("dormant_shulker_imprint");

    public static final RegistryObject<Item> SKELETON_IMPRINT_FRAGMENT = registerItem("skeleton_imprint_fragment");
    public static final RegistryObject<Item> DORMANT_SKELETON_IMPRINT = registerItem("dormant_skeleton_imprint");

    public static final RegistryObject<Item> GHAST_IMPRINT_FRAGMENT = registerItem("ghast_imprint_fragment");
    public static final RegistryObject<Item> DORMANT_GHAST_IMPRINT = registerItem("dormant_ghast_imprint");

    public static final RegistryObject<Item> CREEPER_IMPRINT_FRAGMENT = registerItem("creeper_imprint_fragment");
    public static final RegistryObject<Item> DORMANT_CREEPER_IMPRINT = registerItem("dormant_creeper_imprint");

    public static final RegistryObject<Item> RESONITE_INGOT = registerItem("resonite_ingot");
    public static final RegistryObject<Item> RESONITE_NUGGET = registerItem("resonite_nugget");
    public static final RegistryObject<Item> RESONITE_CRYSTAL_ALLOY_INGOT = registerItem("resonite_crystal_alloy_ingot");
    public static final RegistryObject<Item> EMBER_POWDER = registerItem("ember_powder",
                    props -> new TooltipItemBase(props,
                            new TooltipItemBase.TooltipLine("ember_powder.tooltip", ChatFormatting.GRAY)
                    ));

    public static final RegistryObject<Item> KNOWLEDGE_CRYSTAL =
            ITEMS.register("knowledge_crystal",
                    () -> new KnowledgeCrystalBlockItem(
                            ModBlocks.KNOWLEDGE_CRYSTAL.get(),
                            new Item.Properties()
                    )
            );

    public static final RegistryObject<Item> INSIGHT_WAND =
            ITEMS.register("insight_wand", InsightWand::new);

    //end region

    private static RegistryObject<Item> registerItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> registerItem(String name, Function<Item.Properties, Item> factory) {
        return ITEMS.register(name, () -> factory.apply(new Item.Properties()));
    }

    private static RegistryObject<Item> registerSimplePropItem(String name, Consumer<Item.Properties> propertiesModifier) {
        return ITEMS.register(name, () -> {
            Item.Properties props = new Item.Properties();
            propertiesModifier.accept(props);
            return new Item(props);
        });
    }

    private static RegistryObject<Item> registerFoodItem(String name, FoodProperties food) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().food(food)));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
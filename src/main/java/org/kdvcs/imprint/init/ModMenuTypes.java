package org.kdvcs.imprint.init;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.container.menu.ImprintCondenserMenu;
import org.kdvcs.imprint.container.menu.KnowledgeCrystalMenu;
import org.kdvcs.imprint.container.menu.KnowledgeExtractorMenu;
import org.kdvcs.imprint.container.menu.StructureInterfaceNodeMenu;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Imprint.MODID);

    //region
    public static final RegistryObject<MenuType<StructureInterfaceNodeMenu>>
            STRUCTURE_INTERFACE_NODE_MENU =
            registerMenuType("structure_interface_node_menu",
                    StructureInterfaceNodeMenu::new);

    public static final RegistryObject<MenuType<ImprintCondenserMenu>>
            IMPRINT_CONDENSER_MENU =
            registerMenuType("imprint_condenser_menu",
                    ImprintCondenserMenu::new);

    public static final RegistryObject<MenuType<KnowledgeExtractorMenu>>
            KNOWLEDGE_EXTRACTOR_MENU =
            registerMenuType("knowledge_extractor_menu",
                    KnowledgeExtractorMenu::new);

    public static final RegistryObject<MenuType<KnowledgeCrystalMenu>>
            KNOWLEDGE_CRYSTAL_MENU =
            registerMenuType("knowledge_crystal_menu",
                    KnowledgeCrystalMenu::new);

    //endregion

    private static <T extends AbstractContainerMenu> RegistryObject<MenuType<T>> registerMenuType(String name, IContainerFactory<T> factory) {
        return MENUS.register(name, () -> IForgeMenuType.create(factory));
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
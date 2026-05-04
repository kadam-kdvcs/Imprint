package org.kdvcs.imprint.client.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.blockentity.component.system.KnowledgeCrystalRepairRules;

@Mod.EventBusSubscriber(
        modid = Imprint.MODID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class KnowledgeCrystalRepairMaterialTooltipHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }

        int repairAmount = KnowledgeCrystalRepairRules.getRepairAmount(blockItem.getBlock());

        if (repairAmount <= 0) {
            return;
        }

        event.getToolTip().add(Component.translatable(
                "tooltip.imprint.knowledge_crystal.repair_material"
        ).withStyle(ChatFormatting.AQUA));

        event.getToolTip().add(Component.translatable(
                "tooltip.imprint.knowledge_crystal.repair_value",
                repairAmount
        ).withStyle(ChatFormatting.GREEN));
    }
}
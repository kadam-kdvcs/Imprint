package org.kdvcs.imprint.item.block;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import org.kdvcs.imprint.blockentity.component.KnowledgeCrystalBlockEntity;

import java.util.List;

public class KnowledgeCrystalBlockItem extends BlockItem {

    public KnowledgeCrystalBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        CompoundTag data = stack.getTagElement(KnowledgeCrystalBlockEntity.ITEM_DATA_TAG);

        int charge = KnowledgeCrystalBlockEntity.MAX_CHARGE;
        int maxCharge = KnowledgeCrystalBlockEntity.MAX_CHARGE;
        int threshold = KnowledgeCrystalBlockEntity.DEFAULT_RECOVERY_THRESHOLD;

        if (data != null) {
            charge = Math.max(0, Math.min(maxCharge, data.getInt("Charge")));

            if (data.contains("RecoveryThreshold")) {
                threshold = Math.max(1, Math.min(maxCharge, data.getInt("RecoveryThreshold")));
            }
        }

        tooltip.add(Component.translatable(
                "tooltip.imprint.knowledge_crystal.tooltip",
                charge,
                maxCharge
        ).withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.translatable(
                "tooltip.imprint.knowledge_crystal.aether",
                charge,
                maxCharge
        ).withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.translatable(
                "tooltip.imprint.knowledge_crystal.gate",
                threshold
        ).withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
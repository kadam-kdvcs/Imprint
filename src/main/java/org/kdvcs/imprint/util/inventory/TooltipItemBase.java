package org.kdvcs.imprint.util.inventory;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class TooltipItemBase extends Item {

    public static class TooltipLine {
        public final String key;
        public final ChatFormatting color;

        public TooltipLine(String key) {
            this(key, ChatFormatting.GRAY);
        }

        public TooltipLine(String key, ChatFormatting color) {
            this.key = key;
            this.color = color;
        }
    }

    private final TooltipLine[] tooltipLines;

    public TooltipItemBase(Properties properties, TooltipLine... tooltipLines) {
        super(properties);
        this.tooltipLines = tooltipLines;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        for (TooltipLine line : tooltipLines) {
            tooltip.add(Component.translatable(line.key).withStyle(line.color));
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }
}
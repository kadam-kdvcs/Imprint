package org.kdvcs.imprint.util.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class GuiTextUtil {

    public static void drawCenteredStringNoShadow(
            GuiGraphics guiGraphics,
            Font font,
            Object text,
            int centerX,
            int y,
            int color
    ) {
        FormattedCharSequence formatted;

        if (text instanceof String str) {
            formatted = Component.literal(str).getVisualOrderText();
        } else if (text instanceof Component comp) {
            formatted = comp.getVisualOrderText();
        } else if (text instanceof FormattedCharSequence seq) {
            formatted = seq;
        } else {
            throw new IllegalArgumentException("Unsupported text type: " + text.getClass());
        }

        int x = centerX - font.width(formatted) / 2;

        MultiBufferSource.BufferSource buffer =
                Minecraft.getInstance().renderBuffers().bufferSource();

        font.drawInBatch(
                formatted,
                x,
                y,
                color,
                false,
                guiGraphics.pose().last().pose(),
                buffer,
                Font.DisplayMode.NORMAL,
                0,
                15728880
        );

        buffer.endBatch();
    }
}
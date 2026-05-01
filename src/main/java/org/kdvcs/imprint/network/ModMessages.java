package org.kdvcs.imprint.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.network.packet.KnowledgeExtractorExperienceBarClickC2SPacket;

public class ModMessages {

    private static final String PROTOCOL_VERSION = "1.0";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Imprint.MODID, "messages"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.registerMessage(
                packetId++,
                KnowledgeExtractorExperienceBarClickC2SPacket.class,
                KnowledgeExtractorExperienceBarClickC2SPacket::toBytes,
                KnowledgeExtractorExperienceBarClickC2SPacket::new,
                KnowledgeExtractorExperienceBarClickC2SPacket::handle
        );
    }

    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }
}
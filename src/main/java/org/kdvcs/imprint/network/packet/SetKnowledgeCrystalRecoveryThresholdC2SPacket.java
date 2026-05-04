package org.kdvcs.imprint.network.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.kdvcs.imprint.blockentity.component.KnowledgeCrystalBlockEntity;

import java.util.function.Supplier;

public class SetKnowledgeCrystalRecoveryThresholdC2SPacket {

    private final BlockPos pos;
    private final int threshold;

    public SetKnowledgeCrystalRecoveryThresholdC2SPacket(BlockPos pos, int threshold) {
        this.pos = pos;
        this.threshold = threshold;
    }

    public SetKnowledgeCrystalRecoveryThresholdC2SPacket(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
        this.threshold = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeInt(threshold);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() -> {
            var player = context.getSender();

            if (player == null) {
                return;
            }

            if (player.distanceToSqr(
                    pos.getX() + 0.5D,
                    pos.getY() + 0.5D,
                    pos.getZ() + 0.5D
            ) > 64.0D) {
                return;
            }

            if (player.level().getBlockEntity(pos) instanceof KnowledgeCrystalBlockEntity crystal) {
                crystal.setRecoveryThreshold(threshold);
            }
        });

        context.setPacketHandled(true);
        return true;
    }
}
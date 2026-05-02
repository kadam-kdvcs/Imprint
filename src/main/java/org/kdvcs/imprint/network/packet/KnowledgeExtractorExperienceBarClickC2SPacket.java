package org.kdvcs.imprint.network.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;
import org.kdvcs.imprint.fluid.ModFluids;

import java.util.function.Supplier;

public class KnowledgeExtractorExperienceBarClickC2SPacket {

    private final BlockPos pos;

    public KnowledgeExtractorExperienceBarClickC2SPacket(BlockPos pos) {
        this.pos = pos;
    }

    public KnowledgeExtractorExperienceBarClickC2SPacket(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();

            if (player == null) {
                return;
            }

            BlockEntity be = player.level().getBlockEntity(pos);

            if (!(be instanceof KnowledgeExtractorBlockEntity extractor)) {
                return;
            }

            ItemStack carried = player.containerMenu.getCarried();

            if (carried.isEmpty()) {
                return;
            }

            if (carried.is(Items.GLASS_BOTTLE)) {
                handleGlassBottle(player, extractor, carried);
                return;
            }

            if (carried.is(Items.BUCKET)) {
                handleBucket(player, extractor, carried);
            }
        });

        context.setPacketHandled(true);
        return true;
    }

    private static void handleGlassBottle(
            ServerPlayer player,
            KnowledgeExtractorBlockEntity extractor,
            ItemStack carried
    ) {
        if (!extractor.drainExperience(250)) {
            return;
        }

        replaceCarriedItem(
                player,
                carried,
                new ItemStack(Items.EXPERIENCE_BOTTLE)
        );

        player.level().playSound(
                null,
                player.blockPosition(),
                SoundEvents.BOTTLE_FILL,
                SoundSource.BLOCKS,
                0.7f,
                1.25f
        );
    }

    private static void handleBucket(
            ServerPlayer player,
            KnowledgeExtractorBlockEntity extractor,
            ItemStack carried
    ) {
        if (!extractor.drainExperience(1000)) {
            return;
        }

        replaceCarriedItem(
                player,
                carried,
                new ItemStack(ModFluids.EXPERIENCE_BUCKET.get())
        );

        player.level().playSound(
                null,
                player.blockPosition(),
                SoundEvents.BUCKET_FILL,
                SoundSource.BLOCKS,
                0.8f,
                1.0f
        );
    }

    private static void replaceCarriedItem(
            ServerPlayer player,
            ItemStack carried,
            ItemStack result
    ) {
        if (carried.getCount() == 1) {
            player.containerMenu.setCarried(result);
        } else {
            carried.shrink(1);

            if (!player.getInventory().add(result)) {
                player.drop(result, false);
            }
        }

        player.containerMenu.broadcastChanges();
    }
}
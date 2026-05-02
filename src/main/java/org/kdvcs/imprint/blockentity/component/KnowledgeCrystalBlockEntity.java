package org.kdvcs.imprint.blockentity.component;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.kdvcs.imprint.blockentity.component.system.KnowledgeCrystalRepairRules;
import org.kdvcs.imprint.init.ModBlockEntities;

public class KnowledgeCrystalBlockEntity extends BlockEntity {

    public static final int MAX_CHARGE = 6000;

    private static final int REPAIR_INTERVAL = 20;

    private int charge = MAX_CHARGE;
    private int repairTimer = 0;
    private boolean workedThisTick = false;

    public KnowledgeCrystalBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.KNOWLEDGE_CRYSTAL_BE.get(), pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KnowledgeCrystalBlockEntity be) {
        be.tickRepair();
    }

    private void tickRepair() {
        if (level == null || level.isClientSide) {
            return;
        }

        if (workedThisTick) {
            workedThisTick = false;
            repairTimer = 0;
            return;
        }

        if (isFull()) {
            repairTimer = 0;
            return;
        }

        repairTimer++;

        if (repairTimer < REPAIR_INTERVAL) {
            return;
        }

        repairTimer = 0;

        BlockState belowState = level.getBlockState(worldPosition.below());
        int repairAmount = KnowledgeCrystalRepairRules.getRepairAmount(belowState);

        if (repairAmount > 0) {
            int accepted = addCharge(repairAmount);

            if (accepted > 0) {
                spawnRepairParticles();
            }
        }
    }

    public int getCharge() {
        return charge;
    }

    public int getMaxCharge() {
        return MAX_CHARGE;
    }

    public float getChargeRatio() {
        if (MAX_CHARGE <= 0) {
            return 0.0F;
        }

        return charge / (float) MAX_CHARGE;
    }

    public boolean hasCharge() {
        return charge > 0;
    }

    public boolean isFull() {
        return charge >= MAX_CHARGE;
    }

    public int getChargePercent() {
        return (int) (getChargeRatio() * 100.0F);
    }

    public int consumeCharge(int amount) {
        if (amount <= 0 || charge <= 0) {
            return 0;
        }

        workedThisTick = true;

        int consumed = Math.min(charge, amount);
        charge -= consumed;

        setChangedAndSync();
        return consumed;
    }

    public int addCharge(int amount) {
        if (amount <= 0 || charge >= MAX_CHARGE) {
            return 0;
        }

        int accepted = Math.min(MAX_CHARGE - charge, amount);
        charge += accepted;

        setChangedAndSync();
        return accepted;
    }

    public void setCharge(int charge) {
        this.charge = Math.max(0, Math.min(MAX_CHARGE, charge));
        setChangedAndSync();
    }

    public Component getChargeText() {
        return Component.translatable(
                "message.imprint.knowledge_crystal.charge",
                charge,
                MAX_CHARGE
        );
    }

    private void setChangedAndSync() {
        setChanged();

        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(
                    worldPosition,
                    getBlockState(),
                    getBlockState(),
                    3
            );
        }
    }

    private void spawnRepairParticles() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions greenDust = new DustParticleOptions(
                new Vector3f(0.25F, 1.0F, 0.35F),
                0.65F
        );

        serverLevel.sendParticles(
                greenDust,
                worldPosition.getX() + 0.5D,
                worldPosition.getY() + 0.35D,
                worldPosition.getZ() + 0.5D,
                3,
                0.28D,
                0.18D,
                0.28D,
                0.015D
        );
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("Charge", charge);
        tag.putInt("RepairTimer", repairTimer);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("Charge")) {
            charge = Math.max(0, Math.min(MAX_CHARGE, tag.getInt("Charge")));
        } else {
            charge = MAX_CHARGE;
        }

        repairTimer = tag.getInt("RepairTimer");
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) {
            load(pkt.getTag());
        }
    }
}
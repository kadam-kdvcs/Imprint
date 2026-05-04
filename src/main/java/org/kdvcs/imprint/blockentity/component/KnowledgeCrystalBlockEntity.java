package org.kdvcs.imprint.blockentity.component;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.kdvcs.imprint.blockentity.component.system.KnowledgeCrystalRepairRules;
import org.kdvcs.imprint.container.menu.KnowledgeCrystalMenu;
import org.kdvcs.imprint.init.ModBlockEntities;

public class KnowledgeCrystalBlockEntity extends BlockEntity implements MenuProvider {

    public static final int MAX_CHARGE = 6000;
    public static final int DEFAULT_RECOVERY_THRESHOLD = MAX_CHARGE / 20;

    private static final int REPAIR_INTERVAL = 20;

    private int charge = MAX_CHARGE;
    private int recoveryThreshold = DEFAULT_RECOVERY_THRESHOLD;
    private int repairTimer = 0;

    private boolean workedThisTick = false;
    private boolean recovering = false;
    private boolean supplying = false;
    private boolean repairing = false;

    public static final String ITEM_DATA_TAG = "KnowledgeCrystalData";

    public KnowledgeCrystalBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.KNOWLEDGE_CRYSTAL_BE.get(), pos, blockState);
    }

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> charge;
                case 1 -> MAX_CHARGE;
                case 2 -> recoveryThreshold;
                case 3 -> repairing ? 1 : 0;
                case 4 -> supplying ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> charge = value;
                case 2 -> recoveryThreshold = Math.max(1, Math.min(MAX_CHARGE, value));
                case 3 -> repairing = value != 0;
                case 4 -> supplying = value != 0;
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public static void serverTick(Level level, BlockPos pos, BlockState state, KnowledgeCrystalBlockEntity be) {
        be.tickRepair();
    }

    private void tickRepair() {
        if (level == null || level.isClientSide) {
            return;
        }

        boolean oldSupplying = supplying;
        boolean oldRepairing = repairing;

        supplying = false;
        repairing = false;

        boolean worked = workedThisTick;
        workedThisTick = false;

        if (worked) {
            supplying = true;
            repairTimer = 0;

            if (oldSupplying != supplying || oldRepairing != repairing) {
                setChangedAndSync();
            }

            return;
        }

        if (isFull()) {
            repairTimer = 0;

            if (oldSupplying != supplying || oldRepairing != repairing) {
                setChangedAndSync();
            }

            return;
        }

        BlockState belowState = level.getBlockState(worldPosition.below());
        int repairAmount = KnowledgeCrystalRepairRules.getRepairAmount(belowState);

        if (repairAmount <= 0) {
            repairTimer = 0;

            if (oldSupplying != supplying || oldRepairing != repairing) {
                setChangedAndSync();
            }

            return;
        }

        repairing = true;
        repairTimer++;

        if (repairTimer >= REPAIR_INTERVAL) {
            repairTimer = 0;

            int accepted = addCharge(repairAmount);

            if (accepted > 0) {
                spawnRepairParticles();
            }
        }

        if (oldSupplying != supplying || oldRepairing != repairing) {
            setChangedAndSync();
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
        if (charge <= 0) {
            return false;
        }

        if (recovering) {
            if (charge >= recoveryThreshold) {
                recovering = false;
                setChangedAndSync();
                return true;
            }

            return false;
        }

        return true;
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
        supplying = true;
        repairing = false;

        int consumed = Math.min(charge, amount);
        charge -= consumed;

        if (charge <= 0) {
            charge = 0;
            recovering = true;
            supplying = false;
        }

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

        if (this.charge <= 0) {
            this.recovering = true;
            this.supplying = false;
        }

        setChangedAndSync();
    }

    public int getRecoveryThreshold() {
        return recoveryThreshold;
    }

    public void setRecoveryThreshold(int value) {
        this.recoveryThreshold = Math.max(1, Math.min(MAX_CHARGE, value));

        if (recovering && charge >= recoveryThreshold) {
            recovering = false;
        }

        setChangedAndSync();
    }

    public boolean isRecoveringInternally() {
        return recovering;
    }

    public boolean isRepairing() {
        return repairing;
    }

    public boolean isSupplying() {
        return supplying;
    }

    public Component getChargeText() {
        return Component.translatable(
                "message.imprint.knowledge_crystal.charge",
                charge,
                MAX_CHARGE,
                recoveryThreshold
        );
    }

    public void saveToItem(ItemStack stack) {
        CompoundTag data = new CompoundTag();

        data.putInt("Charge", charge);
        data.putInt("RecoveryThreshold", recoveryThreshold);
        data.putBoolean("Recovering", recovering);

        stack.getOrCreateTag().put(ITEM_DATA_TAG, data);
    }

    public void loadFromItem(ItemStack stack) {
        CompoundTag data = stack.getTagElement(ITEM_DATA_TAG);

        if (data == null) {
            return;
        }

        if (data.contains("Charge")) {
            charge = Math.max(0, Math.min(MAX_CHARGE, data.getInt("Charge")));
        }

        if (data.contains("RecoveryThreshold")) {
            recoveryThreshold = Math.max(1, Math.min(MAX_CHARGE, data.getInt("RecoveryThreshold")));
        }

        if (data.contains("Recovering")) {
            recovering = data.getBoolean("Recovering");
        }

        if (charge <= 0) {
            recovering = true;
        }

        setChangedAndSync();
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
        tag.putInt("RecoveryThreshold", recoveryThreshold);
        tag.putBoolean("Recovering", recovering);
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

        if (tag.contains("RecoveryThreshold")) {
            recoveryThreshold = Math.max(1, Math.min(MAX_CHARGE, tag.getInt("RecoveryThreshold")));
        } else {
            recoveryThreshold = DEFAULT_RECOVERY_THRESHOLD;
        }

        recovering = tag.getBoolean("Recovering");

        if (charge <= 0) {
            recovering = true;
            supplying = false;
        }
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

    public ContainerData getContainerData() {
        return data;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("be.title.knowledge_crystal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new KnowledgeCrystalMenu(id, inventory, this);
    }
}
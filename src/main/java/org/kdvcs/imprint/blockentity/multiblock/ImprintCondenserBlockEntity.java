package org.kdvcs.imprint.blockentity.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.kdvcs.imprint.blockentity.base.AbstractMultiblockMachineBlockEntity;
import org.kdvcs.imprint.blockentity.base.MultiblockCheckResult;
import org.kdvcs.imprint.blockentity.base.MultiblockStructure;
import org.kdvcs.imprint.container.menu.ImprintCondenserMenu;
import org.kdvcs.imprint.init.ModBlockEntities;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.recipe.ImprintCondenserRecipe;

import java.util.Map;
import java.util.Optional;

public class ImprintCondenserBlockEntity extends AbstractMultiblockMachineBlockEntity implements MenuProvider {

    private int progress = 0;
    private int maxProgress = 200;

    private static final int IN_1 = 0;
    private static final int IN_2 = 1;
    private static final int OUT = 2;

    public static final MultiblockStructure STRUCTURE = new MultiblockStructure(Map.ofEntries(
            Map.entry(new BlockPos(0, -1, -3), Blocks.GOLD_BLOCK),

            Map.entry(new BlockPos(-1, -1, -2), Blocks.DIAMOND_BLOCK),
            Map.entry(new BlockPos(0, -1, -2), Blocks.IRON_BLOCK),
            Map.entry(new BlockPos(1, -1, -2), Blocks.DIAMOND_BLOCK),

            Map.entry(new BlockPos(-2, -1, -1), Blocks.GOLD_BLOCK),
            Map.entry(new BlockPos(-1, -1, -1), Blocks.IRON_BLOCK),
            Map.entry(new BlockPos(0, -1, -1), Blocks.LAPIS_BLOCK),
            Map.entry(new BlockPos(1, -1, -1), Blocks.IRON_BLOCK),
            Map.entry(new BlockPos(2, -1, -1), Blocks.GOLD_BLOCK),

            Map.entry(new BlockPos(-1, -1, 0), Blocks.DIAMOND_BLOCK),
            Map.entry(new BlockPos(0, -1, 0), Blocks.IRON_BLOCK),
            Map.entry(new BlockPos(1, -1, 0), Blocks.DIAMOND_BLOCK),

            Map.entry(new BlockPos(0, -1, 1), Blocks.GOLD_BLOCK),

            Map.entry(new BlockPos(0, 0, -2), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(-1, 0, -1), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(0, 0, -1), Blocks.AMETHYST_BLOCK),
            Map.entry(new BlockPos(1, 0, -1), Blocks.QUARTZ_BLOCK),

            Map.entry(new BlockPos(0, 1, -2), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(-1, 1, -1), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(0, 1, -1), Blocks.AMETHYST_BLOCK),
            Map.entry(new BlockPos(1, 1, -1), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(0, 1, 0), Blocks.QUARTZ_BLOCK),

            Map.entry(new BlockPos(0, 2, -1), Blocks.AMETHYST_BLOCK),
            Map.entry(new BlockPos(0, 3, -1), Blocks.AMETHYST_BLOCK)
    ));

    private static final int STRUCTURE_LIGHT_LEVEL = 15;

    private static final BlockPos[] LIGHT_OFFSETS = new BlockPos[] {
            new BlockPos(0, 0, -4),
            new BlockPos(0, 0, 2),
            new BlockPos(-3, 0, -1),
            new BlockPos(3, 0, -1),

            new BlockPos(0, 1, -3),
            new BlockPos(0, 1, 1),
            new BlockPos(-2, 1, -2),
            new BlockPos(2, 1, -2),
            new BlockPos(-2, 1, 0),
            new BlockPos(2, 1, 0),

            new BlockPos(0, 2, -3),
            new BlockPos(0, 2, 1),
            new BlockPos(-1, 2, -1),
            new BlockPos(1, 2, -1),

            new BlockPos(0, 4, -1),
            new BlockPos(0, 3, -2),
            new BlockPos(0, 3, 0)
    };

    private final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == IN_1 || slot == IN_2;
        }
    };

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> formed ? 1 : 0;
                case 1 -> working ? 1 : 0;
                case 2 -> progress;
                case 3 -> maxProgress;
                case 4 -> acceleratorCount;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> formed = value != 0;
                case 1 -> working = value != 0;
                case 2 -> progress = value;
                case 3 -> maxProgress = value;
                case 4 -> acceleratorCount = value;
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public ImprintCondenserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.IMPRINT_CONDENSER_BE.get(), pos, state);
    }

    @Override
    protected MultiblockStructure getMultiblockStructure() {
        return STRUCTURE;
    }

    @Override
    protected int getMaxAcceleratorCount() {
        return 4;
    }

    @Override
    protected boolean isAcceleratorSlot(BlockPos offset, Block expectedBlock) {
        return offset.getY() == -1 && expectedBlock == Blocks.IRON_BLOCK;
    }

    @Override
    protected void serverTickWhenFormed() {
        craftItem();
    }

    @Override
    protected void onIdleBecauseStructureMissing() {
        resetProgress();
    }

    @Override
    protected void onStructureFormed() {
        scanAccelerators();

        updateStructureLights(true);
        spawnFormationParticles();
    }

    @Override
    protected void onStructureBroken() {
        updateStructureLights(false);
        resetProgress();
        acceleratorCount = 0;
    }

    private void craftItem() {
        if (level == null) {
            return;
        }

        Optional<ImprintCondenserRecipe> recipeOptional = getCurrentRecipe();

        if (recipeOptional.isEmpty()) {
            resetProgress();
            setWorking(false);
            return;
        }

        ImprintCondenserRecipe recipe = recipeOptional.get();
        ItemStack result = recipe.getResultItem(level.registryAccess());

        this.maxProgress = recipe.getMaxProgress();

        if (!canInsertOutput(result)) {
            resetProgress();
            setWorking(false);
            return;
        }

        setWorking(true);

        progress += getAcceleratedProgressStep();

        if (progress >= maxProgress) {
            finishCraft(recipe);
            resetProgress();
        }

        setChanged();
    }

    private Optional<ImprintCondenserRecipe> getCurrentRecipe() {
        if (level == null) {
            return Optional.empty();
        }

        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());

        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }

        return level.getRecipeManager()
                .getRecipeFor(ImprintCondenserRecipe.Type.INSTANCE, inventory, level);
    }

    private boolean canInsertOutput(ItemStack output) {
        ItemStack currentOutput = itemHandler.getStackInSlot(OUT);

        if (currentOutput.isEmpty()) {
            return true;
        }

        if (!ItemStack.isSameItemSameTags(currentOutput, output)) {
            return false;
        }

        return currentOutput.getCount() + output.getCount() <= currentOutput.getMaxStackSize();
    }

    private void finishCraft(ImprintCondenserRecipe recipe) {
        if (level == null) {
            return;
        }

        ItemStack result = recipe.getResultItem(level.registryAccess()).copy();

        itemHandler.extractItem(IN_1, recipe.getInputA().count, false);
        itemHandler.extractItem(IN_2, recipe.getInputB().count, false);

        ItemStack currentOutput = itemHandler.getStackInSlot(OUT);

        if (currentOutput.isEmpty()) {
            itemHandler.setStackInSlot(OUT, result);
        } else {
            currentOutput.grow(result.getCount());
        }
    }

    private void resetProgress() {
        progress = 0;
    }

    public void drops() {
        if (level == null) {
            return;
        }

        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());

        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }

        Containers.dropContents(level, worldPosition, inventory);
    }

    private void updateStructureLights(boolean enabled) {
        if (level == null || level.isClientSide()) {
            return;
        }

        for (BlockPos rawOffset : LIGHT_OFFSETS) {
            BlockPos lightPos = worldPosition.offset(rotateOffset(rawOffset));
            BlockState state = level.getBlockState(lightPos);

            if (enabled) {
                if (state.isAir() || state.is(Blocks.LIGHT)) {
                    level.setBlock(
                            lightPos,
                            Blocks.LIGHT.defaultBlockState()
                                    .setValue(LightBlock.LEVEL, STRUCTURE_LIGHT_LEVEL),
                            3
                    );
                }
            } else {
                if (state.is(Blocks.LIGHT)) {
                    level.removeBlock(lightPos, false);
                }
            }
        }
    }

    public void removeStructureLights() {
        updateStructureLights(false);
    }

    private void spawnFormationParticles() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions purpleDust = new DustParticleOptions(
                new Vector3f(0.72f, 0.18f, 1.0f),
                1.25f
        );

        for (Map.Entry<BlockPos, Block> entry : STRUCTURE.blocks().entrySet()) {
            BlockPos offset = rotateOffset(entry.getKey());
            BlockPos targetPos = worldPosition.offset(offset);

            serverLevel.sendParticles(
                    purpleDust,
                    targetPos.getX() + 0.5,
                    targetPos.getY() + 0.5,
                    targetPos.getZ() + 0.5,
                    12,
                    0.45,
                    0.45,
                    0.45,
                    0.02
            );
        }

        BlockPos corePos = worldPosition.offset(rotateOffset(new BlockPos(0, 1, -1)));

        serverLevel.sendParticles(
                purpleDust,
                corePos.getX() + 0.5,
                corePos.getY() + 0.5,
                corePos.getZ() + 0.5,
                36,
                0.35,
                1.2,
                0.35,
                0.04
        );
    }

    @Override
    public MultiblockCheckResult checkStructure() {
        if (level == null) {
            return new MultiblockCheckResult(false, BlockPos.ZERO, null, null);
        }

        int tempAccel = 0;

        for (var entry : STRUCTURE.blocks().entrySet()) {
            BlockPos offset = entry.getKey();
            Block expected = entry.getValue();

            BlockPos pos = worldPosition.offset(rotateOffset(offset));
            BlockState actualState = level.getBlockState(pos);
            Block actual = actualState.getBlock();

            if (isAcceleratorSlot(offset, expected)) {
                if (actualState.is(ModBlocks.ACCELERATOR.get())) {
                    tempAccel++;
                    continue;
                }
            }

            if (!actualState.is(expected)) {
                return new MultiblockCheckResult(false, offset, expected, actual);
            }
        }

        if (tempAccel > getMaxAcceleratorCount()) {
            return new MultiblockCheckResult(false, BlockPos.ZERO, null, null);
        }

        return new MultiblockCheckResult(true, BlockPos.ZERO, Blocks.AIR, Blocks.AIR);
    }

    @Override
    public IItemHandler getMachineItemHandler() {
        return itemHandler;
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }

        progress = tag.getInt("Progress");
        maxProgress = tag.getInt("MaxProgress");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("be.title.imprint_condenser");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ImprintCondenserMenu(id, inventory, this, this.data);
    }
}
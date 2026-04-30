package org.kdvcs.imprint.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.kdvcs.imprint.block.machine.ImprintCondenserBlock;
import org.kdvcs.imprint.container.menu.ImprintCondenserMenu;
import org.kdvcs.imprint.init.ModBlockEntities;
import org.kdvcs.imprint.recipe.ImprintCondenserRecipe;

import java.util.Map;
import java.util.Optional;

public class ImprintCondenserBlockEntity extends BlockEntity implements MenuProvider {

    private boolean formed = false;
    private int checkTimer = 0;

    private int progress = 0;
    private int maxProgress = 200;

    private boolean working = false;

    public static final Map<BlockPos, Block> STRUCTURE = Map.ofEntries(
            // 1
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

            // 2
            Map.entry(new BlockPos(0, 0, -2), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(-1, 0, -1), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(0, 0, -1), Blocks.AMETHYST_BLOCK),
            Map.entry(new BlockPos(1, 0, -1), Blocks.QUARTZ_BLOCK),

            // 3
            Map.entry(new BlockPos(0, 1, -2), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(-1, 1, -1), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(0, 1, -1), Blocks.AMETHYST_BLOCK),
            Map.entry(new BlockPos(1, 1, -1), Blocks.QUARTZ_BLOCK),
            Map.entry(new BlockPos(0, 1, 0), Blocks.QUARTZ_BLOCK),

            // 4
            Map.entry(new BlockPos(0, 2, -1), Blocks.AMETHYST_BLOCK),

            // 5
            Map.entry(new BlockPos(0, 3, -1), Blocks.AMETHYST_BLOCK)
    );

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(
                worldPosition.offset(-3, -1, -3),
                worldPosition.offset(3, 4, 3)
        );
    }

    public ImprintCondenserBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.IMPRINT_CONDENSER_BE.get(), pPos, pBlockState);
    }

    private static final int IN_1 = 0;
    private static final int IN_2 = 1;
    private static final int OUT = 2;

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
                case 0 -> ImprintCondenserBlockEntity.this.formed ? 1 : 0;
                case 1 -> ImprintCondenserBlockEntity.this.progress;
                case 2 -> ImprintCondenserBlockEntity.this.maxProgress;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> ImprintCondenserBlockEntity.this.formed = value != 0;
                case 1 -> ImprintCondenserBlockEntity.this.progress = value;
                case 2 -> ImprintCondenserBlockEntity.this.maxProgress = value;
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public void tick() {
        if (level == null || level.isClientSide()) {
            return;
        }

        checkTimer++;

        if (checkTimer >= 20) {
            checkTimer = 0;

            CheckResult result = checkStructure();
            boolean valid = result.valid();

            if (this.formed != valid) {
                this.formed = valid;

                BlockState currentState = getBlockState();

                if (currentState.hasProperty(ImprintCondenserBlock.FORMED)) {
                    level.setBlock(
                            worldPosition,
                            currentState
                                    .setValue(ImprintCondenserBlock.FORMED, valid)
                                    .setValue(ImprintCondenserBlock.WORKING, false),
                            3
                    );
                }

                updateStructureLights(valid);

                if (valid) {
                    spawnFormationParticles();
                } else {
                    setWorking(false);
                }

                setChanged();
            }
        }

        if (!formed) {
            resetProgress();
            setWorking(false);
            return;
        }

        craftItem();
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

        progress++;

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

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);

        pTag.put("inventory", itemHandler.serializeNBT());
        pTag.putBoolean("formed", formed);
        pTag.putInt("Progress", progress);
        pTag.putInt("MaxProgress", maxProgress);

        pTag.putBoolean("working", working);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);

        if (pTag.contains("inventory")) {
            itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        }

        if (pTag.contains("formed")) {
            formed = pTag.getBoolean("formed");
        }

        progress = pTag.getInt("Progress");
        maxProgress = pTag.getInt("MaxProgress");

        if (pTag.contains("working")) {
            working = pTag.getBoolean("working");
        }
    }

    private void setWorking(boolean value) {
        if (level == null || level.isClientSide()) {
            return;
        }

        if (this.working == value) {
            return;
        }

        this.working = value;

        BlockState state = getBlockState();

        if (state.hasProperty(ImprintCondenserBlock.WORKING)) {
            level.setBlock(
                    worldPosition,
                    state.setValue(ImprintCondenserBlock.WORKING, value),
                    3
            );
        }

        setChanged();
    }

    public void drops() {

        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }

        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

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
                                    .setValue(net.minecraft.world.level.block.LightBlock.LEVEL, STRUCTURE_LIGHT_LEVEL),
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

    private void spawnFormationParticles() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions purpleDust = new DustParticleOptions(
                new Vector3f(0.72f, 0.18f, 1.0f),
                1.25f
        );

        for (Map.Entry<BlockPos, Block> entry : STRUCTURE.entrySet()) {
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

        serverLevel.sendParticles(
                purpleDust,
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5,
                24,
                0.6,
                0.6,
                0.6,
                0.03
        );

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

    public boolean isFormed() {
        return formed;
    }

    public boolean isWorking() {
        return working;
    }

    public BlockPos rotateOffset(BlockPos offset) {
        Direction facing = getBlockState().getValue(ImprintCondenserBlock.FACING);

        int x = offset.getX();
        int y = offset.getY();
        int z = offset.getZ();

        return switch (facing) {
            case NORTH -> new BlockPos(-x, y, -z);
            case SOUTH -> new BlockPos(x, y, z);
            case WEST  -> new BlockPos(-z, y, x);
            case EAST  -> new BlockPos(z, y, -x);
            default -> offset;
        };
    }

    private CheckResult checkStructure() {
        if (level == null) {
            return new CheckResult(false, BlockPos.ZERO, Blocks.AIR, Blocks.AIR);
        }

        for (Map.Entry<BlockPos, Block> entry : STRUCTURE.entrySet()) {
            BlockPos offset = entry.getKey();
            Block expected = entry.getValue();

            BlockPos targetPos = worldPosition.offset(rotateOffset(offset));
            BlockState actualState = level.getBlockState(targetPos);
            Block actual = actualState.getBlock();

            if (!actualState.is(expected)) {
                return new CheckResult(false, offset, expected, actual);
            }
        }

        return new CheckResult(true, BlockPos.ZERO, Blocks.AIR, Blocks.AIR);
    }

    public boolean refreshFormedState() {
        if (level == null || level.isClientSide()) {
            return formed;
        }

        boolean valid = checkStructure().valid();

        if (this.formed != valid) {
            this.formed = valid;

            BlockState currentState = getBlockState();

            if (currentState.hasProperty(ImprintCondenserBlock.FORMED)) {
                level.setBlock(
                        worldPosition,
                        currentState
                                .setValue(ImprintCondenserBlock.FORMED, valid)
                                .setValue(ImprintCondenserBlock.WORKING, false),
                        3
                );
            }

            updateStructureLights(valid);

            if (valid) {
                spawnFormationParticles();
            } else {
                setWorking(false);
            }

            setChanged();
        }

        return this.formed;
    }

    public void removeStructureLights() {
        updateStructureLights(false);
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

    private record CheckResult(boolean valid, BlockPos offset, Block expected, Block actual) {
    }
}
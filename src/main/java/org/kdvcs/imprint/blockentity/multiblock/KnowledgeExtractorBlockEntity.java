package org.kdvcs.imprint.blockentity.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.kdvcs.imprint.blockentity.base.AbstractMultiblockMachineBlockEntity;
import org.kdvcs.imprint.blockentity.base.MultiblockCheckResult;
import org.kdvcs.imprint.blockentity.base.MultiblockStructure;
import org.kdvcs.imprint.blockentity.component.system.KnowledgeCrystalRepairRules;
import org.kdvcs.imprint.blockentity.interface_node.StructureInterfaceNodeBlockEntity;
import org.kdvcs.imprint.blockentity.multiblock.system.KnowledgeExtractorCrystalEnergySystem;
import org.kdvcs.imprint.blockentity.multiblock.system.KnowledgeExtractorVentSystem;
import org.kdvcs.imprint.container.menu.KnowledgeExtractorMenu;
import org.kdvcs.imprint.init.ModBlockEntities;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.recipe.KnowledgeExtractorRecipe;

import java.util.*;

public class KnowledgeExtractorBlockEntity extends AbstractMultiblockMachineBlockEntity implements MenuProvider {

    public static final MultiblockStructure STRUCTURE = new MultiblockStructure(Map.ofEntries(
            Map.entry(new BlockPos(-1, -1, -1), Blocks.OBSIDIAN),
            Map.entry(new BlockPos(0, -1, -1), Blocks.LAPIS_BLOCK),
            Map.entry(new BlockPos(1, -1, -1), Blocks.OBSIDIAN),

            Map.entry(new BlockPos(-1, -1, 0), Blocks.LAPIS_BLOCK),
            Map.entry(new BlockPos(0, -1, 0), Blocks.OBSIDIAN),
            Map.entry(new BlockPos(1, -1, 0), Blocks.LAPIS_BLOCK),

            Map.entry(new BlockPos(-1, -1, 1), Blocks.OBSIDIAN),
            Map.entry(new BlockPos(0, -1, 1), Blocks.LAPIS_BLOCK),
            Map.entry(new BlockPos(1, -1, 1), Blocks.OBSIDIAN),

            Map.entry(new BlockPos(-1, 0, -1), ModBlocks.AWAKENING_BOOKSHELF.get()),
            Map.entry(new BlockPos(0, 0, -1), Blocks.AMETHYST_BLOCK),
            Map.entry(new BlockPos(1, 0, -1), ModBlocks.AWAKENING_BOOKSHELF.get()),

            Map.entry(new BlockPos(-1, 0, 0), Blocks.AMETHYST_BLOCK),
            Map.entry(new BlockPos(1, 0, 0), Blocks.AMETHYST_BLOCK),

            Map.entry(new BlockPos(-1, 0, 1), ModBlocks.AWAKENING_BOOKSHELF.get()),
            Map.entry(new BlockPos(0, 0, 1), Blocks.AMETHYST_BLOCK),
            Map.entry(new BlockPos(1, 0, 1), ModBlocks.AWAKENING_BOOKSHELF.get())
    ));

    private static final int INPUT = 0;
    private static final int OUTPUT = 1;

    public static final int MAX_VENT_COUNT = 2;
    public static final int MAX_ACCELERATOR_COUNT = 3;

    private static final int EXPERIENCE_TANK_CAPACITY = 32000;

    private int ventCount = 0;

    private int progress = 0;
    private int maxProgress = 200;
    private int experienceAmount = 0;

    private boolean loadingStructure = false;

    private final Set<BlockPos> ventOffsets = new HashSet<>();
    private final Map<BlockPos, BlockState> moduleStates = new HashMap<>();
    private final Set<BlockPos> interfaceOffsets = new HashSet<>();

    private final KnowledgeExtractorCrystalEnergySystem crystalEnergySystem =
            new KnowledgeExtractorCrystalEnergySystem(this);

    private final KnowledgeExtractorVentSystem ventSystem =
            new KnowledgeExtractorVentSystem(this);

    private int formationAnimationTicks = 0;

    private boolean loadedFromNbt = false;

    private final ItemStackHandler itemHandler = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == INPUT && stack.is(Items.ENCHANTED_BOOK);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != OUTPUT) {
                return ItemStack.EMPTY;
            }

            return super.extractItem(slot, amount, simulate);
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
                case 4 -> experienceAmount;
                case 5 -> acceleratorCount;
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
                case 4 -> experienceAmount = value;
                case 5 -> acceleratorCount = value;
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public KnowledgeExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KNOWLEDGE_EXTRACTOR_BE.get(), pos, state);
    }

    @Override
    protected MultiblockStructure getMultiblockStructure() {
        return STRUCTURE;
    }

    private int getRepairAmountFromBlockBelow() {
        if (level == null) {
            return 0;
        }

        BlockState belowState = level.getBlockState(worldPosition.below());
        return KnowledgeCrystalRepairRules.getRepairAmount(belowState);
    }

    @Override
    protected int getMaxAcceleratorCount() {
        return MAX_ACCELERATOR_COUNT;
    }

    @Override
    protected boolean isAcceleratorSlot(BlockPos offset, Block expectedBlock) {
        return offset.getY() == -1 && !offset.equals(new BlockPos(0, -1, 0));
    }

    @Override
    protected void serverTickWhenFormed() {

        if (formationAnimationTicks > 0) {
            spawnFormationParticles();
            formationAnimationTicks--;
        }

        if (!refreshFormedState()) {
            return;
        }

        craftItem();
    }

    private void craftItem() {
        if (level == null) {
            return;
        }

        Optional<KnowledgeExtractorRecipe> recipeOptional = getCurrentRecipe();

        if (recipeOptional.isEmpty()) {
            resetProgress();
            setWorking(false);
            return;
        }

        KnowledgeExtractorRecipe recipe = recipeOptional.get();
        ItemStack input = itemHandler.getStackInSlot(INPUT);
        ItemStack result = recipe.getDynamicResult(input);

        this.maxProgress = recipe.getDynamicMaxProgress(input);

        if (progress > maxProgress) {
            progress = maxProgress;
        }

        if (!canInsertOutput(result)) {
            setWorking(false);
            return;
        }

        int previewExperience = recipe.getExperienceAmount(input);

        if (experienceAmount + previewExperience > EXPERIENCE_TANK_CAPACITY) {
            setWorking(false);
            return;
        }

        int progressStep = getAcceleratedProgressStep();

        if (!crystalEnergySystem.tickDrain(recipe, input, progressStep)) {
            setWorking(false);
            setChanged();
            return;
        }

        setWorking(true);

        progress += progressStep;

        if (progress >= maxProgress) {
            int producedExperience = finishCraft(recipe);
            resetProgress();
            ventSystem.handleExperienceOverflow(producedExperience);
        }

        setChanged();
    }

    private Optional<KnowledgeExtractorRecipe> getCurrentRecipe() {
        if (level == null) {
            return Optional.empty();
        }

        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());

        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }

        return level.getRecipeManager()
                .getRecipeFor(KnowledgeExtractorRecipe.Type.INSTANCE, inventory, level);
    }

    private boolean canInsertOutput(ItemStack output) {
        ItemStack currentOutput = itemHandler.getStackInSlot(OUTPUT);

        if (currentOutput.isEmpty()) {
            return true;
        }

        if (!ItemStack.isSameItemSameTags(currentOutput, output)) {
            return false;
        }

        return currentOutput.getCount() + output.getCount() <= currentOutput.getMaxStackSize();
    }

    private int finishCraft(KnowledgeExtractorRecipe recipe) {
        ItemStack input = itemHandler.getStackInSlot(INPUT);

        ItemStack result = recipe.getDynamicResult(input);
        int producedExperience = recipe.getExperienceAmount(input);

        ItemStack remainingInput = input.copy();
        remainingInput.shrink(1);
        itemHandler.setStackInSlot(INPUT, remainingInput);

        ItemStack currentOutput = itemHandler.getStackInSlot(OUTPUT);

        if (currentOutput.isEmpty()) {
            itemHandler.setStackInSlot(OUTPUT, result);
        } else {
            currentOutput.grow(result.getCount());
        }

        experienceAmount = Math.min(EXPERIENCE_TANK_CAPACITY, experienceAmount + producedExperience);

        return producedExperience;
    }

    private void resetProgress() {
        progress = 0;
        crystalEnergySystem.resetTimer();
    }

    private void scanModules() {
        ventCount = 0;
        ventOffsets.clear();
        interfaceOffsets.clear();
        moduleStates.clear();

        scanAccelerators();

        if (level == null) return;

        for (var entry : STRUCTURE.blocks().entrySet()) {
            BlockPos offset = entry.getKey();

            if (!isModuleSlot(offset)) continue;

            BlockPos pos = worldPosition.offset(rotateOffset(offset));
            BlockState state = level.getBlockState(pos);

            if (state.is(ModBlocks.EXPERIENCE_VENT.get())) {
                ventCount++;
                ventOffsets.add(offset);
                moduleStates.put(offset, state);
            } else if (state.is(ModBlocks.ACCELERATOR.get())) {
                moduleStates.put(offset, state);
            } else if (state.is(ModBlocks.STRUCTURE_INTERFACE_NODE.get())) {
                interfaceOffsets.add(offset);
                moduleStates.put(offset, state);

                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof StructureInterfaceNodeBlockEntity node) {
                    node.setControllerPos(worldPosition);
                }
            }
        }
    }

    private void clearInterfaceNodes() {
        if (level == null || level.isClientSide()) {
            return;
        }

        for (BlockPos offset : interfaceOffsets) {
            BlockPos pos = worldPosition.offset(rotateOffset(offset));
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof StructureInterfaceNodeBlockEntity node) {
                node.clearControllerPos();
            }
        }
    }

    private boolean isModuleSlot(BlockPos offset) {
        return offset.getY() == -1 && !offset.equals(new BlockPos(0, -1, 0));
    }

    private void replaceStructureBlocksWithPlaceholders() {
        if (level == null || level.isClientSide()) {
            return;
        }

        for (var entry : STRUCTURE.blocks().entrySet()) {
            BlockPos pos = worldPosition.offset(rotateOffset(entry.getKey()));
            BlockState currentState = level.getBlockState(pos);

            if (currentState.is(ModBlocks.STRUCTURE_INTERFACE_NODE.get())) {
                BlockEntity blockEntity = level.getBlockEntity(pos);

                if (blockEntity instanceof StructureInterfaceNodeBlockEntity node) {
                    node.setControllerPos(worldPosition);
                }

                continue;
            }

            if (!currentState.is(ModBlocks.FORMED_STRUCTURE_PLACEHOLDER.get())) {
                level.setBlock(
                        pos,
                        ModBlocks.FORMED_STRUCTURE_PLACEHOLDER.get().defaultBlockState(),
                        Block.UPDATE_ALL
                );
            }

            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof FormedStructurePlaceholderBlockEntity placeholder) {
                placeholder.setControllerPos(worldPosition);
            }
        }
    }

    private void restoreStructureBlocks() {
        if (level == null || level.isClientSide()) {
            return;
        }

        for (var entry : STRUCTURE.blocks().entrySet()) {
            BlockPos offset = entry.getKey();
            BlockPos pos = worldPosition.offset(rotateOffset(offset));
            BlockState currentState = level.getBlockState(pos);

            if (currentState.is(ModBlocks.FORMED_STRUCTURE_PLACEHOLDER.get())) {
                BlockState restoreState = moduleStates.getOrDefault(
                        offset,
                        entry.getValue().defaultBlockState()
                );

                level.setBlock(pos, restoreState, Block.UPDATE_ALL);
            }
        }
    }

    private boolean hasCompleteStructurePlaceholders() {
        if (level == null) {
            return false;
        }

        for (var entry : STRUCTURE.blocks().entrySet()) {
            BlockPos pos = worldPosition.offset(rotateOffset(entry.getKey()));
            BlockState state = level.getBlockState(pos);

            if (state.is(ModBlocks.FORMED_STRUCTURE_PLACEHOLDER.get())) {
                continue;
            }

            if (isModuleSlot(entry.getKey()) && state.is(ModBlocks.STRUCTURE_INTERFACE_NODE.get())) {
                continue;
            }

            return false;
        }

        return true;
    }

    private boolean hasAnyStructurePlaceholder() {
        if (level == null) {
            return false;
        }

        for (var entry : STRUCTURE.blocks().entrySet()) {
            BlockPos pos = worldPosition.offset(rotateOffset(entry.getKey()));
            BlockState state = level.getBlockState(pos);

            if (state.is(ModBlocks.FORMED_STRUCTURE_PLACEHOLDER.get())) {
                return true;
            }
        }

        return false;
    }

    public void onProxyUse(Player player) {
        if (level == null || level.isClientSide()) {
            return;
        }

        if (!refreshFormedState()) {
            player.displayClientMessage(
                    Component.literal("§c[Imprint] 知识提取器结构尚未成型。"),
                    true
            );
            return;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, this, worldPosition);
        }
    }

    @Override
    protected void onStructureFormed() {
        scanModules();

        replaceStructureBlocksWithPlaceholders();

        if (!loadingStructure) {
            formationAnimationTicks = 20;
            playFormationSound();
        }

        setChanged();
        syncBlockState();

        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void onStructureBroken() {
        clearInterfaceNodes();
        restoreStructureBlocks();

        setWorking(false);
        formed = false;

        ventOffsets.clear();
        interfaceOffsets.clear();
        moduleStates.clear();
        ventCount = 0;
        acceleratorCount = 0;

        syncBlockState();
        setChanged();

        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public void restoreStructureOnRemoved() {
        if (!isFormed()) {
            return;
        }

        restoreStructureBlocks();
    }

    private void playFormationSound() {
        if (level == null || level.isClientSide()) {
            return;
        }

        level.playSound(
                null,
                worldPosition,
                SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.BLOCKS,
                1.0F,
                1.15F
        );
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

    private void spawnFormationParticles() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.45f, 0.25f, 1.0f),
                1.1f
        );

        for (Map.Entry<BlockPos, Block> entry : STRUCTURE.blocks().entrySet()) {
            BlockPos offset = rotateOffset(entry.getKey());
            BlockPos targetPos = worldPosition.offset(offset);

            serverLevel.sendParticles(
                    dust,
                    targetPos.getX() + 0.5,
                    targetPos.getY() + 0.5,
                    targetPos.getZ() + 0.5,
                    8,
                    0.35,
                    0.35,
                    0.35,
                    0.02
            );
        }

        serverLevel.sendParticles(
                dust,
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 1.1,
                worldPosition.getZ() + 0.5,
                32,
                0.45,
                0.65,
                0.45,
                0.03
        );
    }

    @Override
    public MultiblockCheckResult checkStructure() {
        if (level == null) {
            return new MultiblockCheckResult(false, BlockPos.ZERO, null, null);
        }

        int tempVent = 0;
        int tempAccel = 0;

        for (var entry : STRUCTURE.blocks().entrySet()) {
            BlockPos offset = entry.getKey();
            Block expected = entry.getValue();

            BlockPos pos = worldPosition.offset(rotateOffset(offset));
            BlockState actualState = level.getBlockState(pos);
            Block actual = actualState.getBlock();

            if (formed) {
                if (actualState.is(ModBlocks.FORMED_STRUCTURE_PLACEHOLDER.get())) {
                    continue;
                }

                if (isModuleSlot(offset) && actualState.is(ModBlocks.STRUCTURE_INTERFACE_NODE.get())) {
                    continue;
                }

                return new MultiblockCheckResult(false, offset, expected, actual);
            }

            if (isModuleSlot(offset)) {
                if (actualState.is(ModBlocks.EXPERIENCE_VENT.get())) {
                    tempVent++;
                    continue;
                }

                if (actualState.is(ModBlocks.ACCELERATOR.get())) {
                    tempAccel++;
                    continue;
                }

                if (actualState.is(ModBlocks.STRUCTURE_INTERFACE_NODE.get())) {
                    continue;
                }
            }

            if (!actualState.is(expected)) {
                return new MultiblockCheckResult(false, offset, expected, actual);
            }
        }

        if (tempVent > MAX_VENT_COUNT || tempAccel > MAX_ACCELERATOR_COUNT) {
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

    public boolean drainExperience(int amount) {
        if (experienceAmount < amount) {
            return false;
        }

        experienceAmount -= amount;
        setChanged();
        return true;
    }

    public int getInstalledVentCount() {
        return ventCount;
    }

    public int getInstalledAcceleratorCount() {
        return acceleratorCount;
    }

    public Set<BlockPos> getLogicalVentOffsets() {
        return ventOffsets;
    }

    public BlockPos rotateLogicalOffset(BlockPos offset) {
        return rotateOffset(offset);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putInt("ExperienceAmount", experienceAmount);

        crystalEnergySystem.save(tag);

        tag.putInt("VentCount", ventCount);

        CompoundTag vents = new CompoundTag();
        int vi = 0;
        for (BlockPos pos : ventOffsets) {
            vents.putIntArray("v" + vi, new int[]{pos.getX(), pos.getY(), pos.getZ()});
            vi++;
        }
        tag.put("VentOffsets", vents);

        CompoundTag interfaces = new CompoundTag();
        int ii = 0;
        for (BlockPos pos : interfaceOffsets) {
            interfaces.putIntArray("i" + ii, new int[]{pos.getX(), pos.getY(), pos.getZ()});
            ii++;
        }
        tag.put("InterfaceOffsets", interfaces);

        CompoundTag modulesTag = new CompoundTag();
        int mi = 0;
        for (var entry : moduleStates.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState state = entry.getValue();

            CompoundTag entryTag = new CompoundTag();

            entryTag.putIntArray("pos", new int[]{pos.getX(), pos.getY(), pos.getZ()});
            entryTag.put("state", NbtUtils.writeBlockState(state));

            modulesTag.put("m" + mi, entryTag);
            mi++;
        }
        tag.put("ModuleStates", modulesTag);

    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        loadedFromNbt = true;

        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }

        progress = tag.getInt("Progress");
        maxProgress = tag.getInt("MaxProgress");
        experienceAmount = tag.getInt("ExperienceAmount");

        crystalEnergySystem.load(tag);

        ventCount = tag.getInt("VentCount");

        ventOffsets.clear();
        if (tag.contains("VentOffsets")) {
            CompoundTag vents = tag.getCompound("VentOffsets");

            for (String key : vents.getAllKeys()) {
                int[] arr = vents.getIntArray(key);

                if (arr.length >= 3) {
                    ventOffsets.add(new BlockPos(arr[0], arr[1], arr[2]));
                }
            }
        }

        interfaceOffsets.clear();
        if (tag.contains("InterfaceOffsets")) {
            CompoundTag interfaces = tag.getCompound("InterfaceOffsets");

            for (String key : interfaces.getAllKeys()) {
                int[] arr = interfaces.getIntArray(key);

                if (arr.length >= 3) {
                    interfaceOffsets.add(new BlockPos(arr[0], arr[1], arr[2]));
                }
            }
        }

        moduleStates.clear();
        if (tag.contains("ModuleStates")) {
            CompoundTag modulesTag = tag.getCompound("ModuleStates");

            for (String key : modulesTag.getAllKeys()) {
                CompoundTag entryTag = modulesTag.getCompound(key);

                int[] arr = entryTag.getIntArray("pos");

                if (arr.length < 3 || !entryTag.contains("state")) {
                    continue;
                }

                BlockPos pos = new BlockPos(arr[0], arr[1], arr[2]);

                BlockState state = NbtUtils.readBlockState(
                        BuiltInRegistries.BLOCK.asLookup(),
                        entryTag.getCompound("state")
                );

                moduleStates.put(pos, state);
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (level == null || level.isClientSide()) {
            return;
        }

        loadingStructure = loadedFromNbt;

        if (formed && hasCompleteStructurePlaceholders()) {
            syncBlockState();
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);

            loadingStructure = false;
            return;
        }

        if (formed || hasAnyStructurePlaceholder()) {
            clearInterfaceNodes();
            restoreStructureBlocks();

            formed = false;
            working = false;

            ventOffsets.clear();
            interfaceOffsets.clear();
            moduleStates.clear();
            ventCount = 0;
            acceleratorCount = 0;

            syncBlockState();
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);

            loadingStructure = false;
            return;
        }

        formed = false;
        working = false;

        refreshFormedState();

        loadingStructure = false;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("be.title.knowledge_extractor");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new KnowledgeExtractorMenu(id, inventory, this, this.data);
    }

    public Set<BlockPos> getVentOffsets() {
        return ventOffsets;
    }

    public Set<BlockPos> getRotatedVentOffsets() {
        Set<BlockPos> result = new HashSet<>();

        for (BlockPos offset : ventOffsets) {
            result.add(rotateOffset(offset));
        }

        return result;
    }

    public Set<BlockPos> getRotatedInterfaceOffsets() {
        Set<BlockPos> result = new HashSet<>();

        for (BlockPos offset : interfaceOffsets) {
            result.add(rotateOffset(offset));
        }

        return result;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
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
        handleUpdateTag(pkt.getTag());
    }
}
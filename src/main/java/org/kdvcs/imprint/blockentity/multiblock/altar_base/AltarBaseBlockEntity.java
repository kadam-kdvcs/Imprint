package org.kdvcs.imprint.blockentity.multiblock.altar_base;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.kdvcs.imprint.blockentity.base.AbstractMultiblockMachineBlockEntity;
import org.kdvcs.imprint.blockentity.base.MultiblockCheckResult;
import org.kdvcs.imprint.blockentity.base.MultiblockStructure;
import org.kdvcs.imprint.init.ModBlockEntities;
import org.kdvcs.imprint.recipe.AltarBaseRecipe;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class AltarBaseBlockEntity extends AbstractMultiblockMachineBlockEntity {

    static final int FORM_ANIMATION_TICKS = 30;
    static final int SHATTER_ANIMATION_TICKS = 24;
    static final int PROCESSING_DURATION = 160;

    int crystalGrowTicks = 0;
    int crystalShatterTicks = 0;
    int formedParticleTimer = 0;

    RitualState ritualState = RitualState.EMPTY;

    ItemStack storedInput = ItemStack.EMPTY;
    ItemStack storedOutput = ItemStack.EMPTY;

    int processingTicks = 0;
    int activeDangerLevel = 1;
    boolean inputProcessable = false;

    @Nullable
    UUID ritualCasterUUID = null;

    boolean casterLeftRitualArea = false;

    private final ItemStackHandler emptyItemHandler = new ItemStackHandler(0);

    public AltarBaseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALTAR_BASE_BE.get(), pos, state);
    }

    @Override
    protected MultiblockStructure getMultiblockStructure() {
        return AltarBaseStructure.STRUCTURE;
    }

    @Override
    protected int getStructureCheckInterval() {
        return 10;
    }

    @Override
    public MultiblockCheckResult checkStructure() {
        return AltarBaseStructure.check(level, worldPosition);
    }

    public InteractionResult handlePlayerUse(Player player, InteractionHand hand) {
        return AltarBaseInteraction.handlePlayerUse(this, player, hand);
    }

    @Override
    protected void serverTickWhenFormed() {
        if (crystalShatterTicks > 0) {
            crystalShatterTicks = 0;
        }

        if (crystalGrowTicks < FORM_ANIMATION_TICKS) {
            crystalGrowTicks++;
            syncToClient();
        }

        if (ritualState == RitualState.PROCESSING) {
            AltarBaseRitual.tickRitualProcessing(this);
        }

        formedParticleTimer++;

        if (formedParticleTimer >= 5) {
            formedParticleTimer = 0;
            AltarBaseEffects.spawnFormedIndicatorParticles(this);
        }
    }

    @Override
    protected void onIdleBecauseStructureMissing() {
        if (crystalShatterTicks > 0) {
            crystalShatterTicks--;
            syncToClient();
        }
    }

    @Override
    protected void onStructureFormed() {
        formedParticleTimer = 0;
        crystalGrowTicks = 0;
        crystalShatterTicks = 0;

        AltarBaseEffects.spawnFormationCrystalParticles(this);
        syncToClient();
    }

    @Override
    protected void onStructureBroken() {
        setWorking(false);
        formedParticleTimer = 0;
        crystalGrowTicks = 0;
        crystalShatterTicks = SHATTER_ANIMATION_TICKS;

        if (ritualState == RitualState.PROCESSING) {
            ritualState = storedInput.isEmpty() ? RitualState.EMPTY : RitualState.HOLDING_INPUT;
            storedOutput = ItemStack.EMPTY;
            processingTicks = 0;
            updateInputProcessable();
        }

        ritualCasterUUID = null;
        casterLeftRitualArea = false;

        AltarBaseEffects.spawnCrystalShatterParticles(this);
        syncToClient();
    }

    public ItemStack getDisplayedRitualItem() {
        if (ritualState == RitualState.FINISHED && !storedOutput.isEmpty()) {
            return storedOutput;
        }

        if ((ritualState == RitualState.HOLDING_INPUT || ritualState == RitualState.PROCESSING)
                && !storedInput.isEmpty()) {
            return storedInput;
        }

        return ItemStack.EMPTY;
    }

    public RitualState getRitualState() {
        return ritualState;
    }

    public boolean isProcessing() {
        return ritualState == RitualState.PROCESSING;
    }

    public boolean isInsideRitualProtectionArea(BlockPos pos) {
        BlockPos min = worldPosition.offset(-6, -2, -6);
        BlockPos max = worldPosition.offset(6, 3, 6);

        return pos.getX() >= min.getX() && pos.getX() <= max.getX()
                && pos.getY() >= min.getY() && pos.getY() <= max.getY()
                && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    public float getCrystalGrowProgress(float partialTick) {
        if (!formed) {
            return 0.0F;
        }

        return Math.min(1.0F, (crystalGrowTicks + partialTick) / (float) FORM_ANIMATION_TICKS);
    }

    public float getCrystalShatterProgress(float partialTick) {
        if (crystalShatterTicks <= 0) {
            return 0.0F;
        }

        return Math.max(0.0F, Math.min(1.0F,
                (crystalShatterTicks - partialTick) / (float) SHATTER_ANIMATION_TICKS));
    }

    public boolean shouldRenderCrystal(float partialTick) {
        return getCrystalGrowProgress(partialTick) > 0.0F
                || getCrystalShatterProgress(partialTick) > 0.0F;
    }

    public float getCrystalRed(float partialTick) {
        if (ritualState == RitualState.PROCESSING) {
            float t = getFlash(partialTick);
            return 0.2F + 0.8F * t;
        }

        if (ritualState == RitualState.FINISHED) {
            return 0.35F;
        }

        if (ritualState == RitualState.HOLDING_INPUT) {
            return inputProcessable ? 0.15F : 0.45F;
        }

        return 0.70F;
    }

    public float getCrystalGreen(float partialTick) {
        if (ritualState == RitualState.PROCESSING) {
            float t = getFlash(partialTick);
            return 0.1F + 0.9F * (1.0F - t);
        }

        if (ritualState == RitualState.FINISHED) {
            return 1.0F;
        }

        if (ritualState == RitualState.HOLDING_INPUT) {
            return inputProcessable ? 0.95F : 0.35F;
        }

        return 0.25F;
    }

    public float getCrystalBlue(float partialTick) {
        if (ritualState == RitualState.PROCESSING) {
            return 0.6F + 0.4F * (float) Math.sin((level.getGameTime() + partialTick) * 0.4F);
        }

        if (ritualState == RitualState.FINISHED) {
            return 0.45F;
        }

        if (ritualState == RitualState.HOLDING_INPUT) {
            return inputProcessable ? 1.0F : 0.65F;
        }

        return 1.0F;
    }

    private float getFlash(float partialTick) {
        if (level == null) {
            return 0.0F;
        }

        float time = level.getGameTime() + partialTick;
        return (float) ((Math.sin(time * 1.8F) + 1.0D) * 0.5D);
    }

    void updateInputProcessable() {
        AltarBaseRecipe recipe = getRecipeForStoredInput();
        inputProcessable = recipe != null;

        activeDangerLevel = recipe != null ? recipe.getDangerLevel() : 1;
    }

    @Nullable
    AltarBaseRecipe getRecipeForStoredInput() {
        if (level == null || storedInput.isEmpty()) {
            return null;
        }

        SimpleContainer container = new SimpleContainer(1);
        container.setItem(0, storedInput.copy());

        return level.getRecipeManager()
                .getRecipeFor(
                        AltarBaseRecipe.Type.INSTANCE,
                        container,
                        level
                )
                .orElse(null);
    }

    void giveStackToPlayer(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    boolean isDepletableKnowledgeLayerExhausted() {
        return getDepletableKnowledgeStonePositions().isEmpty();
    }

    List<BlockPos> getKnowledgeStonePositions() {
        return AltarBaseStructure.getKnowledgeStonePositions(level, worldPosition);
    }

    List<BlockPos> getDepletableKnowledgeStonePositions() {
        return AltarBaseStructure.getDepletableKnowledgeStonePositions(level, worldPosition);
    }

    void syncToClient() {
        setChanged();

        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public IItemHandler getMachineItemHandler() {
        return emptyItemHandler;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("CrystalGrowTicks", crystalGrowTicks);
        tag.putInt("CrystalShatterTicks", crystalShatterTicks);
        tag.putString("RitualState", ritualState.name());
        tag.putInt("ProcessingTicks", processingTicks);
        tag.putInt("ActiveDangerLevel", activeDangerLevel);
        tag.putBoolean("InputProcessable", inputProcessable);
        tag.putBoolean("CasterLeftRitualArea", casterLeftRitualArea);

        if (ritualCasterUUID != null) {
            tag.putUUID("RitualCasterUUID", ritualCasterUUID);
        }

        if (!storedInput.isEmpty()) {
            tag.put("StoredInput", storedInput.save(new CompoundTag()));
        }

        if (!storedOutput.isEmpty()) {
            tag.put("StoredOutput", storedOutput.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        crystalGrowTicks = tag.getInt("CrystalGrowTicks");
        crystalShatterTicks = tag.getInt("CrystalShatterTicks");
        processingTicks = tag.getInt("ProcessingTicks");
        activeDangerLevel = tag.contains("ActiveDangerLevel") ? tag.getInt("ActiveDangerLevel") : 1;
        inputProcessable = tag.getBoolean("InputProcessable");
        casterLeftRitualArea = tag.getBoolean("CasterLeftRitualArea");

        ritualCasterUUID = tag.hasUUID("RitualCasterUUID")
                ? tag.getUUID("RitualCasterUUID")
                : null;

        if (tag.contains("RitualState")) {
            try {
                ritualState = RitualState.valueOf(tag.getString("RitualState"));
            } catch (IllegalArgumentException ignored) {
                ritualState = RitualState.EMPTY;
            }
        }

        storedInput = tag.contains("StoredInput")
                ? ItemStack.of(tag.getCompound("StoredInput"))
                : ItemStack.EMPTY;

        storedOutput = tag.contains("StoredOutput")
                ? ItemStack.of(tag.getCompound("StoredOutput"))
                : ItemStack.EMPTY;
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
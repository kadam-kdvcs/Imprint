package org.kdvcs.imprint.blockentity.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.joml.Vector3f;
import org.kdvcs.imprint.blockentity.base.AbstractMultiblockMachineBlockEntity;
import org.kdvcs.imprint.blockentity.base.MultiblockCheckResult;
import org.kdvcs.imprint.blockentity.base.MultiblockStructure;
import org.kdvcs.imprint.init.ModBlockEntities;
import org.kdvcs.imprint.init.ModBlocks;
import org.kdvcs.imprint.init.ModItems;
import org.kdvcs.imprint.init.ModSounds;
import org.kdvcs.imprint.recipe.AltarBaseRecipe;

import javax.annotation.Nullable;
import java.util.*;

public class AltarBaseBlockEntity extends AbstractMultiblockMachineBlockEntity {

    public enum RitualState {
        EMPTY,
        HOLDING_INPUT,
        PROCESSING,
        FINISHED
    }

    private static final boolean CHECK_SLAB_TYPE = true;
    private static final SlabType EXPECTED_SLAB_TYPE = SlabType.BOTTOM;

    private static final char N = 'N';

    private static final int FORM_ANIMATION_TICKS = 30;
    private static final int SHATTER_ANIMATION_TICKS = 24;
    private static final int PROCESSING_DURATION = 160;

    private int crystalGrowTicks = 0;
    private int crystalShatterTicks = 0;
    private int formedParticleTimer = 0;

    private RitualState ritualState = RitualState.EMPTY;

    private ItemStack storedInput = ItemStack.EMPTY;
    private ItemStack storedOutput = ItemStack.EMPTY;

    private int processingTicks = 0;
    private int activeDangerLevel = 1;
    private boolean inputProcessable = false;

    @Nullable
    private UUID ritualCasterUUID = null;

    private boolean casterLeftRitualArea = false;

    private static final String[] LAYER_1 = {
            "N N N A J J J A N N N",
            "N N A B C C C B A N N",
            "N A B C D D D C B A N",
            "A B C D E E E D C B A",
            "J C D E D D D E D C J",
            "J C D E D F D E D C J",
            "J C D E D D D E D C J",
            "A B C D E E E D C B A",
            "N A B C D D D C B A N",
            "N N A B C C C B A N N",
            "N N N A J J J A N N N"
    };

    private static final String[] LAYER_2 = {
            "N N N J N N N J N N N",
            "N N J B N N N B J N N",
            "N J B N G N G N B J N",
            "J B N N N N N N N B J",
            "N N G N N N N N G N N",
            "N N N N N H N N N N N",
            "N N G N N N N N G N N",
            "J B N N N N N N N B J",
            "N J B N G N G N B J N",
            "N N J B N N N B J N N",
            "N N N J N N N J N N N"
    };

    private static final String[] LAYER_3 = {
            "N N N N N N N N N N N",
            "N N N N N N N N N N N",
            "N N N N G N G N N N N",
            "N N N N N N N N N N N",
            "N N G N N N N N G N N",
            "N N N N N N N N N N N",
            "N N G N N N N N G N N",
            "N N N N N N N N N N N",
            "N N N N G N G N N N N",
            "N N N N N N N N N N N",
            "N N N N N N N N N N N"
    };

    public static final MultiblockStructure STRUCTURE =
            new MultiblockStructure(buildStructureBlockMap());

    private final ItemStackHandler emptyItemHandler = new ItemStackHandler(0);

    public AltarBaseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALTAR_BASE_BE.get(), pos, state);
    }

    @Override
    protected MultiblockStructure getMultiblockStructure() {
        return STRUCTURE;
    }

    @Override
    protected int getStructureCheckInterval() {
        return 10;
    }

    public InteractionResult handlePlayerUse(Player player, InteractionHand hand) {
        if (level == null || level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!refreshFormedState()) {
            player.displayClientMessage(
                    Component.translatable("message.imprint.altar_base.structure_missing"),
                    true
            );
            return InteractionResult.CONSUME;
        }

        ItemStack held = player.getItemInHand(hand);
        boolean holdingWand = held.is(ModItems.INSIGHT_WAND.get());

        if (ritualState == RitualState.PROCESSING) {
            player.displayClientMessage(
                    Component.translatable("message.imprint.altar_base.processing"),
                    true
            );
            return InteractionResult.CONSUME;
        }

        if (holdingWand) {
            return handleWandUse(player);
        }

        if (ritualState == RitualState.FINISHED) {
            giveStackToPlayer(player, storedOutput.copy());
            playSoundAtAltar(SoundEvents.PLAYER_LEVELUP, 0.75F, 1.6F);

            storedOutput = ItemStack.EMPTY;
            ritualState = RitualState.EMPTY;
            activeDangerLevel = 1;
            inputProcessable = false;

            syncToClient();
            return InteractionResult.CONSUME;
        }

        if (held.isEmpty()) {
            if (ritualState == RitualState.HOLDING_INPUT && !storedInput.isEmpty()) {
                giveStackToPlayer(player, storedInput.copy());
                playSoundAtAltar(SoundEvents.ITEM_PICKUP, 0.55F, 1.2F);

                storedInput = ItemStack.EMPTY;
                storedOutput = ItemStack.EMPTY;
                ritualState = RitualState.EMPTY;
                activeDangerLevel = 1;
                inputProcessable = false;

                syncToClient();
            }

            return InteractionResult.CONSUME;
        }

        if (ritualState == RitualState.HOLDING_INPUT && !storedInput.isEmpty()) {
            if (ItemStack.isSameItemSameTags(storedInput, held)) {
                giveStackToPlayer(player, storedInput.copy());
                playSoundAtAltar(SoundEvents.ITEM_PICKUP, 0.55F, 1.2F);

                storedInput = ItemStack.EMPTY;
                storedOutput = ItemStack.EMPTY;
                ritualState = RitualState.EMPTY;
                activeDangerLevel = 1;
                inputProcessable = false;

                syncToClient();
                return InteractionResult.CONSUME;
            }

            giveStackToPlayer(player, storedInput.copy());
            playSoundAtAltar(SoundEvents.ITEM_PICKUP, 0.55F, 1.2F);
        }

        ItemStack inserted = held.copy();
        inserted.setCount(1);

        storedInput = inserted;
        storedOutput = ItemStack.EMPTY;
        ritualState = RitualState.HOLDING_INPUT;
        playSoundAtAltar(SoundEvents.ENCHANTMENT_TABLE_USE, 0.65F, 1.35F);

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }

        updateInputProcessable();
        syncToClient();

        return InteractionResult.CONSUME;
    }

    private InteractionResult handleWandUse(Player player) {
        if (ritualState == RitualState.HOLDING_INPUT) {
            AltarBaseRecipe recipe = getRecipeForStoredInput();

            if (recipe == null) {
                if (!storedInput.isEmpty()) {
                    giveStackToPlayer(player, storedInput.copy());
                }

                storedInput = ItemStack.EMPTY;
                storedOutput = ItemStack.EMPTY;
                ritualState = RitualState.EMPTY;
                activeDangerLevel = 1;
                inputProcessable = false;
                syncToClient();

                return InteractionResult.CONSUME;
            }

            startRitual(recipe, player);
            return InteractionResult.CONSUME;
        }

        if (ritualState == RitualState.FINISHED) {
            giveStackToPlayer(player, storedOutput.copy());
            playSoundAtAltar(SoundEvents.PLAYER_LEVELUP, 0.75F, 1.6F);

            storedOutput = ItemStack.EMPTY;
            ritualState = RitualState.EMPTY;
            activeDangerLevel = 1;
            inputProcessable = false;

            syncToClient();
            return InteractionResult.CONSUME;
        }

        return InteractionResult.CONSUME;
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

    private List<BlockPos> getBookshelfPositions() {
        List<BlockPos> list = new ArrayList<>();

        Map<BlockPos, Character> structure = buildStructureCharMap();

        for (var entry : structure.entrySet()) {
            if (entry.getValue() != 'G') continue;

            for (Direction dir : Direction.values()) {
                BlockPos pos = worldPosition.offset(rotateOffset(entry.getKey(), dir));

                if (level.getBlockState(pos).is(ModBlocks.AWAKENING_BOOKSHELF.get())) {
                    list.add(pos);
                    break;
                }
            }
        }

        return list;
    }

    private void startRitual(AltarBaseRecipe recipe, Player player) {
        if (level == null) {
            return;
        }

        ritualCasterUUID = player.getUUID();
        casterLeftRitualArea = false;

        boolean exhausted = isDepletableKnowledgeLayerExhausted();

        storedOutput = recipe.getResultItem(level.registryAccess()).copy();
        activeDangerLevel = recipe.getDangerLevel();
        processingTicks = 0;
        ritualState = RitualState.PROCESSING;
        inputProcessable = false;

        playSoundAtAltar(SoundEvents.BEACON_ACTIVATE, 0.9F, 1.15F);
        playSoundAtAltar(SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 0.65F);
        playSoundAtAltar(ModSounds.SCHOLARLY_INSIGHT_COURT.get(), 0.6F, 1.0F);

        if (exhausted && level instanceof ServerLevel serverLevel) {
            AABB area = new AABB(worldPosition).inflate(7, 3, 7);

            for (ServerPlayer nearbyPlayer : serverLevel.getEntitiesOfClass(ServerPlayer.class, area)) {
                nearbyPlayer.displayClientMessage(
                        Component.translatable("imprint.scholarly_insight_court.warning"),
                        true
                );
            }
        }

        syncToClient();
    }

    private void finishRitual() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        processingTicks = 0;
        storedInput = ItemStack.EMPTY;
        ritualState = RitualState.FINISHED;

        spawnRitualLightning(serverLevel);
        playSoundAtAltar(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.1F, 1.35F);
        playSoundAtAltar(SoundEvents.BEACON_POWER_SELECT, 0.85F, 1.45F);

        if (casterLeftRitualArea) {
            punishCasterForLeaving(serverLevel);
        }

        tryDepleteKnowledgeStones(activeDangerLevel);

        ritualCasterUUID = null;
        casterLeftRitualArea = false;

        syncToClient();
    }

    private void punishCasterForLeaving(ServerLevel serverLevel) {
        if (ritualCasterUUID == null) {
            return;
        }

        ServerPlayer caster = serverLevel.getServer()
                .getPlayerList()
                .getPlayer(ritualCasterUUID);

        if (caster == null || caster.level() != serverLevel) {
            return;
        }

        caster.displayClientMessage(
                Component.translatable("message.imprint.altar_base.caster_left"),
                true
        );

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(serverLevel);

        if (lightning != null) {
            lightning.moveTo(
                    caster.getX(),
                    caster.getY(),
                    caster.getZ()
            );

            serverLevel.addFreshEntity(lightning);
        }

        caster.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 1200, 3));
        caster.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
        caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 10));

        serverLevel.playSound(
                null,
                caster.blockPosition(),
                SoundEvents.LIGHTNING_BOLT_THUNDER,
                SoundSource.WEATHER,
                1.0F,
                1.25F
        );

        spawnFireAroundPlayer(serverLevel, caster.blockPosition());
    }

    private void spawnFireAroundPlayer(ServerLevel serverLevel, BlockPos center) {
        int fireCount = 4 + serverLevel.random.nextInt(5);

        for (int i = 0; i < fireCount; i++) {
            int dx = serverLevel.random.nextInt(7) - 3;
            int dz = serverLevel.random.nextInt(7) - 3;

            BlockPos basePos = center.offset(dx, 0, dz);
            BlockPos firePos = serverLevel.getHeightmapPos(
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                    basePos
            );

            if (serverLevel.isEmptyBlock(firePos)
                    && serverLevel.getBlockState(firePos.below()).isSolidRender(serverLevel, firePos.below())) {
                serverLevel.setBlock(
                        firePos,
                        Blocks.FIRE.defaultBlockState(),
                        Block.UPDATE_ALL
                );
            }
        }
    }

    private void updateInputProcessable() {
        AltarBaseRecipe recipe = getRecipeForStoredInput();
        inputProcessable = recipe != null;

        if (recipe != null) {
            activeDangerLevel = recipe.getDangerLevel();
        } else {
            activeDangerLevel = 1;
        }
    }

    @Nullable
    private AltarBaseRecipe getRecipeForStoredInput() {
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
            tickRitualProcessing();
        }

        formedParticleTimer++;

        if (formedParticleTimer >= 5) {
            formedParticleTimer = 0;
            spawnFormedIndicatorParticles();
        }
    }

    private void tickRitualProcessing() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        processingTicks++;

        checkCasterLeftRitualArea(serverLevel);

        spawnProcessingParticles(serverLevel);

        boolean exhausted = isDepletableKnowledgeLayerExhausted();

        if (processingTicks % (exhausted ? 10 : 20) == 0) {
            applyRandomSideEffects(serverLevel);

            if (exhausted) {
                applyDepletedExtraEffects(serverLevel);
            }
        }

        if (processingTicks >= PROCESSING_DURATION) {
            finishRitual();
        }

        syncToClient();
    }

    private void checkCasterLeftRitualArea(ServerLevel serverLevel) {
        if (casterLeftRitualArea || ritualCasterUUID == null) {
            return;
        }

        ServerPlayer caster = serverLevel.getServer()
                .getPlayerList()
                .getPlayer(ritualCasterUUID);

        if (caster == null || caster.level() != serverLevel) {
            casterLeftRitualArea = true;
            return;
        }

        if (!isInsideRitualProtectionArea(caster.blockPosition())) {
            casterLeftRitualArea = true;
        }
    }

    private void applyDepletedExtraEffects(ServerLevel serverLevel) {
        ServerPlayer caster = ritualCasterUUID == null
                ? null
                : serverLevel.getServer().getPlayerList().getPlayer(ritualCasterUUID);

        if (caster != null && caster.level() == serverLevel) {
            caster.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0));
            caster.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));

            if (serverLevel.random.nextFloat() < 0.35F) {
                caster.hurt(caster.damageSources().magic(), 1.0F);
            }
        }

        AABB area = new AABB(worldPosition).inflate(7.0D, 3.0D, 7.0D);
        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, area);

        for (ServerPlayer player : players) {
            if (caster != null && player.getUUID().equals(caster.getUUID())) {
                continue;
            }

            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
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

        spawnFormationCrystalParticles();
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

        spawnCrystalShatterParticles();
        syncToClient();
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

        return Math.max(0.0F, Math.min(1.0F, (crystalShatterTicks - partialTick) / (float) SHATTER_ANIMATION_TICKS));
    }

    public boolean shouldRenderCrystal(float partialTick) {
        return getCrystalGrowProgress(partialTick) > 0.0F
                || getCrystalShatterProgress(partialTick) > 0.0F;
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
            float t = getFlash(partialTick);
            return 0.6F + 0.4F * (float)Math.sin((level.getGameTime() + partialTick) * 0.4F);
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
        return (float)((Math.sin(time * 1.8F) + 1.0D) * 0.5D);
    }

    private void syncToClient() {
        setChanged();

        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    private void giveStackToPlayer(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private boolean isDepletableKnowledgeLayerExhausted() {
        return getDepletableKnowledgeStonePositions().isEmpty();
    }

    private void applyRandomSideEffects(ServerLevel serverLevel) {
        float chance = getSideEffectChance(activeDangerLevel);

        if (serverLevel.random.nextFloat() > chance) {
            return;
        }

        AABB area = new AABB(worldPosition).inflate(7.0D, 3.0D, 7.0D);
        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, area);

        if (players.isEmpty()) {
            return;
        }

        for (ServerPlayer player : players) {
            applyRitualSideEffect(player);
        }
    }

    private float getSideEffectChance(int dangerLevel) {
        return switch (dangerLevel) {
            case 1 -> 0.08F;
            case 2 -> 0.14F;
            case 3 -> 0.20F;
            case 4 -> 0.28F;
            default -> 0.36F;
        };
    }

    private void applyRitualSideEffect(ServerPlayer player) {
        if (level == null) {
            return;
        }

        int duration = 40 + activeDangerLevel * 20;
        int amplifier = Math.max(0, activeDangerLevel / 2 - 1);
        int roll = level.random.nextInt(5);

        switch (roll) {
            case 0 -> player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, duration + 40, amplifier));
            case 1 -> player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, Math.max(30, duration / 2), 0));
            case 2 -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, amplifier));
            case 3 -> player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, amplifier));
            case 4 -> player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, amplifier));
            default -> {
            }
        }
    }

    private void spawnRitualLightning(ServerLevel serverLevel) {
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(serverLevel);

        if (lightning == null) {
            return;
        }

        lightning.moveTo(
                worldPosition.getX() + 0.5D,
                worldPosition.getY(),
                worldPosition.getZ() + 0.5D
        );

        lightning.setVisualOnly(true);
        serverLevel.addFreshEntity(lightning);

        if (!isDepletableKnowledgeLayerExhausted()) {
            return;
        }

        for (int i = 0; i < 6 + serverLevel.random.nextInt(6); i++) {
            int dx = serverLevel.random.nextInt(9) - 4;
            int dz = serverLevel.random.nextInt(9) - 4;

            BlockPos pos = worldPosition.offset(dx, 0, dz);
            BlockPos top = serverLevel.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING,
                    pos
            );

            if (serverLevel.isEmptyBlock(top)
                    && serverLevel.getBlockState(top.below()).isSolidRender(serverLevel, top.below())) {

                serverLevel.setBlock(top, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    private void playSoundAtAltar(SoundEvent sound, float volume, float pitch) {
        if (level == null) {
            return;
        }

        level.playSound(
                null,
                worldPosition.getX() + 0.5D,
                worldPosition.getY() + 0.8D,
                worldPosition.getZ() + 0.5D,
                sound,
                SoundSource.BLOCKS,
                volume,
                pitch
        );
    }

    private void tryDepleteKnowledgeStones(int dangerLevel) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        float chance = getKnowledgeStoneDepletionChance(dangerLevel);

        if (serverLevel.random.nextFloat() > chance) {
            return;
        }

        List<BlockPos> candidates = getDepletableKnowledgeStonePositions();

        if (candidates.isEmpty()) {
            return;
        }

        Collections.shuffle(candidates);

        int count = 1 + serverLevel.random.nextInt(3);
        int limit = Math.min(count, candidates.size());

        for (int i = 0; i < limit; i++) {
            BlockPos pos = candidates.get(i);

            level.setBlock(
                    pos,
                    ModBlocks.DEPLETED_KNOWLEDGE_STONE.get().defaultBlockState(),
                    Block.UPDATE_ALL
            );

            playDepletionSound(pos);
            spawnDepletionParticles(pos);
        }
    }

    private void playDepletionSound(BlockPos pos) {
        if (level == null) {
            return;
        }

        level.playSound(
                null,
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.BLOCKS,
                0.8F,
                0.45F
        );

        level.playSound(
                null,
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D,
                SoundEvents.SCULK_BLOCK_BREAK,
                SoundSource.BLOCKS,
                0.55F,
                0.75F
        );
    }

    private float getKnowledgeStoneDepletionChance(int dangerLevel) {
        return switch (dangerLevel) {
            case 1 -> 0.0F;
            case 2 -> 0.15F;
            case 3 -> 0.20F;
            case 4 -> 0.25F;
            default -> 0.30F;
        };
    }

    private List<BlockPos> getKnowledgeStonePositions() {
        List<BlockPos> result = new ArrayList<>();

        if (level == null) {
            return result;
        }

        Map<BlockPos, Character> structure = buildStructureCharMap();

        for (Map.Entry<BlockPos, Character> entry : structure.entrySet()) {
            if (entry.getValue() != 'D') {
                continue;
            }

            for (Direction structureFacing : new Direction[]{Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.NORTH}) {
                BlockPos pos = worldPosition.offset(rotateOffset(entry.getKey(), structureFacing));

                if (level.getBlockState(pos).is(knowledgeBlock())) {
                    result.add(pos);
                    break;
                }
            }
        }

        return result;
    }

    private void spawnDepletionParticles(BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.25F, 0.25F, 0.25F),
                1.0F
        );

        serverLevel.sendParticles(
                dust,
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D,
                16,
                0.24D,
                0.20D,
                0.24D,
                0.02D
        );
    }

    private void spawnFormationCrystalParticles() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.65F, 0.2F, 1.0F),
                1.0F
        );

        serverLevel.sendParticles(
                dust,
                worldPosition.getX() + 0.5D,
                worldPosition.getY() + 0.72D,
                worldPosition.getZ() + 0.5D,
                18,
                0.18D,
                0.12D,
                0.18D,
                0.015D
        );
    }

    private void spawnCrystalShatterParticles() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.55F, 0.05F, 0.9F),
                1.15F
        );

        serverLevel.sendParticles(
                dust,
                worldPosition.getX() + 0.5D,
                worldPosition.getY() + 0.82D,
                worldPosition.getZ() + 0.5D,
                32,
                0.26D,
                0.20D,
                0.26D,
                0.025D
        );
    }

    private void spawnProcessingParticles(ServerLevel serverLevel) {
        spawnKnowledgeStoneRunes(serverLevel);
        spawnLargePurpleMistRing(serverLevel);
    }

    private void spawnKnowledgeStoneRunes(ServerLevel serverLevel) {
        List<BlockPos> stones = getKnowledgeStonePositions();

        if (stones.isEmpty()) {
            return;
        }

        long gameTime = serverLevel.getGameTime();

        DustParticleOptions blueVioletDust = new DustParticleOptions(
                new Vector3f(0.35F, 0.15F, 1.0F),
                0.75F
        );

        DustParticleOptions paleCyanDust = new DustParticleOptions(
                new Vector3f(0.25F, 0.85F, 1.0F),
                0.55F
        );

        for (BlockPos stone : stones) {
            double baseX = stone.getX() + 0.5D;
            double baseY = stone.getY() + 1.03D;
            double baseZ = stone.getZ() + 0.5D;

            double baseAngle = (gameTime * 0.08D) + (stone.asLong() % 360) * 0.017D;

            for (int i = 0; i < 5; i++) {
                double angle = baseAngle + i * (Math.PI * 2.0D / 5.0D);
                double radius = 0.18D + serverLevel.random.nextDouble() * 0.28D;

                double x = baseX + Math.cos(angle) * radius;
                double z = baseZ + Math.sin(angle) * radius;
                double y = baseY + serverLevel.random.nextDouble() * 0.35D;

                double upward = 0.16D + serverLevel.random.nextDouble() * 0.18D;

                serverLevel.sendParticles(
                        ParticleTypes.ENCHANT,
                        x,
                        y,
                        z,
                        1,
                        0.0D,
                        upward,
                        0.0D,
                        0.11D
                );

                serverLevel.sendParticles(
                        i % 2 == 0 ? blueVioletDust : paleCyanDust,
                        x,
                        y,
                        z,
                        1,
                        0.015D,
                        upward * 0.35D,
                        0.015D,
                        0.015D
                );
            }

            if (serverLevel.random.nextFloat() < 0.35F) {
                serverLevel.sendParticles(
                        ParticleTypes.ENCHANT,
                        baseX,
                        baseY + 0.15D,
                        baseZ,
                        2,
                        0.18D,
                        0.35D,
                        0.18D,
                        0.16D
                );
            }
        }
    }

    private void spawnLargePurpleMistRing(ServerLevel serverLevel) {
        long gameTime = serverLevel.getGameTime();

        double centerX = worldPosition.getX() + 0.5D;
        double centerY = worldPosition.getY() + 0.82D;
        double centerZ = worldPosition.getZ() + 0.5D;

        for (int i = 0; i < 12; i++) {
            double angle = (Math.PI * 2.0D / 12.0D) * i + gameTime * 0.025D;

            double radius = 1.65D + serverLevel.random.nextDouble() * 1.25D;

            double x = centerX + Math.cos(angle) * radius;
            double z = centerZ + Math.sin(angle) * radius;
            double y = centerY + serverLevel.random.nextDouble() * 0.45D;

            double driftX = -Math.sin(angle) * 0.008D;
            double driftZ = Math.cos(angle) * 0.008D;

            serverLevel.sendParticles(
                    ParticleTypes.DRAGON_BREATH,
                    x,
                    y,
                    z,
                    1,
                    driftX,
                    0.008D,
                    driftZ,
                    0.008D
            );
        }

        for (int i = 0; i < 4; i++) {
            double angle = serverLevel.random.nextDouble() * Math.PI * 2.0D;
            double radius = 0.65D + serverLevel.random.nextDouble() * 0.55D;

            serverLevel.sendParticles(
                    ParticleTypes.WITCH,
                    centerX + Math.cos(angle) * radius,
                    centerY + 0.12D + serverLevel.random.nextDouble() * 0.35D,
                    centerZ + Math.sin(angle) * radius,
                    1,
                    0.02D,
                    0.012D,
                    0.02D,
                    0.01D
            );
        }
    }

    private void spawnFormedIndicatorParticles() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions redDust = new DustParticleOptions(
                new Vector3f(1.0F, 0.05F, 0.05F),
                0.85F
        );

        serverLevel.sendParticles(
                redDust,
                worldPosition.getX() + 0.5D,
                worldPosition.getY() + 1.25D,
                worldPosition.getZ() + 0.5D,
                2,
                0.22D,
                0.10D,
                0.22D,
                0.002D
        );
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (level == null || level.isClientSide()) {
            return;
        }

        formed = false;
        working = false;

        refreshFormedState();
        updateInputProcessable();
        syncToClient();
    }

    @Override
    public MultiblockCheckResult checkStructure() {
        if (level == null) {
            return new MultiblockCheckResult(false, BlockPos.ZERO, null, null);
        }

        Direction[] candidates = {
                Direction.WEST,
                Direction.EAST,
                Direction.SOUTH,
                Direction.NORTH
        };

        for (Direction structureFacing : candidates) {
            MultiblockCheckResult result = checkStructureWithFacing(structureFacing);

            if (result.valid()) {
                return result;
            }
        }

        return new MultiblockCheckResult(false, BlockPos.ZERO, null, null);
    }

    private MultiblockCheckResult checkStructureWithFacing(Direction structureFacing) {
        Map<BlockPos, Character> expected = buildStructureCharMap();

        for (Map.Entry<BlockPos, Character> entry : expected.entrySet()) {
            BlockPos templateOffset = entry.getKey();
            char symbol = entry.getValue();

            if (symbol == N) {
                continue;
            }

            BlockPos rotatedOffset = rotateOffset(templateOffset, structureFacing);
            BlockPos targetPos = worldPosition.offset(rotatedOffset);
            BlockState actualState = level.getBlockState(targetPos);

            if (!matches(symbol, actualState)) {
                return new MultiblockCheckResult(
                        false,
                        templateOffset,
                        expectedBlockFor(symbol),
                        actualState.getBlock()
                );
            }
        }

        return new MultiblockCheckResult(true, BlockPos.ZERO, Blocks.AIR, Blocks.AIR);
    }

    private boolean matches(char symbol, BlockState actualState) {
        return switch (symbol) {
            case 'A' -> actualState.is(Blocks.DEEPSLATE_BRICKS);
            case 'B' -> actualState.is(Blocks.CHISELED_DEEPSLATE);
            case 'C' -> actualState.is(Blocks.OBSIDIAN);
            case 'D' -> actualState.is(knowledgeBlock())
                    || actualState.is(ModBlocks.DEPLETED_KNOWLEDGE_STONE.get());
            case 'E' -> actualState.is(Blocks.LAPIS_BLOCK);
            case 'F' -> actualState.is(ModBlocks.SCHOLARLY_INSIGHT_COURT.get());
            case 'G' -> actualState.is(ModBlocks.AWAKENING_BOOKSHELF.get());
            case 'H' -> actualState.is(ModBlocks.ALTAR_BASE.get());
            case 'J' -> matchesSlab(actualState);
            default -> true;
        };
    }

    private boolean matchesSlab(BlockState actualState) {
        if (!actualState.is(Blocks.DEEPSLATE_BRICK_SLAB)) {
            return false;
        }

        if (CHECK_SLAB_TYPE && actualState.hasProperty(SlabBlock.TYPE)) {
            return actualState.getValue(SlabBlock.TYPE) == EXPECTED_SLAB_TYPE;
        }

        return true;
    }

    private static BlockPos rotateOffset(BlockPos offset, Direction facing) {
        int x = offset.getX();
        int y = offset.getY();
        int z = offset.getZ();

        return switch (facing) {
            case WEST -> offset;
            case EAST -> new BlockPos(-x, y, -z);
            case SOUTH -> new BlockPos(-z, y, x);
            case NORTH -> new BlockPos(z, y, -x);
            default -> offset;
        };
    }

    private static Map<BlockPos, Character> buildStructureCharMap() {
        Map<BlockPos, Character> map = new HashMap<>();

        addLayer(map, -1, LAYER_1);
        addLayer(map, 0, LAYER_2);
        addLayer(map, 1, LAYER_3);

        return map;
    }

    private static Map<BlockPos, Block> buildStructureBlockMap() {
        Map<BlockPos, Block> map = new HashMap<>();

        for (Map.Entry<BlockPos, Character> entry : buildStructureCharMap().entrySet()) {
            char symbol = entry.getValue();

            if (symbol == N) {
                continue;
            }

            map.put(entry.getKey(), expectedBlockFor(symbol));
        }

        return map;
    }

    private static void addLayer(Map<BlockPos, Character> map, int y, String[] layer) {
        int centerZ = layer.length / 2;

        for (int row = 0; row < layer.length; row++) {
            String[] tokens = layer[row].trim().split("\\s+");
            int centerX = tokens.length / 2;

            for (int col = 0; col < tokens.length; col++) {
                if (tokens[col].isEmpty()) {
                    continue;
                }

                char symbol = tokens[col].charAt(0);

                if (symbol == N) {
                    continue;
                }

                int x = col - centerX;
                int z = row - centerZ;

                map.put(new BlockPos(x, y, z), symbol);
            }
        }
    }

    private static Block expectedBlockFor(char symbol) {
        return switch (symbol) {
            case 'A' -> Blocks.DEEPSLATE_BRICKS;
            case 'B' -> Blocks.CHISELED_DEEPSLATE;
            case 'C' -> Blocks.OBSIDIAN;
            case 'D' -> knowledgeBlock();
            case 'E' -> Blocks.LAPIS_BLOCK;
            case 'F' -> ModBlocks.SCHOLARLY_INSIGHT_COURT.get();
            case 'G' -> ModBlocks.AWAKENING_BOOKSHELF.get();
            case 'H' -> ModBlocks.ALTAR_BASE.get();
            case 'J' -> Blocks.DEEPSLATE_BRICK_SLAB;
            default -> Blocks.AIR;
        };
    }

    private List<BlockPos> getDepletableKnowledgeStonePositions() {
        List<BlockPos> result = new ArrayList<>();

        if (level == null) {
            return result;
        }

        Map<BlockPos, Character> structure = buildStructureCharMap();

        for (Map.Entry<BlockPos, Character> entry : structure.entrySet()) {
            if (entry.getValue() != 'D') {
                continue;
            }

            BlockPos templateOffset = entry.getKey();

            for (Direction structureFacing : new Direction[]{Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.NORTH}) {
                BlockPos rotatedOffset = rotateOffset(templateOffset, structureFacing);
                BlockPos worldPos = worldPosition.offset(rotatedOffset);

                if (!level.getBlockState(worldPos).is(knowledgeBlock())) {
                    continue;
                }

                if (hasBookshelfAbove(worldPos)) {
                    continue;
                }

                result.add(worldPos);
                break;
            }
        }

        return result;
    }

    private boolean hasBookshelfAbove(BlockPos pos) {
        if (level == null) {
            return false;
        }

        return level.getBlockState(pos.above()).is(ModBlocks.AWAKENING_BOOKSHELF.get());
    }

    private static Block knowledgeBlock() {
        return ModBlocks.EXPERIENCE_VENT.get();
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

        if (!storedInput.isEmpty()) {
            tag.put("StoredInput", storedInput.save(new CompoundTag()));
        }

        if (!storedOutput.isEmpty()) {
            tag.put("StoredOutput", storedOutput.save(new CompoundTag()));
        }

        tag.putBoolean("CasterLeftRitualArea", casterLeftRitualArea);

        if (ritualCasterUUID != null) {
            tag.putUUID("RitualCasterUUID", ritualCasterUUID);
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

        casterLeftRitualArea = tag.getBoolean("CasterLeftRitualArea");

        ritualCasterUUID = tag.hasUUID("RitualCasterUUID")
                ? tag.getUUID("RitualCasterUUID")
                : null;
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
package org.kdvcs.imprint.blockentity.multiblock.altar_base;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.kdvcs.imprint.init.ModSounds;
import org.kdvcs.imprint.recipe.AltarBaseRecipe;

public final class AltarBaseRitual {

    private AltarBaseRitual() {
    }

    public static void startRitual(
            AltarBaseBlockEntity altar,
            AltarBaseRecipe recipe,
            Player player
    ) {
        if (altar.getLevel() == null) {
            return;
        }

        altar.ritualCasterUUID = player.getUUID();
        altar.casterLeftRitualArea = false;

        boolean exhausted = altar.isDepletableKnowledgeLayerExhausted();

        altar.storedOutput = recipe.getResultItem(altar.getLevel().registryAccess()).copy();
        altar.activeDangerLevel = recipe.getDangerLevel();
        altar.processingTicks = 0;
        altar.ritualState = RitualState.PROCESSING;
        altar.inputProcessable = false;

        AltarBaseEffects.playSoundAtAltar(altar, SoundEvents.BEACON_ACTIVATE, 0.9F, 1.15F);
        AltarBaseEffects.playSoundAtAltar(altar, SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 0.65F);
        AltarBaseEffects.playSoundAtAltar(altar, ModSounds.SCHOLARLY_INSIGHT_COURT.get(), 0.6F, 1.0F);

        if (exhausted && altar.getLevel() instanceof ServerLevel serverLevel) {
            for (ServerPlayer nearbyPlayer : serverLevel.getEntitiesOfClass(
                    ServerPlayer.class,
                    new net.minecraft.world.phys.AABB(altar.getBlockPos()).inflate(7, 3, 7)
            )) {
                nearbyPlayer.displayClientMessage(
                        Component.translatable("imprint.scholarly_insight_court.warning"),
                        true
                );
            }
        }

        altar.syncToClient();
    }

    public static void tickRitualProcessing(AltarBaseBlockEntity altar) {
        if (!(altar.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        altar.processingTicks++;

        checkCasterLeftRitualArea(altar, serverLevel);
        AltarBaseEffects.spawnProcessingParticles(altar, serverLevel);

        boolean exhausted = altar.isDepletableKnowledgeLayerExhausted();

        if (altar.processingTicks % (exhausted ? 10 : 20) == 0) {
            AltarBaseEffects.applyRandomSideEffects(altar, serverLevel);

            if (exhausted) {
                AltarBaseEffects.applyDepletedExtraEffects(altar, serverLevel);
            }
        }

        if (altar.processingTicks >= AltarBaseBlockEntity.PROCESSING_DURATION) {
            finishRitual(altar);
        }

        altar.syncToClient();
    }

    private static void finishRitual(AltarBaseBlockEntity altar) {
        if (!(altar.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        altar.processingTicks = 0;
        altar.storedInput = ItemStack.EMPTY;
        altar.ritualState = RitualState.FINISHED;

        AltarBaseEffects.spawnRitualLightning(altar, serverLevel);
        AltarBaseEffects.playSoundAtAltar(altar, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.1F, 1.35F);
        AltarBaseEffects.playSoundAtAltar(altar, SoundEvents.BEACON_POWER_SELECT, 0.85F, 1.45F);

        if (altar.casterLeftRitualArea) {
            AltarBaseEffects.punishCasterForLeaving(altar, serverLevel);
        }

        depleteKnowledgeStones(altar, serverLevel, altar.activeDangerLevel);

        altar.ritualCasterUUID = null;
        altar.casterLeftRitualArea = false;

        altar.syncToClient();
    }

    private static void checkCasterLeftRitualArea(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel
    ) {
        if (altar.casterLeftRitualArea || altar.ritualCasterUUID == null) {
            return;
        }

        ServerPlayer caster = serverLevel.getServer()
                .getPlayerList()
                .getPlayer(altar.ritualCasterUUID);

        if (caster == null || caster.level() != serverLevel) {
            altar.casterLeftRitualArea = true;
            return;
        }

        if (!altar.isInsideRitualProtectionArea(caster.blockPosition())) {
            altar.casterLeftRitualArea = true;
        }
    }

    private static void depleteKnowledgeStones(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel,
            int dangerLevel
    ) {
        float chance = getKnowledgeStoneDepletionChance(dangerLevel);

        if (serverLevel.random.nextFloat() > chance) {
            return;
        }

        java.util.List<BlockPos> candidates = altar.getDepletableKnowledgeStonePositions();

        if (candidates.isEmpty()) {
            return;
        }

        java.util.Collections.shuffle(candidates);

        int count = 1 + serverLevel.random.nextInt(3);
        int limit = Math.min(count, candidates.size());

        for (int i = 0; i < limit; i++) {
            BlockPos pos = candidates.get(i);

            altar.getLevel().setBlock(
                    pos,
                    org.kdvcs.imprint.init.ModBlocks.DEPLETED_KNOWLEDGE_STONE.get().defaultBlockState(),
                    net.minecraft.world.level.block.Block.UPDATE_ALL
            );

            AltarBaseEffects.playDepletionSound(altar, pos);
            AltarBaseEffects.spawnDepletionParticles(altar, pos);
        }
    }

    private static float getKnowledgeStoneDepletionChance(int dangerLevel) {
        return switch (dangerLevel) {
            case 1 -> 0.0F;
            case 2 -> 0.15F;
            case 3 -> 0.20F;
            case 4 -> 0.25F;
            default -> 0.30F;
        };
    }
}
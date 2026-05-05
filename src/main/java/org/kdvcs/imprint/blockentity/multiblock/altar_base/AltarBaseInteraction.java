package org.kdvcs.imprint.blockentity.multiblock.altar_base;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.kdvcs.imprint.init.ModItems;
import org.kdvcs.imprint.recipe.AltarBaseRecipe;

public final class AltarBaseInteraction {

    private AltarBaseInteraction() {
    }

    public static InteractionResult handlePlayerUse(
            AltarBaseBlockEntity altar,
            Player player,
            InteractionHand hand
    ) {
        if (altar.getLevel() == null || altar.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!altar.refreshFormedState()) {
            player.displayClientMessage(
                    Component.translatable("message.imprint.altar_base.structure_missing"),
                    true
            );
            return InteractionResult.CONSUME;
        }

        ItemStack held = player.getItemInHand(hand);
        boolean holdingWand = held.is(ModItems.INSIGHT_WAND.get());

        if (altar.ritualState == RitualState.PROCESSING) {
            player.displayClientMessage(
                    Component.translatable("message.imprint.altar_base.processing"),
                    true
            );
            return InteractionResult.CONSUME;
        }

        if (holdingWand) {
            return handleWandUse(altar, player);
        }

        if (altar.ritualState == RitualState.FINISHED) {
            return takeOutput(altar, player);
        }

        if (held.isEmpty()) {
            if (altar.ritualState == RitualState.HOLDING_INPUT && !altar.storedInput.isEmpty()) {
                takeInput(altar, player);
            }

            return InteractionResult.CONSUME;
        }

        if (altar.ritualState == RitualState.HOLDING_INPUT && !altar.storedInput.isEmpty()) {
            if (ItemStack.isSameItemSameTags(altar.storedInput, held)) {
                takeInput(altar, player);
                return InteractionResult.CONSUME;
            }

            altar.giveStackToPlayer(player, altar.storedInput.copy());
            AltarBaseEffects.playSoundAtAltar(altar, SoundEvents.ITEM_PICKUP, 0.55F, 1.2F);
        }

        ItemStack inserted = held.copy();
        inserted.setCount(1);

        altar.storedInput = inserted;
        altar.storedOutput = ItemStack.EMPTY;
        altar.ritualState = RitualState.HOLDING_INPUT;

        AltarBaseEffects.playSoundAtAltar(altar, SoundEvents.ENCHANTMENT_TABLE_USE, 0.65F, 1.35F);

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }

        altar.updateInputProcessable();
        altar.syncToClient();

        return InteractionResult.CONSUME;
    }

    private static InteractionResult handleWandUse(AltarBaseBlockEntity altar, Player player) {
        if (altar.ritualState == RitualState.HOLDING_INPUT) {
            AltarBaseRecipe recipe = altar.getRecipeForStoredInput();

            if (recipe == null) {
                if (!altar.storedInput.isEmpty()) {
                    altar.giveStackToPlayer(player, altar.storedInput.copy());
                }

                altar.storedInput = ItemStack.EMPTY;
                altar.storedOutput = ItemStack.EMPTY;
                altar.ritualState = RitualState.EMPTY;
                altar.activeDangerLevel = 1;
                altar.inputProcessable = false;
                altar.syncToClient();

                return InteractionResult.CONSUME;
            }

            AltarBaseRitual.startRitual(altar, recipe, player);
            return InteractionResult.CONSUME;
        }

        if (altar.ritualState == RitualState.FINISHED) {
            return takeOutput(altar, player);
        }

        return InteractionResult.CONSUME;
    }

    private static InteractionResult takeInput(AltarBaseBlockEntity altar, Player player) {
        altar.giveStackToPlayer(player, altar.storedInput.copy());
        AltarBaseEffects.playSoundAtAltar(altar, SoundEvents.ITEM_PICKUP, 0.55F, 1.2F);

        altar.storedInput = ItemStack.EMPTY;
        altar.storedOutput = ItemStack.EMPTY;
        altar.ritualState = RitualState.EMPTY;
        altar.activeDangerLevel = 1;
        altar.inputProcessable = false;

        altar.syncToClient();
        return InteractionResult.CONSUME;
    }

    private static InteractionResult takeOutput(AltarBaseBlockEntity altar, Player player) {
        altar.giveStackToPlayer(player, altar.storedOutput.copy());
        AltarBaseEffects.playSoundAtAltar(altar, SoundEvents.PLAYER_LEVELUP, 0.75F, 1.6F);

        altar.storedOutput = ItemStack.EMPTY;
        altar.ritualState = RitualState.EMPTY;
        altar.activeDangerLevel = 1;
        altar.inputProcessable = false;

        altar.syncToClient();
        return InteractionResult.CONSUME;
    }
}
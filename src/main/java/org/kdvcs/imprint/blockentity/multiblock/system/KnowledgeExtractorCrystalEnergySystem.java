package org.kdvcs.imprint.blockentity.multiblock.system;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.kdvcs.imprint.blockentity.component.KnowledgeCrystalBlockEntity;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;
import org.kdvcs.imprint.recipe.KnowledgeExtractorRecipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KnowledgeExtractorCrystalEnergySystem {

    private static final int KNOWLEDGE_CRYSTAL_RANGE = 5;
    private static final int MAX_LINKED_CRYSTALS = 3;
    private static final int CRYSTAL_DRAIN_INTERVAL = 5;
    private static final int BASE_CRYSTAL_DRAIN = 1;

    private final KnowledgeExtractorBlockEntity machine;

    private int drainTimer = 0;

    public KnowledgeExtractorCrystalEnergySystem(KnowledgeExtractorBlockEntity machine) {
        this.machine = machine;
    }

    public boolean tickDrain(KnowledgeExtractorRecipe recipe, ItemStack input, int progressStep) {
        if (progressStep <= 0) {
            return false;
        }

        if (!hasAnyAvailableCrystal()) {
            drainTimer = 0;
            return false;
        }

        int costPerInterval = calculateCrystalDrainCost(recipe, input);

        drainTimer += costPerInterval * progressStep;

        int costToPay = drainTimer / CRYSTAL_DRAIN_INTERVAL;

        if (costToPay <= 0) {
            return true;
        }

        if (!consumeCrystalChargeEvenly(costToPay)) {
            drainTimer = 0;
            return false;
        }

        drainTimer = drainTimer % CRYSTAL_DRAIN_INTERVAL;
        return true;
    }

    public void resetTimer() {
        drainTimer = 0;
    }

    public void save(CompoundTag tag) {
        tag.putInt("CrystalDrainTimer", drainTimer);
    }

    public void load(CompoundTag tag) {
        drainTimer = tag.getInt("CrystalDrainTimer");
    }

    private int calculateFunctionScore() {
        int acceleratorScore = Math.min(
                machine.getInstalledAcceleratorCount(),
                KnowledgeExtractorBlockEntity.MAX_ACCELERATOR_COUNT
        );

        int ventScore = Math.min(
                machine.getInstalledVentCount(),
                KnowledgeExtractorBlockEntity.MAX_VENT_COUNT
        );

        return acceleratorScore + ventScore;
    }

    private int calculateEnchantmentPowerScore(KnowledgeExtractorRecipe recipe, ItemStack input) {
        int producedExperience = recipe.getExperienceAmount(input);

        if (producedExperience >= 2000) return 5;
        if (producedExperience >= 1250) return 4;
        if (producedExperience >= 750) return 3;
        if (producedExperience >= 500) return 2;
        if (producedExperience >= 250) return 1;

        return 0;
    }

    private int calculateIntensityLevel(KnowledgeExtractorRecipe recipe, ItemStack input) {
        int totalScore = calculateFunctionScore() + calculateEnchantmentPowerScore(recipe, input);

        if (totalScore >= 10) return 5;
        if (totalScore >= 8) return 4;
        if (totalScore >= 6) return 3;
        if (totalScore >= 3) return 2;
        if (totalScore >= 1) return 1;

        return 0;
    }

    private int calculateCrystalDrainCost(KnowledgeExtractorRecipe recipe, ItemStack input) {
        int intensityLevel = calculateIntensityLevel(recipe, input);

        return switch (intensityLevel) {
            case 5 -> BASE_CRYSTAL_DRAIN + 7;
            case 4 -> BASE_CRYSTAL_DRAIN + 5;
            case 3 -> BASE_CRYSTAL_DRAIN + 3;
            case 2 -> BASE_CRYSTAL_DRAIN + 2;
            case 1 -> BASE_CRYSTAL_DRAIN + 1;
            default -> BASE_CRYSTAL_DRAIN;
        };
    }

    private boolean hasAnyAvailableCrystal() {
        return !findAvailableKnowledgeCrystals().isEmpty();
    }

    private List<KnowledgeCrystalBlockEntity> findAvailableKnowledgeCrystals() {
        List<KnowledgeCrystalBlockEntity> crystals = new ArrayList<>();

        Level level = machine.getLevel();

        if (level == null) {
            return crystals;
        }

        BlockPos center = machine.getBlockPos();
        int range = KNOWLEDGE_CRYSTAL_RANGE;
        int rangeSqr = range * range;

        BlockPos.betweenClosedStream(
                center.offset(-range, -range, -range),
                center.offset(range, range, range)
        ).forEach(pos -> {
            if (pos.distSqr(center) > rangeSqr) {
                return;
            }

            BlockEntity be = level.getBlockEntity(pos);

            if (be instanceof KnowledgeCrystalBlockEntity crystal && crystal.hasCharge()) {
                crystals.add(crystal);
            }
        });

        crystals.sort(Comparator.comparingDouble(
                crystal -> crystal.getBlockPos().distSqr(center)
        ));

        if (crystals.size() > MAX_LINKED_CRYSTALS) {
            return new ArrayList<>(crystals.subList(0, MAX_LINKED_CRYSTALS));
        }

        return crystals;
    }

    private int getTotalAvailableCrystalCharge(List<KnowledgeCrystalBlockEntity> crystals) {
        int total = 0;

        for (KnowledgeCrystalBlockEntity crystal : crystals) {
            total += crystal.getCharge();
        }

        return total;
    }

    private boolean consumeCrystalChargeEvenly(int amountPerCrystal) {
        List<KnowledgeCrystalBlockEntity> crystals = findAvailableKnowledgeCrystals();

        if (crystals.isEmpty()) {
            return false;
        }

        int totalRequired = amountPerCrystal * crystals.size();

        if (getTotalAvailableCrystalCharge(crystals) < totalRequired) {
            return false;
        }

        for (KnowledgeCrystalBlockEntity crystal : crystals) {
            if (!crystal.hasCharge()) {
                return false;
            }

            crystal.consumeCharge(amountPerCrystal);

            if (machine.getLevel() != null && machine.getLevel().random.nextFloat() < 0.65F) {
                spawnCrystalLinkParticles(crystal);
            }
        }

        return true;
    }

    private void spawnCrystalLinkParticles(KnowledgeCrystalBlockEntity crystal) {
        Level level = machine.getLevel();

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 from = Vec3.atCenterOf(crystal.getBlockPos()).add(0.0D, 0.35D, 0.0D);
        Vec3 to = Vec3.atCenterOf(machine.getBlockPos()).add(0.0D, 0.45D, 0.0D);

        Vec3 delta = to.subtract(from);
        double length = delta.length();

        if (length <= 0.001D) {
            return;
        }

        Vec3 direction = delta.normalize();

        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.45F, 0.22F, 1.0F),
                0.75F
        );

        int points = Math.max(6, (int) (length * 4.0D));

        for (int i = 0; i <= points; i++) {
            double t = i / (double) points;

            Vec3 pos = from.add(direction.scale(length * t));

            double wave = Math.sin((serverLevel.getGameTime() + i) * 0.35D) * 0.035D;

            serverLevel.sendParticles(
                    dust,
                    pos.x,
                    pos.y + wave,
                    pos.z,
                    1,
                    0.015D,
                    0.015D,
                    0.015D,
                    0.0D
            );
        }
    }
}
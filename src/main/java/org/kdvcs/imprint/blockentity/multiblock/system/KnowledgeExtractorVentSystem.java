package org.kdvcs.imprint.blockentity.multiblock.system;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.kdvcs.imprint.blockentity.multiblock.KnowledgeExtractorBlockEntity;

public class KnowledgeExtractorVentSystem {

    private final KnowledgeExtractorBlockEntity machine;

    public KnowledgeExtractorVentSystem(KnowledgeExtractorBlockEntity machine) {
        this.machine = machine;
    }

    public void handleExperienceOverflow(int producedExperience) {
        Level level = machine.getLevel();

        if (!(level instanceof ServerLevel serverLevel)) return;
        if (machine.getLogicalVentOffsets().isEmpty()) return;
        if (producedExperience <= 0) return;

        for (BlockPos logicalOffset : machine.getLogicalVentOffsets()) {
            BlockPos rotatedOffset = machine.rotateLogicalOffset(logicalOffset);
            BlockPos ventPos = machine.getBlockPos().offset(rotatedOffset);

            float chance = calculateVentEjectionChance(producedExperience);

            if (level.random.nextFloat() > chance) {
                continue;
            }

            int xpAmount = calculateVentExperienceAmount(level, producedExperience);
            ejectExperienceFromVent(serverLevel, ventPos, rotatedOffset, xpAmount);
        }
    }

    private float calculateVentEjectionChance(int producedExperience) {
        int tier = Math.max(1, producedExperience / 250);
        return Math.min(0.90f, 0.45f + tier * 0.10f);
    }

    private int calculateVentExperienceAmount(Level level, int producedExperience) {
        int tier = Math.max(1, producedExperience / 250);

        int min = tier * 4;
        int max = tier * 8;

        return min + level.random.nextInt(max - min + 1);
    }

    private void ejectExperienceFromVent(
            ServerLevel serverLevel,
            BlockPos ventPos,
            BlockPos rotatedOffset,
            int xpAmount
    ) {
        Vec3 direction = getVentEjectionDirection(rotatedOffset);

        double spawnX = ventPos.getX() + 0.5 + direction.x * 0.62;
        double spawnY = ventPos.getY() + 0.65;
        double spawnZ = ventPos.getZ() + 0.5 + direction.z * 0.62;

        spawnVentParticles(serverLevel, spawnX, spawnY, spawnZ, direction);

        net.minecraft.world.entity.ExperienceOrb orb =
                new net.minecraft.world.entity.ExperienceOrb(
                        serverLevel,
                        spawnX,
                        spawnY,
                        spawnZ,
                        xpAmount
                );

        orb.setDeltaMovement(
                direction.x * 0.16,
                0.16,
                direction.z * 0.16
        );

        serverLevel.addFreshEntity(orb);
    }

    private Vec3 getVentEjectionDirection(BlockPos rotatedOffset) {
        double x = Integer.compare(rotatedOffset.getX(), 0);
        double z = Integer.compare(rotatedOffset.getZ(), 0);

        Vec3 direction = new Vec3(x, 0.0, z);

        if (direction.lengthSqr() < 0.0001) {
            return new Vec3(0.0, 0.0, 1.0);
        }

        return direction.normalize();
    }

    private void spawnVentParticles(
            ServerLevel serverLevel,
            double x,
            double y,
            double z,
            Vec3 direction
    ) {
        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.45f, 0.25f, 1.0f),
                1.0f
        );

        serverLevel.sendParticles(
                dust,
                x,
                y,
                z,
                18,
                0.12,
                0.08,
                0.12,
                0.025
        );

        serverLevel.sendParticles(
                net.minecraft.core.particles.ParticleTypes.ENCHANT,
                x + direction.x * 0.25,
                y + 0.05,
                z + direction.z * 0.25,
                12,
                0.18,
                0.10,
                0.18,
                0.04
        );
    }
}
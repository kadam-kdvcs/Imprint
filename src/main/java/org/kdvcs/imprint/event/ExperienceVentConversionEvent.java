package org.kdvcs.imprint.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.init.ModBlocks;

@Mod.EventBusSubscriber(modid = Imprint.MODID)
public class ExperienceVentConversionEvent {

    private static final float CONVERSION_CHANCE = 0.125f;

    @SubscribeEvent
    public static void onExperienceBottleImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof ThrownExperienceBottle bottle)) {
            return;
        }

        if (!(bottle.level() instanceof ServerLevel level)) {
            return;
        }

        if (!(event.getRayTraceResult() instanceof net.minecraft.world.phys.BlockHitResult hit)) {
            return;
        }

        BlockPos pos = hit.getBlockPos();

        if (!level.getBlockState(pos).is(Blocks.CRYING_OBSIDIAN)) {
            return;
        }

        spawnAttemptParticles(level, pos);

        if (level.random.nextFloat() >= CONVERSION_CHANCE) {
            level.playSound(
                    null,
                    pos,
                    SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.BLOCKS,
                    0.35f,
                    0.8f + level.random.nextFloat() * 0.4f
            );
            return;
        }

        level.setBlock(
                pos,
                ModBlocks.EXPERIENCE_VENT.get().defaultBlockState(),
                3
        );

        spawnSuccessParticles(level, pos);

        level.playSound(
                null,
                pos,
                SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.BLOCKS,
                1.0f,
                0.7f
        );

        level.playSound(
                null,
                pos,
                SoundEvents.RESPAWN_ANCHOR_CHARGE,
                SoundSource.BLOCKS,
                0.8f,
                1.25f
        );
    }

    private static void spawnAttemptParticles(ServerLevel level, BlockPos pos) {
        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.35f, 0.2f, 0.9f),
                0.8f
        );

        level.sendParticles(
                dust,
                pos.getX() + 0.5,
                pos.getY() + 0.65,
                pos.getZ() + 0.5,
                12,
                0.35,
                0.25,
                0.35,
                0.02
        );
    }

    private static void spawnSuccessParticles(ServerLevel level, BlockPos pos) {
        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.65f, 0.35f, 1.0f),
                1.25f
        );

        level.sendParticles(
                dust,
                pos.getX() + 0.5,
                pos.getY() + 0.65,
                pos.getZ() + 0.5,
                48,
                0.55,
                0.45,
                0.55,
                0.04
        );

        level.sendParticles(
                ParticleTypes.ENCHANT,
                pos.getX() + 0.5,
                pos.getY() + 0.85,
                pos.getZ() + 0.5,
                32,
                0.65,
                0.45,
                0.65,
                0.08
        );
    }
}
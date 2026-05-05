package org.kdvcs.imprint.blockentity.multiblock.altar_base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

import java.util.List;

public final class AltarBaseEffects {

    private AltarBaseEffects() {
    }

    public static void playSoundAtAltar(
            AltarBaseBlockEntity altar,
            SoundEvent sound,
            float volume,
            float pitch
    ) {
        if (altar.getLevel() == null) {
            return;
        }

        altar.getLevel().playSound(
                null,
                altar.getBlockPos().getX() + 0.5D,
                altar.getBlockPos().getY() + 0.8D,
                altar.getBlockPos().getZ() + 0.5D,
                sound,
                SoundSource.BLOCKS,
                volume,
                pitch
        );
    }

    public static void applyRandomSideEffects(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel
    ) {
        float chance = getSideEffectChance(altar.activeDangerLevel);

        if (serverLevel.random.nextFloat() > chance) {
            return;
        }

        AABB area = new AABB(altar.getBlockPos()).inflate(7.0D, 3.0D, 7.0D);
        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, area);

        for (ServerPlayer player : players) {
            applyRitualSideEffect(altar, player);
        }
    }

    private static float getSideEffectChance(int dangerLevel) {
        return switch (dangerLevel) {
            case 1 -> 0.08F;
            case 2 -> 0.14F;
            case 3 -> 0.20F;
            case 4 -> 0.28F;
            default -> 0.36F;
        };
    }

    private static void applyRitualSideEffect(
            AltarBaseBlockEntity altar,
            ServerPlayer player
    ) {
        if (altar.getLevel() == null) {
            return;
        }

        int duration = 40 + altar.activeDangerLevel * 20;
        int amplifier = Math.max(0, altar.activeDangerLevel / 2 - 1);
        int roll = altar.getLevel().random.nextInt(5);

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

    public static void applyDepletedExtraEffects(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel
    ) {
        ServerPlayer caster = altar.ritualCasterUUID == null
                ? null
                : serverLevel.getServer().getPlayerList().getPlayer(altar.ritualCasterUUID);

        if (caster != null && caster.level() == serverLevel) {
            caster.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0));
            caster.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));

            if (serverLevel.random.nextFloat() < 0.35F) {
                caster.hurt(caster.damageSources().magic(), 1.0F);
            }
        }

        AABB area = new AABB(altar.getBlockPos()).inflate(7.0D, 3.0D, 7.0D);
        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, area);

        for (ServerPlayer player : players) {
            if (caster != null && player.getUUID().equals(caster.getUUID())) {
                continue;
            }

            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
        }
    }

    public static void punishCasterForLeaving(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel
    ) {
        if (altar.ritualCasterUUID == null) {
            return;
        }

        ServerPlayer caster = serverLevel.getServer()
                .getPlayerList()
                .getPlayer(altar.ritualCasterUUID);

        if (caster == null || caster.level() != serverLevel) {
            return;
        }

        caster.displayClientMessage(
                Component.translatable("message.imprint.altar_base.caster_left"),
                true
        );

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(serverLevel);

        if (lightning != null) {
            lightning.moveTo(caster.getX(), caster.getY(), caster.getZ());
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

    private static void spawnFireAroundPlayer(ServerLevel serverLevel, BlockPos center) {
        int fireCount = 4 + serverLevel.random.nextInt(5);

        for (int i = 0; i < fireCount; i++) {
            int dx = serverLevel.random.nextInt(7) - 3;
            int dz = serverLevel.random.nextInt(7) - 3;

            BlockPos basePos = center.offset(dx, 0, dz);
            BlockPos firePos = serverLevel.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING,
                    basePos
            );

            if (serverLevel.isEmptyBlock(firePos)
                    && serverLevel.getBlockState(firePos.below()).isSolidRender(serverLevel, firePos.below())) {
                serverLevel.setBlock(firePos, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    public static void spawnRitualLightning(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel
    ) {
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(serverLevel);

        if (lightning == null) {
            return;
        }

        lightning.moveTo(
                altar.getBlockPos().getX() + 0.5D,
                altar.getBlockPos().getY(),
                altar.getBlockPos().getZ() + 0.5D
        );

        lightning.setVisualOnly(true);
        serverLevel.addFreshEntity(lightning);

        if (!altar.isDepletableKnowledgeLayerExhausted()) {
            return;
        }

        for (int i = 0; i < 6 + serverLevel.random.nextInt(6); i++) {
            int dx = serverLevel.random.nextInt(9) - 4;
            int dz = serverLevel.random.nextInt(9) - 4;

            BlockPos pos = altar.getBlockPos().offset(dx, 0, dz);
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

    public static void playDepletionSound(AltarBaseBlockEntity altar, BlockPos pos) {
        if (altar.getLevel() == null) {
            return;
        }

        altar.getLevel().playSound(
                null,
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.BLOCKS,
                0.8F,
                0.45F
        );

        altar.getLevel().playSound(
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

    public static void spawnDepletionParticles(AltarBaseBlockEntity altar, BlockPos pos) {
        if (!(altar.getLevel() instanceof ServerLevel serverLevel)) {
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

    public static void spawnFormationCrystalParticles(AltarBaseBlockEntity altar) {
        if (!(altar.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.65F, 0.2F, 1.0F),
                1.0F
        );

        serverLevel.sendParticles(
                dust,
                altar.getBlockPos().getX() + 0.5D,
                altar.getBlockPos().getY() + 0.72D,
                altar.getBlockPos().getZ() + 0.5D,
                18,
                0.18D,
                0.12D,
                0.18D,
                0.015D
        );
    }

    public static void spawnCrystalShatterParticles(AltarBaseBlockEntity altar) {
        if (!(altar.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f(0.55F, 0.05F, 0.9F),
                1.15F
        );

        serverLevel.sendParticles(
                dust,
                altar.getBlockPos().getX() + 0.5D,
                altar.getBlockPos().getY() + 0.82D,
                altar.getBlockPos().getZ() + 0.5D,
                32,
                0.26D,
                0.20D,
                0.26D,
                0.025D
        );
    }

    public static void spawnFormedIndicatorParticles(AltarBaseBlockEntity altar) {
        if (!(altar.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        DustParticleOptions redDust = new DustParticleOptions(
                new Vector3f(1.0F, 0.05F, 0.05F),
                0.85F
        );

        serverLevel.sendParticles(
                redDust,
                altar.getBlockPos().getX() + 0.5D,
                altar.getBlockPos().getY() + 1.25D,
                altar.getBlockPos().getZ() + 0.5D,
                2,
                0.22D,
                0.10D,
                0.22D,
                0.002D
        );
    }

    public static void spawnProcessingParticles(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel
    ) {
        spawnKnowledgeStoneRunes(altar, serverLevel);
        spawnLargePurpleMistRing(altar, serverLevel);
    }

    private static void spawnKnowledgeStoneRunes(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel
    ) {
        List<BlockPos> stones = altar.getKnowledgeStonePositions();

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

    private static void spawnLargePurpleMistRing(
            AltarBaseBlockEntity altar,
            ServerLevel serverLevel
    ) {
        long gameTime = serverLevel.getGameTime();

        double centerX = altar.getBlockPos().getX() + 0.5D;
        double centerY = altar.getBlockPos().getY() + 0.82D;
        double centerZ = altar.getBlockPos().getZ() + 0.5D;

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
}
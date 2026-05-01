package org.kdvcs.imprint.blockentity.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Map;

public class MultiblockStructure {

    private final Map<BlockPos, Block> blocks;

    public MultiblockStructure(Map<BlockPos, Block> blocks) {
        this.blocks = blocks;
    }

    public Map<BlockPos, Block> blocks() {
        return blocks;
    }

    public MultiblockCheckResult check(Level level, BlockPos origin, Direction facing) {
        for (Map.Entry<BlockPos, Block> entry : blocks.entrySet()) {
            BlockPos offset = entry.getKey();
            Block expected = entry.getValue();

            BlockPos targetPos = origin.offset(rotateOffset(offset, facing));
            BlockState actualState = level.getBlockState(targetPos);
            Block actual = actualState.getBlock();

            if (!actualState.is(expected)) {
                return new MultiblockCheckResult(false, offset, expected, actual);
            }
        }

        return new MultiblockCheckResult(true, BlockPos.ZERO, Blocks.AIR, Blocks.AIR);
    }

    public BlockPos rotateOffset(BlockPos offset, Direction facing) {
        int x = offset.getX();
        int y = offset.getY();
        int z = offset.getZ();

        return switch (facing) {
            case NORTH -> new BlockPos(-x, y, -z);
            case SOUTH -> new BlockPos(x, y, z);
            case WEST -> new BlockPos(-z, y, x);
            case EAST -> new BlockPos(z, y, -x);
            default -> offset;
        };
    }

    public AABB createRenderBoundingBox(BlockPos origin) {
        if (blocks.isEmpty()) {
            return new AABB(origin);
        }

        int minX = 0;
        int minY = 0;
        int minZ = 0;
        int maxX = 0;
        int maxY = 0;
        int maxZ = 0;

        for (BlockPos offset : blocks.keySet()) {
            minX = Math.min(minX, offset.getX());
            minY = Math.min(minY, offset.getY());
            minZ = Math.min(minZ, offset.getZ());

            maxX = Math.max(maxX, offset.getX());
            maxY = Math.max(maxY, offset.getY());
            maxZ = Math.max(maxZ, offset.getZ());
        }

        return new AABB(
                origin.offset(minX - 1, minY - 1, minZ - 1),
                origin.offset(maxX + 2, maxY + 2, maxZ + 2)
        );
    }
}
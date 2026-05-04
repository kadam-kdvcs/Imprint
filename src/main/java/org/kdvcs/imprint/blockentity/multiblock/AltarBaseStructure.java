package org.kdvcs.imprint.blockentity.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.kdvcs.imprint.blockentity.base.MultiblockCheckResult;
import org.kdvcs.imprint.blockentity.base.MultiblockStructure;
import org.kdvcs.imprint.init.ModBlocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AltarBaseStructure {

    private static final boolean CHECK_SLAB_TYPE = true;
    private static final SlabType EXPECTED_SLAB_TYPE = SlabType.BOTTOM;
    private static final char N = 'N';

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

    private AltarBaseStructure() {
    }

    public static MultiblockCheckResult check(Level level, BlockPos controllerPos) {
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
            MultiblockCheckResult result = checkWithFacing(level, controllerPos, structureFacing);

            if (result.valid()) {
                return result;
            }
        }

        return new MultiblockCheckResult(false, BlockPos.ZERO, null, null);
    }

    private static MultiblockCheckResult checkWithFacing(
            Level level,
            BlockPos controllerPos,
            Direction structureFacing
    ) {
        Map<BlockPos, Character> expected = buildStructureCharMap();

        for (Map.Entry<BlockPos, Character> entry : expected.entrySet()) {
            BlockPos templateOffset = entry.getKey();
            char symbol = entry.getValue();

            if (symbol == N) {
                continue;
            }

            BlockPos rotatedOffset = rotateOffset(templateOffset, structureFacing);
            BlockPos targetPos = controllerPos.offset(rotatedOffset);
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

    public static List<BlockPos> getKnowledgeStonePositions(Level level, BlockPos controllerPos) {
        List<BlockPos> result = new ArrayList<>();

        if (level == null) {
            return result;
        }

        for (Map.Entry<BlockPos, Character> entry : buildStructureCharMap().entrySet()) {
            if (entry.getValue() != 'D') {
                continue;
            }

            for (Direction facing : new Direction[]{Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.NORTH}) {
                BlockPos pos = controllerPos.offset(rotateOffset(entry.getKey(), facing));

                if (level.getBlockState(pos).is(knowledgeBlock())) {
                    result.add(pos);
                    break;
                }
            }
        }

        return result;
    }

    public static List<BlockPos> getDepletableKnowledgeStonePositions(Level level, BlockPos controllerPos) {
        List<BlockPos> result = new ArrayList<>();

        if (level == null) {
            return result;
        }

        for (Map.Entry<BlockPos, Character> entry : buildStructureCharMap().entrySet()) {
            if (entry.getValue() != 'D') {
                continue;
            }

            for (Direction facing : new Direction[]{Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.NORTH}) {
                BlockPos pos = controllerPos.offset(rotateOffset(entry.getKey(), facing));

                if (!level.getBlockState(pos).is(knowledgeBlock())) {
                    continue;
                }

                if (hasBookshelfAbove(level, pos)) {
                    continue;
                }

                result.add(pos);
                break;
            }
        }

        return result;
    }

    private static boolean hasBookshelfAbove(Level level, BlockPos pos) {
        return level.getBlockState(pos.above()).is(ModBlocks.AWAKENING_BOOKSHELF.get());
    }

    private static boolean matches(char symbol, BlockState actualState) {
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

    private static boolean matchesSlab(BlockState actualState) {
        if (!actualState.is(Blocks.DEEPSLATE_BRICK_SLAB)) {
            return false;
        }

        if (CHECK_SLAB_TYPE && actualState.hasProperty(SlabBlock.TYPE)) {
            return actualState.getValue(SlabBlock.TYPE) == EXPECTED_SLAB_TYPE;
        }

        return true;
    }

    public static BlockPos rotateOffset(BlockPos offset, Direction facing) {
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

    private static Block knowledgeBlock() {
        return ModBlocks.EXPERIENCE_VENT.get();
    }
}
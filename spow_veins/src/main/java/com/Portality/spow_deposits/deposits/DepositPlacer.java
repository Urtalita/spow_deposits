package com.Portality.spow_deposits.deposits;

import com.Portality.spow_deposits.ShapeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.event.TickEvent;
import net.minecraft.world.level.*;

import javax.annotation.Nullable;

public class DepositPlacer {
    static BlockPos findSpaceForDeposit(Level level) {
        Player player = SpawnDepositHandler.player;
        BlockPos center = SpawnDepositHandler.center;
        ShapeTypes shape = SpawnDepositHandler.shape;
        int size = SpawnDepositHandler.size;

        int requiredHeight;
        switch (shape) {
            case CONE:
                requiredHeight = size;
                break;
            case INVERTED_CONE:
                requiredHeight = size;
                break;
            case CYLYNDER:
                requiredHeight = size * 2;
                break;
            case SHERE:
            case CUBE:
            default:
                requiredHeight = size * 2 + 1;
                break;
        }

        int bestX = 0;
        int bestZ = 0;

        int bestStartY = -64;
        int bestEndY = -64;
        int bestLength = 0;

        int currentStartY = -64;
        int currentLength = 0;
        boolean inSolidSequence = false;

        for(int x = -10; x <= 10; x++){
            for(int z = -10; z <= 10; z++){
                for (int y = -64; y <= 320; y++) {
                    BlockPos pos = new BlockPos(center.getX() + x, y, center.getZ() + z);

                        BlockState blockState;
                        blockState = level.getBlockState(pos);

                        boolean isSolidForDeposit = isSolidForDeposit(blockState);

                        if (isSolidForDeposit) {
                            if (!inSolidSequence) {
                                currentStartY = y;
                                currentLength = 0;
                                inSolidSequence = true;
                            }
                            currentLength++;
                        } else {
                            if (inSolidSequence) {
                                // Конец последовательности
                                if (currentLength > bestLength) {
                                    bestLength = currentLength;
                                    bestStartY = currentStartY;
                                    bestEndY = y - 1;

                                    bestX = x;
                                    bestZ = z;
                                }
                                inSolidSequence = false;
                            }
                    }
                }
            }
        }

        if (inSolidSequence && currentLength > bestLength) {
            bestLength = currentLength;
            bestStartY = currentStartY;
            bestEndY = 319;
        }

        if (bestLength < requiredHeight) {
            if(player != null){
                player.sendSystemMessage(Component.literal("failed to find solid y, found: " + bestLength + " of " + requiredHeight).withStyle(ChatFormatting.RED));
            }
            SpawnDepositHandler.isActive = true;
            SpawnDepositHandler.undoMode = true;
            return center;
        }

        int depositCenterY;

        switch (shape) {
            case CONE:
                depositCenterY = bestStartY;
                break;

            case INVERTED_CONE:
                depositCenterY = bestEndY;
                break;

            case CYLYNDER:
                depositCenterY = bestStartY + (bestLength / 2);
                break;

            case SHERE:
            case CUBE:
            default:
                depositCenterY = bestStartY + (bestLength / 2);

                int sphereTop = depositCenterY + size;
                int sphereBottom = depositCenterY - size;

                if (sphereTop > bestEndY || sphereBottom < bestStartY) {
                    if (sphereTop > bestEndY) {
                        depositCenterY = bestEndY - size;
                    }
                    if (sphereBottom < bestStartY) {
                        depositCenterY = bestStartY + size;
                    }
                }
                break;
        }

        if(player != null){
            player.sendSystemMessage(Component.literal(
                    "Generating on Y=" + depositCenterY).withStyle(ChatFormatting.GREEN));
        }

        return new BlockPos(center.getX() + bestX, depositCenterY, center.getZ() + bestZ);
    }

    private static boolean isSolidForDeposit(BlockState blockState) {
        if (blockState.isAir()) {
            return false;
        }

        if (!blockState.getFluidState().isEmpty()) {
            return false;
        }

        Block block = blockState.getBlock();
        if (block == Blocks.GRASS ||
                block == Blocks.TALL_GRASS ||
                block == Blocks.FERN ||
                block == Blocks.LARGE_FERN ||
                block == Blocks.DEAD_BUSH ||
                block == Blocks.VINE ||
                block == Blocks.SNOW ||
                block == Blocks.WATER) {
            return false;
        }

        return true;
    }
}

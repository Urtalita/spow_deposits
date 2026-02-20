package com.Portality.spow_deposits.deposits;

import com.Portality.spow_deposits.OreTypes;
import com.Portality.spow_deposits.Spow_deposits;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.common.Tags;

import java.util.Optional;

public class DepositVeinStructure extends Structure {
    public static final Codec<DepositVeinStructure> CODEC = simpleCodec(DepositVeinStructure::new);

    public DepositVeinStructure(StructureSettings p_226558_) {
        super(p_226558_);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int centerX = chunkPos.getMiddleBlockX();
        int centerZ = chunkPos.getMiddleBlockZ();

        // 1. Получаем "виртуальную" колонку блоков для центральной точки
        // Это позволяет проверять блоки до того, как чанк будет реально создан

        int requiredHeight = 40 * 2 + 1; // Твой size * 2 + 1
        int minBuildHeight = context.heightAccessor().getMinBuildHeight();
        int maxBuildHeight = context.heightAccessor().getMaxBuildHeight();

        int bestStartY = minBuildHeight;
        int bestLength = 0;
        int currentStartY = minBuildHeight;
        int currentLength = 0;
        boolean inSolid = false;

        int bestX = 0;
        int bestZ = 0;

        for(int z = -5; z <= 5; z++){
            for(int x = -5; x <= 5; x++){
                NoiseColumn column = context.chunkGenerator().getBaseColumn(
                        centerX + x, centerZ + z, context.heightAccessor(), context.randomState()
                );
                for (int y = minBuildHeight; y < maxBuildHeight; y++) {
                    BlockState state = column.getBlock(y);

                    if (isSolidForWorldGen(state)) {
                        if (!inSolid) {
                            currentStartY = y;
                            currentLength = 0;
                            inSolid = true;
                        }
                        currentLength++;
                    } else {
                        if (inSolid) {
                            if (currentLength > bestLength) {
                                bestLength = currentLength;
                                bestStartY = currentStartY;

                                bestX = x;
                                bestZ = z;
                            }
                            inSolid = false;
                        }
                    }
                }
            }
        }

        if (bestLength < requiredHeight) {
            return Optional.empty();
        }

        int finalY = bestStartY + (bestLength / 2);

        BlockPos finalCenter = new BlockPos(centerX + bestX, finalY, centerZ + bestZ);

        OreTypes type = chooseOreType();

        int size = (int) (40 * type.sizeMultiplayer);
        OreTypes finalType = type;
        return Optional.of(new GenerationStub(finalCenter, builder -> {
            BoundingBox box = new BoundingBox(
                    finalCenter.getX() - size, finalCenter.getY() - size, finalCenter.getZ() - size,
                    finalCenter.getX() + size, finalCenter.getY() + size, finalCenter.getZ() + size
            );

            builder.addPiece(new DepositPiece(0, box, finalCenter, finalType));
        }));
    }

    public OreTypes chooseOreType() {
        int totalChance = OreTypes.getSum();
        if (totalChance <= 0) {
            return OreTypes.IRON;
        }

        int random = RandomSource.create().nextInt(totalChance);
        int cumulative = 0;

        for (OreTypes type : OreTypes.values()) {
            if(type.chance == 0){continue;}
            cumulative += type.chance;
            if (random < cumulative) {
                return type;
            }
        }

        return OreTypes.IRON;
    }

    private static boolean isSolidForWorldGen(BlockState state) {
        return !state.isAir()
                && state.getFluidState().isEmpty()
                && !state.is(Blocks.WATER)
                && !state.is(Blocks.LAVA);
    }

    @Override
    public StructureType<?> type() {
        return Spow_deposits.DEPOSIT_STRUCTURE_TYPE.get();
    }
}

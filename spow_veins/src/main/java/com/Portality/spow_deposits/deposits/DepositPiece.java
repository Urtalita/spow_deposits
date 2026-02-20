package com.Portality.spow_deposits.deposits;

import com.Portality.spow_deposits.OreTypes;
import com.Portality.spow_deposits.Spow_deposits;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class DepositPiece extends StructurePiece {
    private final BlockPos center;
    public final OreTypes oreTypes;

    public DepositPiece(int genDepth, BoundingBox box, BlockPos center, OreTypes type) {
        super(Spow_deposits.DEPOSIT_PIECE.get(), genDepth, box);
        this.center = center;
        this.oreTypes = type;
    }

    // Конструктор для загрузки из NBT (исправляет твою ошибку)
    public DepositPiece(StructurePieceSerializationContext context, CompoundTag nbt) {
        super(Spow_deposits.DEPOSIT_PIECE.get(), nbt);
        this.center = new BlockPos(nbt.getInt("CX"), nbt.getInt("CY"), nbt.getInt("CZ"));

        OreTypes type1;
        type1 = OreTypes.IRON;
        String name = nbt.getString("type");
        for(OreTypes oreType : OreTypes.values()){
            if(oreType.name.equals(name)){
                type1 = oreType;
            }
        }
        oreTypes = type1;
    }


    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext structurePieceSerializationContext, CompoundTag nbt) {
        nbt.putInt("CX", center.getX());
        nbt.putInt("CY", center.getY());
        nbt.putInt("CZ", center.getZ());

        nbt.putString("type", oreTypes.name);
    }

    @Override
    public void postProcess(WorldGenLevel worldGenLevel, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource randomSource, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
        BlockPos chunkCenter = chunkPos.getMiddleBlockPosition(center.getY());
        if(center.getCenter().distanceTo(chunkCenter.getCenter()) > (40 - 8)){return;}

        long seed = worldGenLevel.getSeed() ^ (center.asLong());
        RandomSource deterministicRandom = RandomSource.create(seed);

        if(oreTypes == OreTypes.LAVA){
            SpawnDepositHandler.placeLavaDeposit(worldGenLevel, center, boundingBox);
        }

        SpawnDepositHandler.place(worldGenLevel, center, boundingBox, deterministicRandom, oreTypes); //находит ближайшую подходящую позицию и генерирует месторождение
    }
}

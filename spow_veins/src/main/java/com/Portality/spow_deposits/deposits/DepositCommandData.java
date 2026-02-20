package com.Portality.spow_deposits.deposits;

import com.Portality.spow_deposits.OreTypes;
import com.Portality.spow_deposits.ShapeTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class DepositCommandData extends SavedData {

    public static DepositCommandData load(CompoundTag tag) {
        DepositCommandData data = new DepositCommandData();

        int size = tag.getInt("size");
        int FBP = tag.getInt("size");
        int rate = tag.getInt("size");

        if(size == 0){size = 33;}
        if(FBP == 0){FBP = 50;}
        if(rate == 0){rate = 4;}

        SpawnDepositHandler.size = size;
        SpawnDepositHandler.FBPrecent = FBP;
        SpawnDepositHandler.rate = rate;

        if (tag.contains("type")) {
            int index = tag.getInt("type");

            if (index >= 0 && index < OreTypes.values().length) {
                SpawnDepositHandler.type = OreTypes.values()[index];
            }
        }

        if (tag.contains("shape")) {
            int index = tag.getInt("shape");

            if (index >= 0 && index < ShapeTypes.values().length) {
                SpawnDepositHandler.shape = ShapeTypes.values()[index];
            }
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag) {
        compoundTag.putInt("size", SpawnDepositHandler.size);
        compoundTag.putInt("FBP", SpawnDepositHandler.FBPrecent);
        compoundTag.putInt("rate", SpawnDepositHandler.rate);

        compoundTag.putInt("type", SpawnDepositHandler.type.ordinal());
        compoundTag.putInt("shape", SpawnDepositHandler.shape.ordinal());
        return compoundTag;
    }

    public static CompoundTag saveDeposit() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("size", SpawnDepositHandler.size);
        compoundTag.putInt("FBP", SpawnDepositHandler.FBPrecent);
        compoundTag.putInt("rate", SpawnDepositHandler.rate);

        compoundTag.putInt("type", SpawnDepositHandler.type.ordinal());
        compoundTag.putInt("shape", SpawnDepositHandler.shape.ordinal());
        return compoundTag;
    }

    public static DepositCommandData get(Level level) {
        if (level.isClientSide()) {
            throw new RuntimeException("Don't access this on the client!");
        }

        ServerLevel serverLevel = (ServerLevel) level;
        DimensionDataStorage storage = serverLevel.getDataStorage();

        return storage.computeIfAbsent(DepositCommandData::load, DepositCommandData::new, "spow_deposits_data");
    }
}

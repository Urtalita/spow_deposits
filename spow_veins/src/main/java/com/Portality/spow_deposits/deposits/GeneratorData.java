package com.Portality.spow_deposits.deposits;

import net.minecraft.core.BlockPos;

public class GeneratorData {
    public BlockPos pos;
    public int radius;

    public GeneratorData(BlockPos pos, int radius){
        this.pos = pos;
        this.radius = radius;
    }
}

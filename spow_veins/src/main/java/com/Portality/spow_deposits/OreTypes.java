package com.Portality.spow_deposits;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;

public enum OreTypes {
    IRON(Blocks.IRON_ORE, Blocks.RAW_IRON_BLOCK, "iron", 1.1f, 1.2f, 30),
    COAL(Blocks.DEEPSLATE_COAL_ORE, Blocks.COAL_BLOCK, "coal", 1.3f, 1.5f, 30),
    COPPER(Blocks.COPPER_ORE, Blocks.RAW_COPPER_BLOCK, "copper", 1.2f, 1.4f, 30),
    GOLD(Blocks.GOLD_ORE, Blocks.RAW_GOLD_BLOCK, "gold", 0.8f, 1, 20),
    NETHERITE(Blocks.NETHERRACK, Blocks.ANCIENT_DEBRIS, "netherite", 0.5f, 1, 5),
    DIAMOND(Blocks.PRISMARINE, Blocks.DIAMOND_ORE, "diamond", 0.6f, 1, 10),
    EMERALD(Blocks.SLIME_BLOCK, Blocks.EMERALD_ORE, "emerald", 0.6f, 1, 10),
    REDSTONE(Blocks.REDSTONE_ORE, Blocks.REDSTONE_BLOCK, "redstone", 0.8f, 1.2f, 20),
    LAPIS(Blocks.LAPIS_ORE, Blocks.LAPIS_BLOCK, "lapis", 0.8f, 0.8f, 15),
    LAVA(Blocks.MAGMA_BLOCK, Blocks.LAVA, "lava", 1.2f, 2f, 20),

    //modded

    ZINK("create:zinc_ore", "create:raw_zinc_block", "zink", 0.7f, 1.4f, 20),
    OSMIUM("mekanism:osmium_ore", "mekanism:block_raw_osmium", "osmium", 0.7f, 1.4f, 12),
    URANIUM("mekanism:uranium_ore", "mekanism:block_raw_uranium", "uranium", 1.1f, 1.6f, 8),
    TIN("mekanism:tin_ore", "mekanism:block_raw_tin", "tin", 0.9f, 1.1f, 14),
    LEAD("mekanism:deepslate_lead_ore", "mekanism:block_raw_lead", "lead", 0.8f, 0.8f, 14),

    ;

    public Block baseBlock;
    public Block fullBlock;
    public String name;
    public float sizeMultiplayer = 1;
    public float dencityMultiplayer = 1;
    public int chance;

    OreTypes(Block baseBlock, Block fullBlock, String name, float sizeMultiplayer, float dencityMultiplayer, int chance){
        this.baseBlock = baseBlock;
        this.fullBlock = fullBlock;
        this.name = name;
        this.sizeMultiplayer = sizeMultiplayer;
        this.dencityMultiplayer = dencityMultiplayer;
        this.chance = chance;
    }

    OreTypes(String baseBlock, String fullBlock, String name, float sizeMultiplayer, float dencityMultiplayer, int chance){
        this.name = name;
        this.sizeMultiplayer = sizeMultiplayer;
        this.dencityMultiplayer = dencityMultiplayer;
        this.chance = 0;

        Block block1 = BuiltInRegistries.BLOCK.get(new ResourceLocation(baseBlock));
        Block block2 = BuiltInRegistries.BLOCK.get(new ResourceLocation(fullBlock));

        if(block1 != Blocks.AIR && block1 != null){
            if(block2 != Blocks.AIR && block2 != null){
                this.chance = chance;

                this.baseBlock = block1;
                this.fullBlock = block2;
            }
        }
    }

    public static int getSum(){
        int sum = 0;
        for(OreTypes type : OreTypes.values()){
            sum += type.chance;
        }
        return sum;
    }
}

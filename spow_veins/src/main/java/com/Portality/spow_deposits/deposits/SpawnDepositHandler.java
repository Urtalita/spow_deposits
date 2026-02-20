package com.Portality.spow_deposits.deposits;

import com.Portality.spow_deposits.OreTypes;
import com.Portality.spow_deposits.ShapeTypes;
import com.Portality.spow_deposits.locator.DepositStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.event.TickEvent;
import net.minecraft.world.level.block.Block;
import org.apache.commons.lang3.tuple.Pair;

import java.util.*;
import java.util.ArrayList;

import static com.Portality.spow_deposits.deposits.DepositPlacer.findSpaceForDeposit;

public class SpawnDepositHandler {
    public static boolean isActive = false;
    public static boolean undoMode = false;
    public static ServerPlayer player = null;
    public static RandomSource source = RandomSource.create();
    public static OreTypes type = OreTypes.IRON;
    public static ShapeTypes shape = ShapeTypes.SHERE;

    public static int rate = 1;
    public static int size = 33;
    public static int FBPrecent = 30;
    public static int value = 0;
    public static int firstSize = 0;

    public static BlockPos center;

    static ArrayDeque<Pair<BlockPos, Block>> toPlace = new ArrayDeque<>();
    static ArrayDeque<Pair<BlockPos, Block>> toReplace = new ArrayDeque<>();


    public static void onTick(TickEvent.ServerTickEvent event) {
        if (!isActive) { return; }
        if (player == null) { return; }
        center = player.getOnPos();

        if(undoMode){
            onUndoTick(event);
            return;
        }

        if (value == 0) { return; }

        if (toPlace.isEmpty()) {
            generateDeposit(event.getServer().overworld());

            if (toPlace.isEmpty()) {
                isActive = false;
                return;
            }
        }

        if (!toPlace.isEmpty()) {
            for(int i = 0; i < rate; i++){
                Pair<BlockPos, Block> pair = toPlace.pollFirst();
                if (pair != null) {
                    Level level = event.getServer().overworld();
                    BlockPos pos = pair.getLeft();
                    BlockState pastState = level.getBlockState(pos);

                    if(!pastState.isAir() && !pastState.liquid()){

                    }

                    BlockState block = pair.getRight().defaultBlockState();

                    toReplace.add(Pair.of(pos, pastState.getBlock()));

                    level.setBlock(pos, block, 3);
                }
                if(toPlace.isEmpty()){
                    DepositStorage.addDeposit();
                    isActive = false;
                    undoMode = false;
                    return;
                }
            }
            float presentsDone = ((float) toPlace.size()) / ((float) firstSize) * 100;
            int presentsRounded = 100 - (int) presentsDone;
            player.sendSystemMessage(Component.literal("generating: " + presentsRounded + "%").withStyle(ChatFormatting.AQUA), true);
        }
    }

    public static void place(WorldGenLevel level, BlockPos p, BoundingBox box, RandomSource determentRandom, OreTypes type) {
        int value = (int) (6000 * Math.pow(type.sizeMultiplayer, 3) * type.dencityMultiplayer);
        int size = (int) (40 * type.sizeMultiplayer);
        ArrayDeque<Pair<BlockPos, Block>> toPlace = new ArrayDeque<>();

        int FBPrecent = 50;

        BlockPos center = p;
        List<List<BlockPos>> spheres = new ArrayList<>();

        for(int i = 1; i <= size; i++){
            List<BlockPos> curSphere = ShapeTypes.generateForWorldGen(box).apply(new GeneratorData(center, i));
            spheres.add(curSphere);
        }

        int valuePerSphere = value / spheres.size();

        for(int i = 0; i < spheres.size(); i++){
            toPlace.addAll(generateOresForWorldGen(spheres.get(i), valuePerSphere, FBPrecent * (spheres.size() / (i + 1)), determentRandom, type));
        }

        if (!toPlace.isEmpty()) {
            for(int i = 0; i < toPlace.size(); i++){
                Pair<BlockPos, Block> pair = toPlace.pollFirst();
                if (pair != null) {
                    BlockPos pos = pair.getLeft();

                    if(box.isInside(pos)){
                        BlockState block = pair.getRight().defaultBlockState();
                        level.setBlock(pos, block, 2);
                    }
                }
            }
        }
    }

    public static void placeLavaDeposit(WorldGenLevel level, BlockPos p, BoundingBox box) {
        int size = (int) (40 * OreTypes.LAVA.sizeMultiplayer);
        ArrayDeque<Pair<BlockPos, Block>> toPlace = new ArrayDeque<>();
        BlockPos center = p;

        ArrayList<BlockPos> sphere = ShapeTypes.generateFilledSphereForWorldGenOptimized(box).apply(new GeneratorData(center, size - 10));
        List<BlockPos> biggerSphere = ShapeTypes.generateForWorldGen(box).apply(new GeneratorData(center, size - 9));

        for(BlockPos pos : sphere){
            toPlace.add(Pair.of(pos, OreTypes.LAVA.fullBlock));
        }
        for(BlockPos pos : biggerSphere){
            toPlace.add(Pair.of(pos, OreTypes.LAVA.baseBlock));
        }

        if (!toPlace.isEmpty()) {
            for(Pair<BlockPos, Block> pair : toPlace){
                if (pair != null) {
                    BlockPos pos = pair.getLeft();

                    if(box.isInside(pos)){
                        BlockState block = pair.getRight().defaultBlockState();
                        level.setBlock(pos, block, 2);
                    }
                }
            }
        }
    }

    public static void onUndoTick(TickEvent.ServerTickEvent event) {
        if (!toReplace.isEmpty()) {
            for(int i = 0; i < rate; i++){
                Pair<BlockPos, Block> pair = toReplace.pollFirst();
                if (pair != null) {
                    Level level = event.getServer().overworld();
                    BlockPos pos = pair.getLeft();
                    BlockState block = pair.getRight().defaultBlockState();

                    level.setBlock(pos, block, 3);
                }
                if(toReplace.isEmpty()){
                    isActive = false;
                    undoMode = false;
                    return;
                }
            }
            float presentsDone = ((float) toReplace.size()) / ((float) firstSize) * 100;
            int presentsRounded = 100 - (int) presentsDone;
            player.sendSystemMessage(Component.literal("undoing: " + presentsRounded + "%").withStyle(ChatFormatting.AQUA), true);
        } else {
            isActive = false;
            undoMode = false;
            return;
        }
    }

    static void generateDeposit(Level level){
        toReplace = new ArrayDeque<>();
        center = findSpaceForDeposit(level);

        List<List<BlockPos>> spheres = new ArrayList<>();
        Set<BlockPos> occupiedPositions = new HashSet<>();

        for(int i = 1; i <= size; i++){
            List<BlockPos> curSphere = shape.func.apply(new GeneratorData(center, i));
            curSphere.removeAll(occupiedPositions);
            spheres.add(curSphere);
            occupiedPositions.addAll(curSphere);
        }

        int valuePerSphere = value / spheres.size();

        for(int i = 0; i < spheres.size(); i++){
            generateOresForSphere(spheres.get(i), valuePerSphere, FBPrecent * (spheres.size() / (i + 1)));
        }

        firstSize = toPlace.size();
    }

    private static void generateOresForSphere(List<BlockPos> sphere, int value, int fullBlocksPercent) {
        // Проверка на пустую сферу
        if (sphere.isEmpty()) {
            return;
        }

        // Стоимость блоков
        int ironOreValue = 1;
        int rawIronBlockValue = 9;

        // Рассчитываем распределение стоимости
        int fullBlocksValue = value * fullBlocksPercent / 100;
        int regularOresValue = value - fullBlocksValue;

        // Количество блоков каждого типа
        int fullBlocksCount = fullBlocksValue / rawIronBlockValue;
        int regularOresCount = regularOresValue / ironOreValue;

        // Проверяем, чтобы не превысить размер сферы
        int totalBlocks = fullBlocksCount + regularOresCount;
        if (totalBlocks > sphere.size()) {
            // Уменьшаем пропорционально
            double ratio = (double) sphere.size() / totalBlocks;
            fullBlocksCount = (int) (fullBlocksCount * ratio);
            regularOresCount = (int) (regularOresCount * ratio);
            totalBlocks = fullBlocksCount + regularOresCount;

            // Дополнительная корректировка
            while (totalBlocks > sphere.size() && (fullBlocksCount > 0 || regularOresCount > 0)) {
                if (fullBlocksCount > 0) {
                    fullBlocksCount--;
                } else {
                    regularOresCount--;
                }
                totalBlocks = fullBlocksCount + regularOresCount;
            }
        }

        // Перемешиваем позиции для случайного распределения
        List<BlockPos> shuffledSphere = new ArrayList<>(sphere);
        Collections.shuffle(shuffledSphere, new Random(source.nextLong()));

        // Добавляем полные блоки
        for (int i = 0; i < fullBlocksCount && i < shuffledSphere.size(); i++) {
            if(i >= 0){
                toPlace.add(Pair.of(shuffledSphere.get(i), type.fullBlock));
            }
        }

        // Добавляем обычную руду
        for (int i = fullBlocksCount; i < (fullBlocksCount + regularOresCount) && i < shuffledSphere.size(); i++) {
            if(i >= 0){
                toPlace.add(Pair.of(shuffledSphere.get(i), type.baseBlock));
            }
        }
    }

    private static ArrayDeque<Pair<BlockPos, Block>> generateOresForWorldGen(List<BlockPos> sphere, int value, int fullBlocksPercent, RandomSource determent, OreTypes type) {
        ArrayDeque<Pair<BlockPos, Block>> toPlace = new ArrayDeque<>();
        // Проверка на пустую сферу
        if (sphere.isEmpty()) {
            return toPlace;
        }

        // Стоимость блоков
        int ironOreValue = 1;
        int rawIronBlockValue = 9;

        // Рассчитываем распределение стоимости
        int fullBlocksValue = value * fullBlocksPercent / 100;
        int regularOresValue = value - fullBlocksValue;

        // Количество блоков каждого типа
        int fullBlocksCount = fullBlocksValue / rawIronBlockValue;
        int regularOresCount = regularOresValue / ironOreValue;

        // Проверяем, чтобы не превысить размер сферы
        int totalBlocks = fullBlocksCount + regularOresCount;
        if (totalBlocks > sphere.size()) {
            // Уменьшаем пропорционально
            double ratio = (double) sphere.size() / totalBlocks;
            fullBlocksCount = (int) (fullBlocksCount * ratio);
            regularOresCount = (int) (regularOresCount * ratio);
            totalBlocks = fullBlocksCount + regularOresCount;

            // Дополнительная корректировка
            while (totalBlocks > sphere.size() && (fullBlocksCount > 0 || regularOresCount > 0)) {
                if (fullBlocksCount > 0) {
                    fullBlocksCount--;
                } else {
                    regularOresCount--;
                }
                totalBlocks = fullBlocksCount + regularOresCount;
            }
        }

        // Перемешиваем позиции для случайного распределения
        List<BlockPos> shuffledSphere = new ArrayList<>(sphere);
        Collections.shuffle(shuffledSphere, new Random(determent.nextLong()));

        // Добавляем полные блоки
        for (int i = 0; i < fullBlocksCount && i < shuffledSphere.size(); i++) {
            if(i >= 0){
                toPlace.add(Pair.of(shuffledSphere.get(i), type.fullBlock));
            }
        }

        // Добавляем обычную руду
        for (int i = fullBlocksCount; i < (fullBlocksCount + regularOresCount) && i < shuffledSphere.size(); i++) {
            if(i >= 0){
                toPlace.add(Pair.of(shuffledSphere.get(i), type.baseBlock));
            }
        }

        return toPlace;
    }
}

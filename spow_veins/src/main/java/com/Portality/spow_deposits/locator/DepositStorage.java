package com.Portality.spow_deposits.locator;

import com.Portality.spow_deposits.OreTypes;
import com.Portality.spow_deposits.Spow_deposits;
import com.Portality.spow_deposits.deposits.DepositCommandData;
import com.Portality.spow_deposits.deposits.DepositPiece;
import com.Portality.spow_deposits.deposits.SpawnDepositHandler;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.TickEvent;

import java.util.*;

public class DepositStorage {
    private static Map<BlockPos,CompoundTag> deposits = new HashMap<>();

    public static void addDeposit(){
        CompoundTag saved = DepositCommandData.saveDeposit();
        BlockPos center = SpawnDepositHandler.center;

        deposits.put(center, saved);
    }

    public static void removeDeposit(){
        BlockPos center = SpawnDepositHandler.center;

        deposits.remove(center);
    }

    public static void playerIndication(TickEvent.ServerTickEvent event) {
        ServerLevel level = event.getServer().overworld();
        // Лучше получить структуру один раз вне цикла игроков
        ResourceLocation location = new ResourceLocation(Spow_deposits.MODID, "deposit");
        Registry<Structure> structureRegistry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure deposit = structureRegistry.get(location);

        if (deposit == null) return;

        for (ServerPlayer player : level.players()) {
            BlockPos playerPos = player.blockPosition();
            ChunkPos chunkPos = new ChunkPos(playerPos);

            OreTypes type = getDepositInChunk(chunkPos, level, deposit);
            if(type != null){
                Component component = Component.literal("There is a " + type.name + " deposit nearby").withStyle(ChatFormatting.AQUA);
                player.displayClientMessage(component, true);
            }
        }
    }

    public static OreTypes getDepositInChunk(ChunkPos chunkPos, ServerLevel level, Structure deposit){
        ChunkAccess chunk = level.getChunk(chunkPos.x, chunkPos.z);
        Map<Structure, LongSet> references = chunk.getAllReferences();

        // Ищем в ссылках нашу структуру
        if (references.containsKey(deposit)) {
            // 2. Если ссылка есть, значит структура физически присутствует в этом чанке.
            // Теперь нам нужно получить сам объект StructureStart.
            // Используем StructureManager, чтобы "достать" полные данные по ссылке.
            StructureStart start = level.structureManager().getStructureAt(chunkPos.getMiddleBlockPosition(0), deposit);

            // Если обычный getStructureAt не находит из-за Y, используем обходной путь:
            if (start == null || !start.isValid()) {
                // Берем первую попавшуюся координату начала структуры из LongSet
                long firstChunkLong = references.get(deposit).iterator().nextLong();
                ChunkPos startChunkPos = new ChunkPos(firstChunkLong);
                start = level.structureManager().getStartForStructure(SectionPos.of(startChunkPos, 0), deposit, chunk);
            }

            if (start != null && start.isValid()) {
                DepositPiece foundPiece = null;
                for (StructurePiece piece : start.getPieces()) {
                    if (piece instanceof DepositPiece dPiece) {
                        foundPiece = dPiece;
                        break;
                    }
                }

                if (foundPiece != null) {
                    return foundPiece.oreTypes;
                }
            }
        }
        return null;
    }

    public static Pair<ChunkPos, OreTypes> getDepositStructureInChunk(ChunkPos chunkPos, ServerLevel level, Structure deposit){
        ChunkAccess chunk = level.getChunk(chunkPos.x, chunkPos.z);
        Map<Structure, LongSet> references = chunk.getAllReferences();

        // Ищем в ссылках нашу структуру
        if (references.containsKey(deposit)) {
            // 2. Если ссылка есть, значит структура физически присутствует в этом чанке.
            // Теперь нам нужно получить сам объект StructureStart.
            // Используем StructureManager, чтобы "достать" полные данные по ссылке.
            StructureStart start = level.structureManager().getStructureAt(chunkPos.getMiddleBlockPosition(0), deposit);

            // Если обычный getStructureAt не находит из-за Y, используем обходной путь:
            if (start == null || !start.isValid()) {
                // Берем первую попавшуюся координату начала структуры из LongSet
                long firstChunkLong = references.get(deposit).iterator().nextLong();
                ChunkPos startChunkPos = new ChunkPos(firstChunkLong);
                start = level.structureManager().getStartForStructure(SectionPos.of(startChunkPos, 0), deposit, chunk);
            }

            if (start != null && start.isValid()) {
                DepositPiece foundPiece = null;
                if (start.getPieces().get(0) instanceof DepositPiece dPiece) {
                    foundPiece = dPiece;
                }

                if (foundPiece != null) {
                    return Pair.of(start.getChunkPos(), foundPiece.oreTypes);
                }
            }
        }
        return null;
    }

    public static HashMap<ChunkPos, OreTypes> locate(ServerLevel level, BlockPos pos, int searchRadius) {
        HashMap<ChunkPos, OreTypes> found = new HashMap<>();
        ChunkPos playerChunk = new ChunkPos(pos);

        ResourceLocation location = new ResourceLocation(Spow_deposits.MODID, "deposit");
        Structure deposit = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(location);
        if (deposit == null) return found;

        StructureManager sm = level.structureManager();

        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int z = -searchRadius; z <= searchRadius; z++) {
                if (x * x + z * z <= searchRadius * searchRadius) {
                    ChunkPos currentChunkPos = new ChunkPos(playerChunk.x + x, playerChunk.z + z);

                    // 1. Получаем ссылку на структуру в текущем чанке
                    // getStructureAt вернет конкретный StructureStart, если структура занимает этот блок
                    StructureStart start = sm.getStructureAt(currentChunkPos.getMiddleBlockPosition(0), deposit);

                    // 2. Проверяем, что структура найдена и она валидна
                    if (start != null && start.isValid()) {

                        BoundingBox box = start.getBoundingBox();

                        int centerX = box.minX() + (box.getXSpan() / 2);
                        int centerZ = box.minZ() + (box.getZSpan() / 2);
                        int centerY = box.minY() + (box.getYSpan() / 2);

                        BlockPos centerPos = new BlockPos(centerX, centerY, centerZ);
                        ChunkPos origin = new ChunkPos(centerPos);

                        if (!found.containsKey(origin)) {
                            if (!start.getPieces().isEmpty() && start.getPieces().get(0) instanceof DepositPiece dPiece) {
                                found.put(origin, dPiece.oreTypes);
                            }
                        }
                    }
                }
            }
        }
        return found;
    }


}

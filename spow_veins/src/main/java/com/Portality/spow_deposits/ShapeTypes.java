package com.Portality.spow_deposits;

import com.Portality.spow_deposits.deposits.GeneratorData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.function.Function;

public enum ShapeTypes {
    SHERE(generateNotFilledSphereOptimized()),
    CUBE(generateCube()),
    CYLYNDER(generateСylinder()),
    CONE(generateConeOptimized()),
    INVERTED_CONE(generateInvertedCone())
    ;
    public Function<GeneratorData, ArrayList<BlockPos>> func;
    ShapeTypes(Function<GeneratorData, ArrayList<BlockPos>> function){
        func = function;
    }

    private static Function<GeneratorData, ArrayList<BlockPos>> generateNotFilledSphereOptimized() {
        return (data) -> {
            int radius = data.radius;
            BlockPos center = data.pos;

            ArrayList<BlockPos> sphere = new ArrayList<>();
            int radiusSquared = radius * radius;

            int[] squares = new int[radius + 1];
            for (int i = 0; i <= radius; i++) {
                squares[i] = i * i;
            }

            for (int dx = -radius; dx <= radius; dx++) {
                int dx2 = squares[Math.abs(dx)];
                int maxDy = (int) Math.sqrt(radiusSquared - dx2);

                for (int dy = -maxDy; dy <= maxDy; dy++) {
                    int dy2 = squares[Math.abs(dy)];
                    int maxDz = (int) Math.sqrt(radiusSquared - dx2 - dy2);

                    for (int dz = -maxDz; dz <= maxDz; dz++) {
                        sphere.add(center.offset(dx, dy, dz));
                    }
                }
            }
            return sphere;
        };
    }

    private static Function<GeneratorData, ArrayList<BlockPos>> generateCube() {
        return (data) -> {
            int radius = data.radius;
            BlockPos center = data.pos;

            ArrayList<BlockPos> sphere = new ArrayList<>();
            for(int x = -radius + 1; x < radius; x++){
                for(int y = -radius + 1; y < radius; y++){
                    for(int z = -radius + 1; z < radius; z++){
                        sphere.add(center.offset(x, y, z));
                    }
                }
            }
            return sphere;
        };
    }

    private static Function<GeneratorData, ArrayList<BlockPos>> generateСylinder() {
        return (data) -> {
            int radius = data.radius;
            BlockPos center = data.pos;

            ArrayList<BlockPos> sphere = new ArrayList<>();
            int radiusSquared = radius * radius;

            int[] squares = new int[radius + 1];
            for (int i = 0; i <= radius; i++) {
                squares[i] = i * i;
            }

            for (int dx = -radius; dx <= radius; dx++) {
                int dx2 = squares[Math.abs(dx)];

                for (int y = -radius + 1; y < radius; y++) {
                    int maxDz = (int) Math.sqrt(radiusSquared - dx2);

                    for (int dz = -maxDz; dz <= maxDz; dz++) {
                        sphere.add(center.offset(dx, y, dz));
                    }
                }
            }
            return sphere;
        };
    }

    private static Function<GeneratorData, ArrayList<BlockPos>> generateConeOptimized() {
        return (data) -> {
            int radius = data.radius;
            BlockPos center = data.pos;

            ArrayList<BlockPos> cone = new ArrayList<>();
            int height = radius;

            int[] radiusSquares = new int[height + 1];
            for (int y = 0; y <= height; y++) {
                int currentRadius = radius * (height - y) / height;
                radiusSquares[y] = currentRadius * currentRadius;
            }

            for (int y = 0; y < height; y++) {
                int maxD = (int) Math.sqrt(radiusSquares[y]);

                for (int dx = -maxD; dx <= maxD; dx++) {
                    int maxDz = (int) Math.sqrt(radiusSquares[y] - dx * dx);

                    for (int dz = -maxDz; dz <= maxDz; dz++) {
                        cone.add(center.offset(dx, -y, dz));
                    }
                }
            }

            cone.add(center.offset(0, -height, 0));

            return cone;
        };
    }

    private static Function<GeneratorData, ArrayList<BlockPos>> generateInvertedCone() {
        return (data) -> {
            int radius = data.radius;
            BlockPos center = data.pos;

            ArrayList<BlockPos> cone = new ArrayList<>();
            int height = radius;

            for (int y = 0; y < height; y++) {
                int currentRadius = radius * (height - y) / height;
                int radiusSquared = currentRadius * currentRadius;

                for (int dx = -currentRadius; dx <= currentRadius; dx++) {
                    for (int dz = -currentRadius; dz <= currentRadius; dz++) {
                        if (dx * dx + dz * dz <= radiusSquared) {
                            cone.add(center.offset(dx, y, dz));
                        }
                    }
                }
            }

            cone.add(center.offset(0, height, 0));

            return cone;
        };
    }

    public static Function<GeneratorData, ArrayList<BlockPos>> generateForWorldGen(BoundingBox box) {
        return (data) -> {
            int currentRadius = data.radius;
            BlockPos center = data.pos;
            ArrayList<BlockPos> layer = new ArrayList<>();

            // Определяем границы поиска в пределах текущего чанка
            int minX = Math.max(center.getX() - currentRadius, box.minX());
            int maxX = Math.min(center.getX() + currentRadius, box.maxX());
            int minY = Math.max(center.getY() - currentRadius, box.minY());
            int maxY = Math.min(center.getY() + currentRadius, box.maxY());
            int minZ = Math.max(center.getZ() - currentRadius, box.minZ());
            int maxZ = Math.min(center.getZ() + currentRadius, box.maxZ());

            for (int x = minX; x <= maxX; x++) {
                double dx = (x - center.getX());
                for (int z = minZ; z <= maxZ; z++) {
                    double dz = (z - center.getZ());
                    double distXZ2 = dx * dx + dz * dz;

                    // Быстрая проверка: если по XZ мы уже вне радиуса, пропускаем всю колонку Y
                    if (distXZ2 > (double) currentRadius * currentRadius) continue;

                    for (int y = minY; y <= maxY; y++) {
                        double dy = (y - center.getY());
                        double dist2 = distXZ2 + dy * dy;

                        // КЛЮЧЕВОЙ МОМЕНТ:
                        // Вычисляем точный радиус, в который попадает этот блок
                        int blockRadius = (int) Math.ceil(Math.sqrt(dist2));

                        // Если радиус блока в точности равен текущему слою — берем его
                        if (blockRadius == currentRadius) {
                            layer.add(new BlockPos(x, y, z));
                        }
                    }
                }
            }
            return layer;
        };
    }

    public static Function<GeneratorData, ArrayList<BlockPos>> generateFilledSphereForWorldGenOptimized(BoundingBox box) {
        return (data) -> {
            int currentRadius = data.radius;
            BlockPos center = data.pos;
            ArrayList<BlockPos> layer = new ArrayList<>();

            // Определяем границы поиска в пределах текущего чанка
            int minX = Math.max(center.getX() - currentRadius, box.minX());
            int maxX = Math.min(center.getX() + currentRadius, box.maxX());
            int minY = Math.max(center.getY() - currentRadius, box.minY());
            int maxY = Math.min(center.getY() + currentRadius, box.maxY());
            int minZ = Math.max(center.getZ() - currentRadius, box.minZ());
            int maxZ = Math.min(center.getZ() + currentRadius, box.maxZ());

            for (int x = minX; x <= maxX; x++) {
                double dx = (x - center.getX());
                for (int z = minZ; z <= maxZ; z++) {
                    double dz = (z - center.getZ());
                    double distXZ2 = dx * dx + dz * dz;

                    // Быстрая проверка: если по XZ мы уже вне радиуса, пропускаем всю колонку Y
                    if (distXZ2 > (double) currentRadius * currentRadius) continue;

                    for (int y = minY; y <= maxY; y++) {
                        double dy = (y - center.getY());
                        double dist2 = distXZ2 + dy * dy;

                        // КЛЮЧЕВОЙ МОМЕНТ:
                        // Вычисляем точный радиус, в который попадает этот блок
                        int blockRadius = (int) Math.ceil(Math.sqrt(dist2));

                        // Если радиус блока в точности равен текущему слою — берем его
                        if (blockRadius <= currentRadius) {
                            layer.add(new BlockPos(x, y, z));
                        }
                    }
                }
            }
            return layer;
        };
    }
}

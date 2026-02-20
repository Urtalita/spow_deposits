package com.Portality.spow_deposits.AntiXray;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraftforge.fml.ModList;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

public class XRayDetector {
    public static void detectXrayByBruteForce() {
        if(ModList.get().isLoaded("xray")){
            AntiXrayHandler.ifDetected();
            return;
        }

        if(ModList.get().isLoaded("edgeglow")){
            AntiXrayHandler.ifDetected();
            return;
        }

        var repo = Minecraft.getInstance().getResourcePackRepository();

        for (Pack pack : repo.getSelectedPacks()) {
            // Пропускаем встроенный "Vanilla" и "Mod Resources"
            if (pack.getPackSource() == net.minecraft.server.packs.repository.PackSource.BUILT_IN) continue;

            try (PackResources resources = pack.open()) {
                // Получаем все Namespace (обычно только "minecraft")
                Set<String> namespaces = resources.getNamespaces(PackType.CLIENT_RESOURCES);

                for (String namespace : namespaces) {
                    // Перебираем все файлы в папках models или blockstates
                    AtomicBoolean detected = new AtomicBoolean(false);
                    resources.listResources(PackType.CLIENT_RESOURCES, namespace, "models", (loc, streamSupplier) -> {
                        try (var is = streamSupplier.get();
                             var reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

                            // Читаем по строкам, чтобы не грузить память
                            String line;
                            while ((line = reader.readLine()) != null) {
                                if (line.contains("xray")) {
                                    detected.set(true);
                                }
                            }
                        } catch (Exception ignored) {}
                    });
                    if(detected.get()){
                        AntiXrayHandler.ifDetected();
                        return;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        AntiXrayHandler.notDetected();
    }
}

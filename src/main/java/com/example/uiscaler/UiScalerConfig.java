package com.example.uiscaler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class UiScalerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("uiscaler.json");

    public static UiScalerConfig INSTANCE = new UiScalerConfig();

    /** 1.0 = tamanho normal. */
    public float hotbarScale = 1.0f;
    public float inventoryScale = 1.0f;
    /** Tamanho dos tooltips dentro dos menus ampliados (1.0 = igual ao menu, menor = encolhe). */
    public float tooltipScale = 1.0f;
    /** Tamanho da mira (1.0 = normal). */
    public float crosshairScale = 1.0f;
    /** Se true, baus, fornalhas etc. tambem usam inventoryScale. */
    public boolean affectAllContainers = false;
    /** Se true, a escala do inventario e continua (1.1, 1.2...). Se false, so valores inteiros. */
    public boolean smoothInventory = true;

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                UiScalerConfig c = GSON.fromJson(Files.readString(FILE), UiScalerConfig.class);
                if (c != null) INSTANCE = c;
            }
        } catch (Exception e) {
            System.err.println("[uiscaler] Falha ao ler config: " + e);
        }
        INSTANCE.hotbarScale = clamp(INSTANCE.hotbarScale);
        INSTANCE.inventoryScale = clamp(INSTANCE.inventoryScale);
        if (INSTANCE.tooltipScale < 0.25f || INSTANCE.tooltipScale > 2.0f) INSTANCE.tooltipScale = 1.0f;
        if (INSTANCE.crosshairScale < 0.25f || INSTANCE.crosshairScale > 4.0f) INSTANCE.crosshairScale = 1.0f;
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            System.err.println("[uiscaler] Falha ao salvar config: " + e);
        }
    }

    public static float clamp(float v) {
        return Math.max(0.5f, Math.min(3.0f, v));
    }
}

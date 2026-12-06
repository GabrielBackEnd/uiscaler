package com.example.uiscaler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class UiScalerHud {
    private static boolean pushed = false;

    private UiScalerHud() {}

    /**
     * Antes da vida/fome/XP:
     * - compensa a escala extra do inventario (para as barras nao ficarem gigantes);
     * - sobe as barras conforme o tamanho da hotbar.
     */
    public static void begin(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float r = (float) UiScalerState.appliedRatio;
        if (r <= 0.0f) r = 1.0f;

        float hotbar = UiScalerConfig.INSTANCE.hotbarScale;
        float dy = 22.0f * (hotbar - 1.0f) / r;

        float cx = mc.getWindow().getScaledWidth() / 2.0f;
        float by = mc.getWindow().getScaledHeight();

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(cx, by);
        context.getMatrices().translate(0.0f, -dy);
        context.getMatrices().scale(1.0f / r, 1.0f / r);
        context.getMatrices().translate(-cx, -by);
        pushed = true;
    }

    /** Depois do XP: volta ao normal para o resto da HUD. */
    public static void end(DrawContext context) {
        if (pushed) {
            context.getMatrices().popMatrix();
            pushed = false;
        }
    }
}

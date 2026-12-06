package com.example.uiscaler;

import net.minecraft.client.gui.DrawContext;

public final class UiScalerHud {
    private static boolean pushed = false;

    private UiScalerHud() {}

    /** Antes da vida/fome/XP: desloca essas barras para cima conforme o tamanho da hotbar. */
    public static void begin(DrawContext context) {
        float s = (float) (UiScalerConfig.INSTANCE.hotbarScale / UiScalerState.appliedRatio);
        float dy = 22.0f * (s - 1.0f);
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(0.0f, -dy);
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

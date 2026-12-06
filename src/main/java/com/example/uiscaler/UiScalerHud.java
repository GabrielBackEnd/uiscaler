package com.example.uiscaler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class UiScalerHud {
    private static boolean pushed = false;

    private UiScalerHud() {}

    /**
     * Antes da armadura/vida/fome/XP: escala essas barras pelo mesmo fator da hotbar,
     * ancoradas no centro inferior da tela. Assim o conjunto fica alinhado e proporcional.
     * Dividir por appliedRatio compensa a escala extra quando o inventario esta aberto.
     */
    public static void begin(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float r = (float) UiScalerState.appliedRatio;
        if (r <= 0.0f) r = 1.0f;

        float s = UiScalerConfig.INSTANCE.hotbarScale / r;

        float cx = mc.getWindow().getScaledWidth() / 2.0f;
        float by = mc.getWindow().getScaledHeight();

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(cx, by);
        context.getMatrices().scale(s, s);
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

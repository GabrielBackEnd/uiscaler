package com.example.uiscaler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class UiScalerHud {
    private static boolean pushed = false;

    private UiScalerHud() {}

    /** Antes da armadura/vida/fome/XP: escala essas barras pelo mesmo fator da hotbar. */
    public static void begin(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = UiScalerConfig.INSTANCE.hotbarScale;
        float cx = mc.getWindow().getScaledWidth() / 2.0f;
        float by = mc.getWindow().getScaledHeight();

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(cx, by);
        context.getMatrices().scale(s, s);
        context.getMatrices().translate(-cx, -by);
        pushed = true;
    }

    public static void end(DrawContext context) {
        if (pushed) {
            context.getMatrices().popMatrix();
            pushed = false;
        }
    }

    // Chat e scoreboard agora sao tratados pela compensacao geral da HUD.
    public static void chatBegin(DrawContext context) {}
    public static void chatEnd(DrawContext context) {}
    public static void scoreBegin(DrawContext context) {}
    public static void scoreEnd(DrawContext context) {}
}

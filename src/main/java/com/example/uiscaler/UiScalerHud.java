package com.example.uiscaler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class UiScalerHud {
    private static boolean pushed = false;
    private static boolean chatPushed = false;
    private static boolean scorePushed = false;

    private UiScalerHud() {}

    private static float ratio() {
        float r = (float) UiScalerState.appliedRatio;
        return r <= 0.0f ? 1.0f : r;
    }

    /** Antes da armadura/vida/fome/XP: escala essas barras pelo mesmo fator da hotbar. */
    public static void begin(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float s = UiScalerConfig.INSTANCE.hotbarScale / ratio();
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

    /** Chat: compensa a escala do inventario, ancorado no canto inferior esquerdo. */
    public static void chatBegin(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float inv = 1.0f / ratio();
        float by = mc.getWindow().getScaledHeight();

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(0.0f, by);
        context.getMatrices().scale(inv, inv);
        context.getMatrices().translate(0.0f, -by);
        chatPushed = true;
    }

    public static void chatEnd(DrawContext context) {
        if (chatPushed) {
            context.getMatrices().popMatrix();
            chatPushed = false;
        }
    }

    /** Scoreboard: compensa a escala do inventario, ancorado na borda direita, no meio da tela. */
    public static void scoreBegin(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float inv = 1.0f / ratio();
        float rx = mc.getWindow().getScaledWidth();
        float my = mc.getWindow().getScaledHeight() / 2.0f;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(rx, my);
        context.getMatrices().scale(inv, inv);
        context.getMatrices().translate(-rx, -my);
        scorePushed = true;
    }

    public static void scoreEnd(DrawContext context) {
        if (scorePushed) {
            context.getMatrices().popMatrix();
            scorePushed = false;
        }
    }
}

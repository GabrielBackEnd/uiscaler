package com.example.uiscaler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class UiScalerHud {
    private static boolean pushed = false;
    private static int liftDepth = 0;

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

    /** Sobe um elemento (nome do item, action bar) sem mudar o tamanho dele. */
    public static void liftBegin(DrawContext context, float baseOffset) {
        float dy = baseOffset * (UiScalerConfig.INSTANCE.hotbarScale - 1.0f);
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(0.0f, -dy);
        liftDepth++;
    }

    public static void liftEnd(DrawContext context) {
        if (liftDepth > 0) {
            context.getMatrices().popMatrix();
            liftDepth--;
        }
    }
}

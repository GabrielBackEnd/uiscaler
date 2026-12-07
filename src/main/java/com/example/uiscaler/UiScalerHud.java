package com.example.uiscaler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class UiScalerHud {
    private static boolean pushed = false;
    private static int pendingEnds = 0;
    private static int liftDepth = 0;

    /** Quantos elementos de "fim" precisam passar antes de desfazer a escala das barras. */
    public static int expectedEnds = 1;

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
        pendingEnds = expectedEnds;
    }

    /** Chamado depois de cada elemento do grupo; desfaz a escala quando o ultimo termina. */
    public static void end(DrawContext context) {
        if (!pushed) return;
        pendingEnds--;
        if (pendingEnds <= 0) {
            context.getMatrices().popMatrix();
            pushed = false;
            pendingEnds = 0;
        }
    }

    /** Rede de seguranca: garante que a escala nunca fique "presa". */
    public static void forceEnd(DrawContext context) {
        if (pushed) {
            context.getMatrices().popMatrix();
            pushed = false;
            pendingEnds = 0;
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

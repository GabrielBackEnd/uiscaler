package com.example.uiscaler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class UiScalerHud {
    private static int depth = 0;
    private static int liftDepth = 0;
    private static boolean crosshairPushed = false;

    private UiScalerHud() {}

    /** Abre um "escopo" de escala da hotbar. So aplica a matriz no primeiro escopo aberto. */
    public static void begin(DrawContext context) {
        if (depth++ == 0) {
            MinecraftClient mc = MinecraftClient.getInstance();
            float s = UiScalerConfig.INSTANCE.hotbarScale;
            float cx = mc.getWindow().getScaledWidth() / 2.0f;
            float by = mc.getWindow().getScaledHeight();

            context.getMatrices().pushMatrix();
            context.getMatrices().translate(cx, by);
            context.getMatrices().scale(s, s);
            context.getMatrices().translate(-cx, -by);
        }
    }

    /** Fecha um escopo. A matriz so e desfeita quando o ultimo escopo fecha. */
    public static void end(DrawContext context) {
        if (depth <= 0) return;
        if (--depth == 0) {
            context.getMatrices().popMatrix();
        }
    }

    /** Trava de seguranca: nada alem das barras pode ficar escalado. */
    public static void forceEnd(DrawContext context) {
        if (depth > 0) {
            depth = 0;
            context.getMatrices().popMatrix();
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

    /** Mira: escala a partir do centro da tela. */
    public static void crosshairBegin(DrawContext context) {
        float s = UiScalerConfig.INSTANCE.crosshairScale;
        if (Math.abs(s - 1.0f) < 1e-3f) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        float cx = mc.getWindow().getScaledWidth() / 2.0f;
        float cy = mc.getWindow().getScaledHeight() / 2.0f;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(cx, cy);
        context.getMatrices().scale(s, s);
        context.getMatrices().translate(-cx, -cy);
        crosshairPushed = true;
    }

    public static void crosshairEnd(DrawContext context) {
        if (crosshairPushed) {
            context.getMatrices().popMatrix();
            crosshairPushed = false;
        }
    }

    /**
     * Compensacao da tela de inventario: o Minecraft desenha com a escala inteira N, mas o tamanho
     * logico da tela segue a escala fracionaria. Este zoom (efetiva / N) concilia os dois.
     * Usa contagem de profundidade para aplicar uma unica vez, mesmo com chamadas aninhadas.
     */
    public static void residualBegin(DrawContext context) {
        double f = UiScalerState.residual;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Math.abs(f - 1.0) < 1e-4 || mc == null || !UiScalerState.isTarget(mc.currentScreen)) return;
        if (UiScalerState.residualDepth++ > 0) return;

        context.getMatrices().pushMatrix();
        context.getMatrices().scale((float) f, (float) f);
        UiScalerState.residualActive = true;
    }

    public static void residualEnd(DrawContext context) {
        if (UiScalerState.residualDepth <= 0) return;
        if (--UiScalerState.residualDepth == 0 && UiScalerState.residualActive) {
            context.getMatrices().popMatrix();
            UiScalerState.residualActive = false;
        }
    }
}

package com.example.uiscaler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class UiScalerState {
    /** Razao inteira realmente aplicada ao fator de escala da GUI (depois de limites). */
    public static double appliedRatio = 1.0;
    /** Zoom extra (>= 1) aplicado so ao desenho do inventario para completar a escala fracionaria. */
    public static double residual = 1.0;
    public static boolean residualActive = false;
    public static int residualDepth = 0;

    /** Escala normal (sem o ajuste do inventario). */
    public static int baseScale = 1;
    /** True enquanto a HUD esta sendo desenhada com a compensacao ativa. */
    public static boolean hudOverride = false;
    public static boolean hudMatrixPushed = false;

    /** Estado do ajuste de tooltip. */
    public static int tooltipDepth = 0;
    public static boolean tooltipApplied = false;
    public static boolean tooltipActive = false;
    public static int tooltipW = 0;
    public static int tooltipH = 0;

    private static double lastDesired = 1.0;

    private UiScalerState() {}

    public static boolean isTarget(Screen screen) {
        if (screen instanceof InventoryScreen || screen instanceof CreativeInventoryScreen) return true;
        return UiScalerConfig.INSTANCE.affectAllContainers && screen instanceof HandledScreen<?>;
    }

    public static double desiredInventoryFactor() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null) return 1.0;
        return isTarget(mc.currentScreen) ? UiScalerConfig.INSTANCE.inventoryScale : 1.0;
    }

    /** Recalcula a escala da janela quando abre/fecha uma tela alvo. */
    public static void refresh(MinecraftClient mc) {
        double desired = desiredInventoryFactor();
        if (Math.abs(desired - lastDesired) > 1e-6) {
            lastDesired = desired;
            mc.onResolutionChanged();
        }
    }
}

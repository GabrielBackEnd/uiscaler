package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerConfig;
import com.example.uiscaler.UiScalerState;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Window.class)
public abstract class WindowMixin {
    /**
     * Escala inteira (para baixo) + zoom extra "residual" (>= 1) para completar a escala fracionaria.
     * Ex.: base 2 x 2.7 = 5.4 -> escala 5 + zoom extra de 1.08 no desenho do inventario.
     */
    @Inject(method = "calculateScaleFactor", at = @At("RETURN"), cancellable = true, require = 0)
    private void uiscaler$applyInventoryScale(int guiScale, boolean forceUnicodeFont, CallbackInfoReturnable<Integer> cir) {
        int base = cir.getReturnValue();
        UiScalerState.baseScale = base;
        UiScalerState.residual = 1.0;

        double k = UiScalerState.desiredInventoryFactor();
        if (k == 1.0 || base <= 0) {
            UiScalerState.appliedRatio = 1.0;
            return;
        }

        int fbH = ((Window) (Object) this).getFramebufferHeight();
        double effective = base * k;
        // Garante que a tela do inventario (~190px de altura) ainda caiba na janela.
        double max = Math.max(base, fbH / 190.0);
        effective = Math.max(1.0, Math.min(effective, max));

        int result = Math.max(1, (int) Math.floor(effective + 1e-6));
        UiScalerState.appliedRatio = (double) result / base;

        if (UiScalerConfig.INSTANCE.smoothInventory) {
            UiScalerState.residual = Math.max(1.0, Math.min(2.0, effective / result));
        }
        cir.setReturnValue(result);
    }

    @Inject(method = "getScaledWidth", at = @At("RETURN"), cancellable = true, require = 0)
    private void uiscaler$hudWidth(CallbackInfoReturnable<Integer> cir) {
        if (UiScalerState.tooltipActive) {
            cir.setReturnValue(UiScalerState.tooltipW);
        } else if (UiScalerState.hudOverride && UiScalerState.baseScale > 0) {
            int fb = ((Window) (Object) this).getFramebufferWidth();
            cir.setReturnValue((int) Math.ceil(fb / (double) UiScalerState.baseScale));
        }
    }

    @Inject(method = "getScaledHeight", at = @At("RETURN"), cancellable = true, require = 0)
    private void uiscaler$hudHeight(CallbackInfoReturnable<Integer> cir) {
        if (UiScalerState.tooltipActive) {
            cir.setReturnValue(UiScalerState.tooltipH);
        } else if (UiScalerState.hudOverride && UiScalerState.baseScale > 0) {
            int fb = ((Window) (Object) this).getFramebufferHeight();
            cir.setReturnValue((int) Math.ceil(fb / (double) UiScalerState.baseScale));
        }
    }
}

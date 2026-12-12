package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerConfig;
import com.example.uiscaler.UiScalerState;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Window.class)
public abstract class WindowMixin {
    @Shadow private int framebufferWidth;
    @Shadow private int framebufferHeight;
    @Shadow private int scaledWidth;
    @Shadow private int scaledHeight;
    @Shadow private int scaleFactor;

    /**
     * Com um inventario aberto: o tamanho logico da tela segue a escala fracionaria (o mouse ja
     * acerta, pois e calculado a partir dele) e o desenho e compensado por um zoom (efetiva / N).
     */
    @Inject(method = "setScaleFactor", at = @At("RETURN"), require = 0)
    private void uiscaler$apply(int base, CallbackInfo ci) {
        UiScalerState.baseScale = base;
        UiScalerState.residual = 1.0;
        UiScalerState.appliedRatio = 1.0;

        double k = UiScalerState.desiredInventoryFactor();
        if (k == 1.0 || base <= 0 || this.framebufferWidth <= 0 || this.framebufferHeight <= 0) return;

        double effective = base * k;
        // Garante que a tela do inventario (~190px de altura) ainda caiba na janela.
        double max = Math.max(base, this.framebufferHeight / 190.0);
        effective = Math.max(1.0, Math.min(effective, max));

        int n = Math.max(1, (int) Math.round(effective));
        boolean smooth = UiScalerConfig.INSTANCE.smoothInventory;
        if (!smooth) effective = n;

        UiScalerState.appliedRatio = (double) n / base;
        if (smooth) UiScalerState.residual = effective / n;

        this.scaleFactor = n;
        this.scaledWidth = (int) Math.ceil(this.framebufferWidth / effective);
        this.scaledHeight = (int) Math.ceil(this.framebufferHeight / effective);
    }

    @Inject(method = "getScaledWidth", at = @At("RETURN"), cancellable = true, require = 0)
    private void uiscaler$hudWidth(CallbackInfoReturnable<Integer> cir) {
        if (UiScalerState.tooltipActive) {
            cir.setReturnValue(UiScalerState.tooltipW);
        } else if (UiScalerState.hudOverride && UiScalerState.baseScale > 0) {
            cir.setReturnValue((int) Math.ceil(this.framebufferWidth / (double) UiScalerState.baseScale));
        }
    }

    @Inject(method = "getScaledHeight", at = @At("RETURN"), cancellable = true, require = 0)
    private void uiscaler$hudHeight(CallbackInfoReturnable<Integer> cir) {
        if (UiScalerState.tooltipActive) {
            cir.setReturnValue(UiScalerState.tooltipH);
        } else if (UiScalerState.hudOverride && UiScalerState.baseScale > 0) {
            cir.setReturnValue((int) Math.ceil(this.framebufferHeight / (double) UiScalerState.baseScale));
        }
    }
}

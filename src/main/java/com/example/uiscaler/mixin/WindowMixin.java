package com.example.uiscaler.mixin;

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
     * Escala continua: depois que o Minecraft define a escala inteira, trocamos o tamanho logico
     * da tela por um valor fracionario. Renderizacao e mouse usam esse mesmo tamanho.
     */
    @Inject(method = "setScaleFactor", at = @At("RETURN"), require = 0)
    private void uiscaler$fractionalScale(int base, CallbackInfo ci) {
        UiScalerState.baseScale = base;
        double k = UiScalerState.desiredInventoryFactor();
        if (k == 1.0 || base <= 0 || this.framebufferWidth <= 0 || this.framebufferHeight <= 0) {
            UiScalerState.appliedRatio = 1.0;
            return;
        }

        double effective = base * k;
        // Garante que a tela do inventario (~190px de altura) ainda caiba na janela.
        double max = Math.max(base, this.framebufferHeight / 190.0);
        effective = Math.max(1.0, Math.min(effective, max));

        UiScalerState.appliedRatio = effective / base;
        this.scaledWidth = (int) Math.ceil(this.framebufferWidth / effective);
        this.scaledHeight = (int) Math.ceil(this.framebufferHeight / effective);
        this.scaleFactor = Math.max(1, (int) Math.round(effective));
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

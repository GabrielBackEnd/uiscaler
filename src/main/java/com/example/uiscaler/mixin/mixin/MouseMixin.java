package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerState;
import net.minecraft.client.Mouse;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mouse.class)
public abstract class MouseMixin {
    /** Desfaz o zoom extra na posicao do mouse, para os cliques acertarem os slots. */
    @Inject(method = "scaleX", at = @At("RETURN"), cancellable = true, require = 0)
    private static void uiscaler$scaleX(Window window, double x, CallbackInfoReturnable<Double> cir) {
        double f = UiScalerState.residual;
        if (Math.abs(f - 1.0) < 1e-4) return;
        double c = window.getScaledWidth() / 2.0;
        cir.setReturnValue(c + (cir.getReturnValue() - c) / f);
    }

    @Inject(method = "scaleY", at = @At("RETURN"), cancellable = true, require = 0)
    private static void uiscaler$scaleY(Window window, double y, CallbackInfoReturnable<Double> cir) {
        double f = UiScalerState.residual;
        if (Math.abs(f - 1.0) < 1e-4) return;
        double c = window.getScaledHeight() / 2.0;
        cir.setReturnValue(c + (cir.getReturnValue() - c) / f);
    }
}

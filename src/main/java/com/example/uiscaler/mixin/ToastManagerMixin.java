package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastManager.class)
public abstract class ToastManagerMixin {
    private boolean uiscaler$pushed = false;

    /** Com o inventario aberto, desenha as notificacoes no tamanho normal. */
    @Inject(method = "draw", at = @At("HEAD"), require = 0)
    private void uiscaler$toastBegin(DrawContext context, CallbackInfo ci) {
        double r = UiScalerState.appliedRatio;
        if (r > 0.0 && Math.abs(r - 1.0) > 1e-6) {
            float inv = (float) (1.0 / r);
            context.getMatrices().pushMatrix();
            context.getMatrices().scale(inv, inv);
            UiScalerState.hudOverride = true;
            uiscaler$pushed = true;
        }
    }

    @Inject(method = "draw", at = @At("RETURN"), require = 0)
    private void uiscaler$toastEnd(DrawContext context, CallbackInfo ci) {
        if (uiscaler$pushed) {
            context.getMatrices().popMatrix();
            UiScalerState.hudOverride = false;
            uiscaler$pushed = false;
        }
    }
}

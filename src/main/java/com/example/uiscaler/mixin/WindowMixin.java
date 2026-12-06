package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerState;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Window.class)
public abstract class WindowMixin {
    @Inject(method = "calculateScaleFactor", at = @At("RETURN"), cancellable = true, require = 0)
    private void uiscaler$applyInventoryScale(int guiScale, boolean forceUnicodeFont, CallbackInfoReturnable<Integer> cir) {
        int base = cir.getReturnValue();
        UiScalerState.baseScale = base;
        double k = UiScalerState.desiredInventoryFactor();
        if (k == 1.0 || base <= 0) {
            UiScalerState.appliedRatio = 1.0;
            return;
        }
        int result = (int) Math.round(base * k);
        int max = Math.max(base, ((Window) (Object) this).getFramebufferHeight() / 190);
        result = Math.max(1, Math.min(result, max));
        UiScalerState.appliedRatio = (double) result / base;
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

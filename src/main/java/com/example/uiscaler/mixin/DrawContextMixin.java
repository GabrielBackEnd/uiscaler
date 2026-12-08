package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerConfig;
import com.example.uiscaler.UiScalerState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawContext.class)
public abstract class DrawContextMixin {

    @Inject(method = {"drawTooltipImmediately", "drawTooltip"}, at = @At("HEAD"), require = 0)
    private void uiscaler$tooltipBegin(CallbackInfo ci) {
        if (UiScalerState.tooltipDepth++ > 0) return;
        UiScalerState.tooltipApplied = false;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getWindow() == null || !UiScalerState.isTarget(mc.currentScreen)) return;

        float t = UiScalerConfig.INSTANCE.tooltipScale;
        float f = (float) UiScalerState.residual;
        boolean residual = Math.abs(f - 1.0f) > 1e-4f && !UiScalerState.residualActive;
        boolean tip = Math.abs(t - 1.0f) > 1e-3f;
        if (!residual && !tip) return;

        Window w = mc.getWindow();
        int sw = w.getScaledWidth();
        int sh = w.getScaledHeight();
        float cx = sw / 2.0f;
        float cy = sh / 2.0f;
        float mx = (float) (mc.mouse.getX() * sw / (double) w.getWidth());
        float my = (float) (mc.mouse.getY() * sh / (double) w.getHeight());
        if (Math.abs(f - 1.0f) > 1e-4f) {
            mx = cx + (mx - cx) / f;
            my = cy + (my - cy) / f;
        }

        DrawContext self = (DrawContext) (Object) this;
        self.getMatrices().pushMatrix();
        if (residual) {
            self.getMatrices().translate(cx, cy);
            self.getMatrices().scale(f, f);
            self.getMatrices().translate(-cx, -cy);
        }
        if (tip) {
            self.getMatrices().translate(mx, my);
            self.getMatrices().scale(t, t);
            self.getMatrices().translate(-mx, -my);
            UiScalerState.tooltipW = (int) Math.ceil((sw - mx * (1.0f - t)) / t);
            UiScalerState.tooltipH = (int) Math.ceil((sh - my * (1.0f - t)) / t);
            UiScalerState.tooltipActive = true;
        }
        UiScalerState.tooltipApplied = true;
    }

    @Inject(method = {"drawTooltipImmediately", "drawTooltip"}, at = @At("RETURN"), require = 0)
    private void uiscaler$tooltipEnd(CallbackInfo ci) {
        if (--UiScalerState.tooltipDepth > 0) return;
        UiScalerState.tooltipDepth = 0;
        if (UiScalerState.tooltipApplied) {
            ((DrawContext) (Object) this).getMatrices().popMatrix();
            UiScalerState.tooltipActive = false;
            UiScalerState.tooltipApplied = false;
        }
    }
}

package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    /** Zoom extra centralizado no desenho do inventario (completa a escala fracionaria). */
    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void uiscaler$residualBegin(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        double f = UiScalerState.residual;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Math.abs(f - 1.0) < 1e-4 || mc == null || !UiScalerState.isTarget(mc.currentScreen)) return;
        if (UiScalerState.residualDepth++ > 0) return;

        Window w = mc.getWindow();
        float cx = w.getScaledWidth() / 2.0f;
        float cy = w.getScaledHeight() / 2.0f;
        float s = (float) f;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(cx, cy);
        context.getMatrices().scale(s, s);
        context.getMatrices().translate(-cx, -cy);
        UiScalerState.residualActive = true;
    }

    @Inject(method = "render", at = @At("RETURN"), require = 0)
    private void uiscaler$residualEnd(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        if (UiScalerState.residualDepth <= 0) return;
        if (--UiScalerState.residualDepth == 0 && UiScalerState.residualActive) {
            context.getMatrices().popMatrix();
            UiScalerState.residualActive = false;
        }
    }
}

package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerConfig;
import com.example.uiscaler.UiScalerState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    /** Com o inventario aberto, desenha a HUD inteira de volta no tamanho normal. */
    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void uiscaler$hudBegin(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        double r = UiScalerState.appliedRatio;
        if (r > 0.0 && Math.abs(r - 1.0) > 1e-6) {
            float inv = (float) (1.0 / r);
            context.getMatrices().pushMatrix();
            context.getMatrices().scale(inv, inv);
            UiScalerState.hudOverride = true;
            UiScalerState.hudMatrixPushed = true;
        }
    }

    @Inject(method = "render", at = @At("RETURN"), require = 0)
    private void uiscaler$hudEnd(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (UiScalerState.hudMatrixPushed) {
            context.getMatrices().popMatrix();
            UiScalerState.hudMatrixPushed = false;
            UiScalerState.hudOverride = false;
        }
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"))
    private void uiscaler$hotbarBegin(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        float s = UiScalerConfig.INSTANCE.hotbarScale;
        MinecraftClient mc = MinecraftClient.getInstance();
        float cx = mc.getWindow().getScaledWidth() / 2.0f;
        float by = mc.getWindow().getScaledHeight();

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(cx, by);
        context.getMatrices().scale(s, s);
        context.getMatrices().translate(-cx, -by);
    }

    @Inject(method = "renderHotbar", at = @At("RETURN"))
    private void uiscaler$hotbarEnd(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        context.getMatrices().popMatrix();
    }
}

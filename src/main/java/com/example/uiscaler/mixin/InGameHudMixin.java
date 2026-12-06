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
    @Inject(method = "renderHotbar", at = @At("HEAD"))
    private void uiscaler$hotbarBegin(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        // Divide por appliedRatio para compensar a escala do inventario quando ele esta aberto.
        float s = (float) (UiScalerConfig.INSTANCE.hotbarScale / UiScalerState.appliedRatio);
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

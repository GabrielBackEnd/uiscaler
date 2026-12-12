package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void uiscaler$residualBegin(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        UiScalerHud.residualBegin(context);
    }

    @Inject(method = "render", at = @At("RETURN"), require = 0)
    private void uiscaler$residualEnd(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        UiScalerHud.residualEnd(context);
    }
}

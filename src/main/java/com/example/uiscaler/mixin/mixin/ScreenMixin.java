package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    /** Ponto mais alto do desenho da tela: cobre fundo, slots, itens e tooltips de uma vez. */
    @Inject(method = "renderWithTooltip", at = @At("HEAD"), require = 0)
    private void uiscaler$residualBegin(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        UiScalerHud.residualBegin(context);
    }

    @Inject(method = "renderWithTooltip", at = @At("RETURN"), require = 0)
    private void uiscaler$residualEnd(DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        UiScalerHud.residualEnd(context);
    }
}

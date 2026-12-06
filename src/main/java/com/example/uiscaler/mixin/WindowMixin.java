package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerState;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Enquanto uma tela de inventario esta aberta, multiplica o fator de escala da GUI.
 * Assim o mouse, textos, tooltips e livro de receitas continuam funcionando nativamente.
 */
@Mixin(Window.class)
public abstract class WindowMixin {
    @Shadow private int framebufferHeight;

    @ModifyVariable(method = "setScaleFactor", at = @At("HEAD"), argsOnly = true)
    private double uiscaler$applyInventoryScale(double factor) {
        double k = UiScalerState.desiredInventoryFactor();
        if (k == 1.0 || factor <= 0) {
            UiScalerState.appliedRatio = 1.0;
            return factor;
        }
        double result = factor * k;
        // Garante que a tela do inventario (~180px de altura) ainda caiba na janela.
        double max = Math.max(factor, this.framebufferHeight / 190.0);
        result = Math.max(1.0, Math.min(result, max));
        UiScalerState.appliedRatio = result / factor;
        return result;
    }
}

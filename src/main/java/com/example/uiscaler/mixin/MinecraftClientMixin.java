package com.example.uiscaler.mixin;

import com.example.uiscaler.UiScalerState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "setScreen", at = @At("TAIL"))
    private void uiscaler$onSetScreen(Screen screen, CallbackInfo ci) {
        UiScalerState.refresh((MinecraftClient) (Object) this);
    }
}

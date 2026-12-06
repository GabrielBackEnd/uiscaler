package com.example.uiscaler;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class UiScalerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UiScalerConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("uiscaler")
                .then(literal("hotbar")
                    .then(argument("valor", FloatArgumentType.floatArg(0.5f, 3.0f))
                        .executes(ctx -> {
                            float v = FloatArgumentType.getFloat(ctx, "valor");
                            UiScalerConfig.INSTANCE.hotbarScale = v;
                            UiScalerConfig.save();
                            ctx.getSource().sendFeedback(Text.literal("Hotbar: " + v + "x"));
                            return 1;
                        })))
                .then(literal("inventory")
                    .then(argument("valor", FloatArgumentType.floatArg(0.5f, 3.0f))
                        .executes(ctx -> {
                            float v = FloatArgumentType.getFloat(ctx, "valor");
                            UiScalerConfig.INSTANCE.inventoryScale = v;
                            UiScalerConfig.save();
                            ctx.getSource().sendFeedback(Text.literal("Inventario: " + v + "x"));
                            return 1;
                        })))
                .then(literal("allcontainers")
                    .then(argument("ativo", BoolArgumentType.bool())
                        .executes(ctx -> {
                            boolean b = BoolArgumentType.getBool(ctx, "ativo");
                            UiScalerConfig.INSTANCE.affectAllContainers = b;
                            UiScalerConfig.save();
                            ctx.getSource().sendFeedback(Text.literal("Aplicar a baus/fornalhas: " + b));
                            return 1;
                        })))
                .then(literal("reset")
                    .executes(ctx -> {
                        UiScalerConfig.INSTANCE.hotbarScale = 1.0f;
                        UiScalerConfig.INSTANCE.inventoryScale = 1.0f;
                        UiScalerConfig.save();
                        ctx.getSource().sendFeedback(Text.literal("Tamanhos resetados."));
                        return 1;
                    }))
            ));
    }
}

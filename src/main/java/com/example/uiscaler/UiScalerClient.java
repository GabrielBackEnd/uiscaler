package com.example.uiscaler;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class UiScalerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UiScalerConfig.load();

        // Vida, fome, armadura e XP acompanham o tamanho da hotbar.
        HudElementRegistry.attachElementBefore(VanillaHudElements.ARMOR_BAR,
            Identifier.of("uiscaler", "status_begin"),
            (context, tickCounter) -> UiScalerHud.begin(context));
        HudElementRegistry.attachElementAfter(VanillaHudElements.INFO_BAR,
            Identifier.of("uiscaler", "status_end"),
            (context, tickCounter) -> UiScalerHud.end(context));

        // Nome do item na mao e action bar sobem para nao ficarem atras das barras.
        registerLift("ITEM_TOOLTIP", 59.0f, "tooltip");
        registerLift("OVERLAY_MESSAGE", 68.0f, "overlay");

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
                .then(literal("tooltip")
                    .then(argument("valor", FloatArgumentType.floatArg(0.25f, 2.0f))
                        .executes(ctx -> {
                            float v = FloatArgumentType.getFloat(ctx, "valor");
                            UiScalerConfig.INSTANCE.tooltipScale = v;
                            UiScalerConfig.save();
                            ctx.getSource().sendFeedback(Text.literal("Tooltip nos menus: " + v + "x"));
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
                        UiScalerConfig.INSTANCE.tooltipScale = 1.0f;
                        UiScalerConfig.save();
                        ctx.getSource().sendFeedback(Text.literal("Tamanhos resetados."));
                        return 1;
                    }))
            ));
    }

    /** Procura o elemento de HUD pelo nome; se nao existir nesta versao, simplesmente ignora. */
    private static void registerLift(String fieldName, float baseOffset, String id) {
        try {
            Identifier target = (Identifier) VanillaHudElements.class.getField(fieldName).get(null);
            HudElementRegistry.attachElementBefore(target,
                Identifier.of("uiscaler", id + "_begin"),
                (context, tickCounter) -> UiScalerHud.liftBegin(context, baseOffset));
            HudElementRegistry.attachElementAfter(target,
                Identifier.of("uiscaler", id + "_end"),
                (context, tickCounter) -> UiScalerHud.liftEnd(context));
        } catch (Throwable t) {
            System.err.println("[uiscaler] Elemento de HUD nao encontrado: " + fieldName);
        }
    }
}

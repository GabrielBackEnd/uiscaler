package com.example.uiscaler;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class UiScalerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UiScalerConfig.load();

        // Vida, fome, armadura e barra de XP acompanham o tamanho da hotbar.
        HudElementRegistry.attachElementBefore(VanillaHudElements.ARMOR_BAR,
            Identifier.of("uiscaler", "status_begin"),
            (context, tickCounter) -> UiScalerHud.begin(context));
        HudElementRegistry.attachElementAfter(VanillaHudElements.INFO_BAR,
            Identifier.of("uiscaler", "status_end"),
            (context, tickCounter) -> UiScalerHud.end(context));

        // Numero do nivel de XP: escopo proprio, independente da ordem em que e desenhado.
        Identifier xpLevel = findElement("EXPERIENCE_LEVEL");
        if (xpLevel != null) {
            try {
                HudElementRegistry.attachElementBefore(xpLevel,
                    Identifier.of("uiscaler", "xp_begin"),
                    (context, tickCounter) -> UiScalerHud.begin(context));
                HudElementRegistry.attachElementAfter(xpLevel,
                    Identifier.of("uiscaler", "xp_end"),
                    (context, tickCounter) -> UiScalerHud.end(context));
                System.out.println("[uiscaler] Numero do nivel de XP incluido no ajuste.");
            } catch (Throwable t) {
                System.err.println("[uiscaler] Falha ao registrar EXPERIENCE_LEVEL: " + t);
            }
        } else {
            System.err.println("[uiscaler] EXPERIENCE_LEVEL nao encontrado nesta versao.");
        }

        // Mira: escala propria a partir do centro da tela.
        Identifier crosshair = findElement("CROSSHAIR");
        if (crosshair != null) {
            try {
                HudElementRegistry.attachElementBefore(crosshair,
                    Identifier.of("uiscaler", "crosshair_begin"),
                    (context, tickCounter) -> UiScalerHud.crosshairBegin(context));
                HudElementRegistry.attachElementAfter(crosshair,
                    Identifier.of("uiscaler", "crosshair_end"),
                    (context, tickCounter) -> UiScalerHud.crosshairEnd(context));
                System.out.println("[uiscaler] Mira registrada.");
            } catch (Throwable t) {
                System.err.println("[uiscaler] Falha ao registrar CROSSHAIR: " + t);
            }
        } else {
            System.err.println("[uiscaler] CROSSHAIR nao encontrado nesta versao.");
        }

        // Trava de seguranca: scoreboard e chat nunca podem ficar escalados.
        HudElementRegistry.attachElementBefore(VanillaHudElements.SCOREBOARD,
            Identifier.of("uiscaler", "safety_score"),
            (context, tickCounter) -> UiScalerHud.forceEnd(context));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
            Identifier.of("uiscaler", "safety_chat"),
            (context, tickCounter) -> UiScalerHud.forceEnd(context));

        logHudElements();

        // Nome do item na mao e action bar sobem para ficar acima das barras.
        registerLift(59.0f, "heldname", "HELD_ITEM_TOOLTIP", "ITEM_TOOLTIP");
        registerLift(68.0f, "overlay", "OVERLAY_MESSAGE");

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
                .then(literal("smooth")
                    .then(argument("ativo", BoolArgumentType.bool())
                        .executes(ctx -> {
                            boolean b = BoolArgumentType.getBool(ctx, "ativo");
                            UiScalerConfig.INSTANCE.smoothInventory = b;
                            UiScalerConfig.save();
                            ctx.getSource().sendFeedback(Text.literal(
                                "Escala continua do inventario: " + b + " (vale na proxima vez que abrir)"));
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
                .then(literal("crosshair")
                    .then(argument("valor", FloatArgumentType.floatArg(0.25f, 4.0f))
                        .executes(ctx -> {
                            float v = FloatArgumentType.getFloat(ctx, "valor");
                            UiScalerConfig.INSTANCE.crosshairScale = v;
                            UiScalerConfig.save();
                            ctx.getSource().sendFeedback(Text.literal("Mira: " + v + "x"));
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
                        UiScalerConfig.INSTANCE.crosshairScale = 1.0f;
                        UiScalerConfig.save();
                        ctx.getSource().sendFeedback(Text.literal("Tamanhos resetados."));
                        return 1;
                    }))
            ));
    }

    /** Procura um elemento de HUD pelo nome; devolve null se nao existir nesta versao. */
    private static Identifier findElement(String fieldName) {
        try {
            return (Identifier) VanillaHudElements.class.getField(fieldName).get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Escreve no log os elementos de HUD disponiveis (ajuda a diagnosticar). */
    private static void logHudElements() {
        try {
            List<String> names = new ArrayList<>();
            for (Field f : VanillaHudElements.class.getFields()) names.add(f.getName());
            System.out.println("[uiscaler] Elementos de HUD disponiveis: " + names);
        } catch (Throwable ignored) {}
    }

    /** Tenta cada nome na ordem; usa o primeiro que existir. Se nenhum existir, avisa no log. */
    private static void registerLift(float baseOffset, String id, String... fieldNames) {
        for (String fieldName : fieldNames) {
            Identifier target = findElement(fieldName);
            if (target == null) continue;
            try {
                HudElementRegistry.attachElementBefore(target,
                    Identifier.of("uiscaler", id + "_begin"),
                    (context, tickCounter) -> UiScalerHud.liftBegin(context, baseOffset));
                HudElementRegistry.attachElementAfter(target,
                    Identifier.of("uiscaler", id + "_end"),
                    (context, tickCounter) -> UiScalerHud.liftEnd(context));
                System.out.println("[uiscaler] Elevando elemento de HUD: " + fieldName);
            } catch (Throwable t) {
                System.err.println("[uiscaler] Falha ao registrar " + fieldName + ": " + t);
            }
            return;
        }
        System.err.println("[uiscaler] Nenhum elemento encontrado para: " + String.join(", ", fieldNames));
    }
}

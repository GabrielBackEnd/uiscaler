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

        // Vida, fome, armadura e XP acompanham o tamanho da hotbar.
        HudElementRegistry.attachElementBefore(VanillaHudElements.ARMOR_BAR,
            Identifier.of("uiscaler", "status_begin"),
            (context, tickCounter) -> UiScalerHud.begin(context));
        HudElementRegistry.attachElementAfter(VanillaHudElements.INFO_BAR,
            Identifier.of("uiscaler", "status_end"),
            (context, tickCounter) -> UiScalerHud.end(context));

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
            try {
                Identifier target = (Identifier) VanillaHudElements.class.getField(fieldName).get(null);
                HudElementRegistry.attachElementBefore(target,
                    Identifier.of("uiscaler", id + "_begin"),
                    (context, tickCounter) -> UiScalerHud.liftBegin(context, baseOffset));
                HudElementRegistry.attachElementAfter(target,
                    Identifier.of("uiscaler", id + "_end"),
                    (context, tickCounter) -> UiScalerHud.liftEnd(context));
                System.out.println("[uiscaler] Elevando elemento de HUD: " + fieldName);
                return;
            } catch (NoSuchFieldException e) {
                // tenta o proximo nome
            } catch (Throwable t) {
                System.err.println("[uiscaler] Falha ao registrar " + fieldName + ": " + t);
                return;
            }
        }
        System.err.println("[uiscaler] Nenhum elemento encontrado para: " + String.join(", ", fieldNames));
    }
}

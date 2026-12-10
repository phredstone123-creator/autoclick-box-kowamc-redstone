package com.example.autoclick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class AutoClick implements ClientModInitializer {
    private static final double CPS = 15.5; // media entre 15 e 16

    private boolean ligado = false;
    private double acumulado = 0;

    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoclick.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.autoclick"));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                ligado = !ligado;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("AutoClick: " + (ligado ? "ON" : "OFF")), true);
                }
            }
            tick(client);
        });
    }

    private void tick(MinecraftClient client) {
        // So clica segurando o botao de ataque e mirando em um player
        boolean ativo = ligado
                && client.player != null
                && client.currentScreen == null
                && !client.player.isUsingItem()
                && client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity;

        if (!ativo) {
            acumulado = 0;
            return;
        }

        // O jogo roda a 20 ticks por segundo
        acumulado += CPS / 20.0;
        while (acumulado >= 1) {
            KeyBinding.onKeyPressed(KeyBindingHelper.getBoundKeyOf(client.options.attackKey));
            acumulado -= 1;
        }
    }
}

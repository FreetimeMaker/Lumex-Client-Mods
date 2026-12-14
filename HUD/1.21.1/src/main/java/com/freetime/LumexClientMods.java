package com.freetime;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LumexClientMods implements ClientModInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger(
        "lumex-client-mods"
    );
    private final Path config = FabricLoader.getInstance()
        .getConfigDir()
        .resolve("lumex-client-mods.properties");

    private enum Module {
        FPS("fps", "FPS"),
        COORDINATES("coordinates", "XYZ"),
        PING("ping", "Ping");

        final String key;
        final String label;
        boolean enabled = true;

        Module(String key, String label) {
            this.key = key;
            this.label = label;
        }
    }

    @Override
    public void onInitializeClient() {
        loadSettings();
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.lumex-client-mods.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.lumex-client-mods"
            )
        );
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new ModulesScreen());
                }
            }
        });
        HudRenderCallback.EVENT.register((graphics, tickCounter) ->
            renderHud(graphics)
        );
    }

    private void loadSettings() {
        if (Files.notExists(config)) return;
        Properties settings = new Properties();
        try (var reader = Files.newBufferedReader(config)) {
            settings.load(reader);
            for (Module module : Module.values()) {
                module.enabled = !"false".equalsIgnoreCase(
                    settings.getProperty(module.key)
                );
            }
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.warn("Could not read Lumex HUD settings", exception);
        }
    }

    private void saveSettings() {
        Properties settings = new Properties();
        for (Module module : Module.values()) {
            settings.setProperty(module.key, Boolean.toString(module.enabled));
        }
        try {
            Files.createDirectories(config.getParent());
            try (var writer = Files.newBufferedWriter(config)) {
                settings.store(writer, "Lumex HUD settings");
            }
        } catch (IOException exception) {
            LOGGER.warn("Could not save Lumex HUD settings", exception);
        }
    }

    private void renderHud(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (
            client.player == null ||
            client.options.hideGui ||
            client.getDebugOverlay().showDebugScreen()
        ) return;

        int y = 6;
        if (Module.FPS.enabled) {
            y = drawBadge(graphics, client, y, client.getFps() + " FPS");
        }
        if (Module.COORDINATES.enabled) {
            BlockPos pos = client.player.blockPosition();
            y = drawBadge(
                graphics,
                client,
                y,
                "XYZ  " + pos.getX() + " / " + pos.getY() + " / " + pos.getZ()
            );
        }
        if (
            Module.PING.enabled &&
            !client.isLocalServer() &&
            client.getConnection() != null
        ) {
            PlayerInfo info = client
                .getConnection()
                .getPlayerInfo(client.player.getUUID());
            if (info != null) drawBadge(
                graphics,
                client,
                y,
                "Ping  " + info.getLatency() + " ms"
            );
        }
    }

    private static int drawBadge(
        GuiGraphics graphics,
        Minecraft client,
        int y,
        String text
    ) {
        int bottom = y + client.font.lineHeight + 6;
        graphics.fill(6, y, 16 + client.font.width(text), bottom, 0xD0182030);
        graphics.fill(6, y, 8, bottom, 0xFF64D8FF);
        graphics.drawString(client.font, text, 11, y + 3, 0xFFF1F5FF);
        return bottom + 3;
    }

    private class ModulesScreen extends Screen {

        ModulesScreen() {
            super(Component.literal("LUMEX / HUD"));
        }

        @Override
        protected void init() {
            int buttonWidth = Math.min(180, width - 16);
            int y = height / 2 - 29;
            for (Module module : Module.values()) {
                addRenderableWidget(
                    Button.builder(label(module), button -> {
                        module.enabled = !module.enabled;
                        button.setMessage(label(module));
                        saveSettings();
                    })
                        .bounds((width - buttonWidth) / 2, y, buttonWidth, 20)
                        .build()
                );
                y += 24;
            }
        }

        @Override
        public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
        ) {
            int centerX = width / 2;
            int centerY = height / 2;
            int halfWidth = Math.min(106, width / 2);
            graphics.fill(0, 0, width, height, 0x880B101A);
            graphics.fill(
                centerX - halfWidth,
                centerY - 60,
                centerX + halfWidth,
                centerY + 52,
                0xF0182030
            );
            graphics.fill(
                centerX - halfWidth,
                centerY - 60,
                centerX + halfWidth,
                centerY - 58,
                0xFF64D8FF
            );
            graphics.drawCenteredString(
                font,
                title,
                centerX,
                centerY - 49,
                0xFF64D8FF
            );
            super.render(graphics, mouseX, mouseY, partialTick);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        private Component label(Module module) {
            return Component.translatable(
                "lumex-client-mods.module.toggle",
                module.label,
                Component.translatable(
                    module.enabled ? "options.on" : "options.off"
                )
            );
        }
    }
}

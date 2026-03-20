package com.tatic.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaticMod implements ClientModInitializer {

    public static final String MOD_ID = "tatic";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static KeyBinding enableKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("TATIC loading...");

        enableKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.tatic.enable",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            "category.tatic"
        ));

        TaticServer.start();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (enableKey.wasPressed()) {
                String link = TaticServer.getLink();
                client.player.sendMessage(
                    Text.literal("§a[TATIC] §fYour control panel: §b" + link),
                    false
                );
            }
        });

        LOGGER.info("TATIC ready! Press J in game to get your link.");
    }
}

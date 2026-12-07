package com.settings1;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Settings1Mod implements ClientModInitializer {
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        MultiBinds.load();

        KeyBinding.Category category =
                KeyBinding.Category.create(Identifier.of("settings_1", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.settings_1.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, category));

        // Only used to open the screen; the extra binds themselves do NOT depend on ticks.
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new SecretSettingsScreen(null));
                }
            }
        });
    }
}

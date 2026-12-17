package dev.a6.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class A6Client implements ClientModInitializer {
    public static final String MOD_ID = "a6";
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath(MOD_ID, "main")
    );

    @Override
    public void onInitializeClient() {
        A6Config.load();
        KeyMapping menu = register("key.a6.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        KeyMapping hud = register("key.a6.hud", GLFW.GLFW_KEY_H);
        KeyMapping keys = register("key.a6.keystrokes", GLFW.GLFW_KEY_K);
        KeyMapping armor = register("key.a6.armor", GLFW.GLFW_KEY_J);
        KeyMapping crosshair = register("key.a6.crosshair", GLFW.GLFW_KEY_C);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.setScreen(new A6ClickGui());
            while (hud.consumeClick()) { A6Config.hud = !A6Config.hud; A6Config.save(); }
            while (keys.consumeClick()) { A6Config.keystrokes = !A6Config.keystrokes; A6Config.save(); }
            while (armor.consumeClick()) { A6Config.armor = !A6Config.armor; A6Config.save(); }
            while (crosshair.consumeClick()) { A6Config.crosshair = !A6Config.crosshair; A6Config.save(); }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "main_hud"), A6Hud::render);
    }

    private static KeyMapping register(String translationKey, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
            translationKey, InputConstants.Type.KEYSYM, key, CATEGORY
        ));
    }
}

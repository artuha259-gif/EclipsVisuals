package dev.eclips;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Eclips implements ClientModInitializer {
    private static KeyBinding key(String id, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.eclips." + id, InputUtil.Type.KEYSYM, code, "ECLIPS VISUALS"));
    }

    @Override public void onInitializeClient() {
        Config.load();
        KeyBinding menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        ItemSwap.Action[] actions = ItemSwap.Action.values();
        KeyBinding[] swaps = new KeyBinding[actions.length];
        for (int i = 0; i < actions.length; i++) swaps[i] = key(actions[i].id, GLFW.GLFW_KEY_UNKNOWN);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new ClickScreen());
            for (int i = 0; i < swaps.length; i++)
                while (swaps[i].wasPressed()) ItemSwap.run(client, actions[i]);
            Effects.tick(client);
        });
        HudRenderCallback.EVENT.register(Hud::render);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Effects::renderHat);
    }
}

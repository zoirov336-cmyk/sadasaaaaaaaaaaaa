package uz.fazik.soft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class FazikSoftClient implements ClientModInitializer {
    private static KeyBinding openGuiKey;
    private static final Set<Integer> PRESSED_KEYS = new HashSet<>();

    @Override
    public void onInitializeClient() {
        FazikConfig.load();
        FazikHudOverlay.register();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.fazik_soft.open_gui",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.fazik_soft"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                client.setScreen(new FazikClickGuiScreen());
            }
            if (client.player == null) return;

            if (FazikConfig.isEnabled("toggle_sprint") && client.options.forwardKey.isPressed()) {
                client.player.setSprinting(true);
            }

            if (client.currentScreen == null) {
                long handle = client.getWindow().getHandle();
                for (FazikConfig.ModuleEntry m : FazikConfig.MODULES) {
                    if (m.keyCode > 0) {
                        boolean down = GLFW.glfwGetKey(handle, m.keyCode) == GLFW.GLFW_PRESS;
                        if (down && !PRESSED_KEYS.contains(m.keyCode)) {
                            PRESSED_KEYS.add(m.keyCode);
                            FazikConfig.toggle(m);
                        } else if (!down) {
                            PRESSED_KEYS.remove(m.keyCode);
                        }
                    }
                }
            }
        });
    }
}

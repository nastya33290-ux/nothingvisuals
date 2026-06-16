package nothing.system.nothingvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import nothing.system.nothingvisuals.gui.menu.NothingMainScreen;
import nothing.system.nothingvisuals.module.Module;
import nothing.system.nothingvisuals.module.ModuleManager;
import org.lwjgl.glfw.GLFW;

public class NothingVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "nothingvisuals";

    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nothingvisuals.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        ModuleManager.get().init();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new NothingMainScreen());
                }
            }
            for (Module m : ModuleManager.get().all()) if (m.enabled()) m.onTick();
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> ModuleManager.get().save());
    }

    public static KeyBinding getOpenMenuKey() { return openMenuKey; }
}

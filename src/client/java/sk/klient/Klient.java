package sk.klient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class Klient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping menu = key("key.klient.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        KeyMapping fly = key("key.klient.fly", GLFW.GLFW_KEY_G);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            while (menu.consumeClick()) mc.gui.setScreen(new ClickGui());
            while (fly.consumeClick()) Modules.FLIGHT.toggle(mc);
            for (Module m : Modules.ALL) m.tick(mc);
            More.tickAll(mc);
        });
    }

    private static KeyMapping key(String name, int code) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping(name, InputConstants.Type.KEYSYM, code, KeyMapping.Category.MISC));
    }
}

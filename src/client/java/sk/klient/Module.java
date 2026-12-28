package sk.klient;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

public class Module {
    public final String name;
    public boolean enabled;
    private final Consumer<Minecraft> tick;
    private final Consumer<Minecraft> disable;

    public Module(String name, Consumer<Minecraft> tick, Consumer<Minecraft> disable) {
        this.name = name;
        this.tick = tick;
        this.disable = disable;
    }

    public void toggle(Minecraft mc) {
        enabled = !enabled;
        if (!enabled && mc.player != null) disable.accept(mc);
    }

    public void tick(Minecraft mc) {
        if (enabled) tick.accept(mc);
    }
}

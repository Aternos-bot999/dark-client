package sk.klient;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private final String module;

    public SettingsScreen(String module) {
        super(Component.literal(module));
        this.module = module;
    }

    @Override
    protected void init() {
        int y = 40;
        for (Setting s : Setting.of(module)) {
            var label = Button.builder(text(s), b -> {}).bounds(width / 2 - 75, y, 150, 20).build();
            label.active = false;
            addRenderableWidget(label);
            for (int d : new int[] {-1, 1}) {
                addRenderableWidget(Button.builder(Component.literal(d < 0 ? "-" : "+"), b -> {
                    s.change(d);
                    label.setMessage(text(s));
                    Setting.save();
                }).bounds(width / 2 + (d < 0 ? -100 : 80), y, 20, 20).build());
            }
            y += 24;
        }
        addRenderableWidget(Button.builder(Component.literal("Spat"),
                b -> minecraft.gui.setScreen(new ClickGui())).bounds(width / 2 - 50, y + 10, 100, 20).build());
    }

    private Component text(Setting s) {
        return Component.literal(module + " - " + s.name + ": " + s.value);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

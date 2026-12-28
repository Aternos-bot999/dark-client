package sk.klient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen {
    private static final int W = 76, H = 11;
    private static final List<Panel> PANELS = new ArrayList<>();
    private Panel dragged;
    private double dragX, dragY;
    private EditBox search;

    private static class Panel {
        final String title;
        final List<Module> modules = new ArrayList<>();
        int x, y = 6;
        boolean open = true;

        Panel(String title, int x, String... names) {
            this.title = title;
            this.x = x;
            var all = new ArrayList<>(Modules.ALL);
            all.addAll(More.ALL);
            for (String n : names) {
                for (Module m : all) if (m.name.equals(n)) modules.add(m);
            }
        }
    }

    static {
        panel("Combat", "Killaura", "ClickAura", "MultiAura", "TriggerBot", "AimAssist", "FightBot", "AutoSword");
        panel("Movement", "Flight", "SpeedHack", "Step", "Jesus", "Spider", "BunnyHop", "HighJump", "Glide",
                "Jetpack", "Dolphin", "Parkour", "AutoSprint", "AutoWalk", "Sneak", "FastLadder", "NoLevitation");
        panel("Render", "X-Ray", "PlayerESP", "MobESP", "ItemESP", "Fullbright", "AntiBlind", "AntiWobble", "NoWeather");
        panel("Player", "NoFall", "AutoTool", "AutoRespawn", "AntiAFK", "AutoSwitch", "Throw");
        panel("World", "Nuker", "AutoMine", "ScaffoldWalk", "AutoFarm", "BonemealAura");
        panel("Misc", "Derp", "HeadRoll", "MileyCyrus", "Panic");
    }

    private static void panel(String title, String... names) {
        PANELS.add(new Panel(title, 6 + PANELS.size() * (W + 3), names));
    }

    public ClickGui() {
        super(Component.literal("Klient"));
    }

    @Override
    protected void init() {
        search = new EditBox(font, width / 2 - 60, height - 24, 120, 16, Component.literal("Search"));
        search.setHint(Component.literal("Search..."));
        addRenderableWidget(search);
    }

    private List<Module> visible(Panel p) {
        String q = search.getValue().toLowerCase();
        if (q.isEmpty()) return p.open ? p.modules : List.of();
        return p.modules.stream().filter(m -> m.name.toLowerCase().contains(q)).toList();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {}

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        for (Panel p : PANELS) {
            g.fill(p.x, p.y, p.x + W, p.y + H + 2, 0xFF9B30D9);
            center(g, p.title, p.x, p.y + 3, 0xFFFFFFFF);
            int y = p.y + H + 2;
            for (Module m : visible(p)) {
                boolean hover = inside(mouseX, mouseY, p.x, y);
                g.fill(p.x, y, p.x + W, y + H, hover ? 0xD0303030 : 0xC0101010);
                if (m.enabled) g.fill(p.x, y, p.x + 2, y + H, 0xFFC060FF);
                center(g, m.name, p.x, y + 2, m.enabled ? 0xFFD080FF : 0xFFBBBBBB);
                y += H;
            }
        }
        super.extractRenderState(g, mouseX, mouseY, a);
    }

    private void center(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(font, s, x + (W - font.width(s)) / 2, y, color);
    }

    private static boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + W && my >= y && my < y + H;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        for (Panel p : PANELS.reversed()) {
            if (mx >= p.x && mx < p.x + W && my >= p.y && my < p.y + H + 2) {
                if (event.button() == 1) p.open = !p.open;
                else {
                    dragged = p;
                    dragX = mx - p.x;
                    dragY = my - p.y;
                }
                return true;
            }
            int y = p.y + H + 2;
            for (Module m : visible(p)) {
                if (inside(mx, my, p.x, y)) {
                    if (event.button() == 1) {
                        if (!Setting.of(m.name).isEmpty()) minecraft.gui.setScreen(new SettingsScreen(m.name));
                    } else {
                        m.toggle(minecraft);
                        if (m.name.equals("Panic")) {
                            m.tick(minecraft);
                            m.enabled = false;
                        }
                    }
                    return true;
                }
                y += H;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        dragged.x = (int) (event.x() - dragX);
        dragged.y = (int) (event.y() - dragY);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

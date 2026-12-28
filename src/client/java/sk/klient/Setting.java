package sk.klient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Setting {
    private static final Map<String, List<Setting>> ALL = new LinkedHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("klient.properties");

    public final String module, name;
    public final double min, max, step;
    public double value;

    private Setting(String module, String name, double value, double min, double max, double step) {
        this.module = module;
        this.name = name;
        this.value = value;
        this.min = min;
        this.max = max;
        this.step = step;
    }

    private static void add(String module, String name, double value, double min, double max, double step) {
        ALL.computeIfAbsent(module, k -> new ArrayList<>()).add(new Setting(module, name, value, min, max, step));
    }

    public static List<Setting> of(String module) {
        return ALL.getOrDefault(module, List.of());
    }

    public static double get(String module) {
        return of(module).get(0).value;
    }

    public void change(int direction) {
        value = Math.max(min, Math.min(max, Math.round((value + direction * step) * 100) / 100.0));
    }

    static {
        add("Flight", "Rychlost", 0.1, 0.05, 1, 0.05);
        add("SpeedHack", "Rychlost", 0.5, 0.2, 2, 0.1);
        add("Step", "Vyska", 1, 1, 5, 0.5);
        add("Jesus", "Vztlak", 0.11, 0.05, 0.3, 0.01);
        add("Spider", "Rychlost", 0.2, 0.1, 1, 0.1);
        add("HighJump", "Sila", 0.8, 0.5, 2, 0.1);
        add("Glide", "Pad", 0.1, 0.02, 0.4, 0.02);
        add("Jetpack", "Sila", 0.42, 0.2, 1, 0.02);
        add("Dolphin", "Vztlak", 0.04, 0.02, 0.2, 0.02);
        add("FastLadder", "Rychlost", 0.29, 0.15, 0.6, 0.02);
        for (String m : new String[] {"Killaura", "ClickAura", "MultiAura"}) add(m, "Dosah", 3.5, 2, 6, 0.5);
        add("AimAssist", "Dosah", 6, 3, 20, 1);
        add("FightBot", "Dosah", 16, 4, 32, 2);
        for (String m : new String[] {"Nuker", "AutoFarm", "BonemealAura"}) add(m, "Polomer", 3, 1, 5, 1);
        add("AntiAFK", "Interval", 200, 20, 1200, 20);
        add("AutoSwitch", "Interval", 5, 1, 40, 1);
        add("MileyCyrus", "Interval", 10, 2, 40, 2);

        var saved = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            saved.load(in);
        } catch (IOException ignored) {
        }
        for (var list : ALL.values()) {
            for (var s : list) {
                try {
                    s.value = Double.parseDouble(saved.getProperty(s.module + "." + s.name));
                    s.change(0);
                } catch (NullPointerException | NumberFormatException ignored) {
                }
            }
        }
    }

    public static void save() {
        var out = new Properties();
        ALL.values().forEach(list -> list.forEach(s -> out.setProperty(s.module + "." + s.name, String.valueOf(s.value))));
        try (var stream = Files.newOutputStream(FILE)) {
            out.store(stream, "Klient");
        } catch (IOException ignored) {
        }
    }
}

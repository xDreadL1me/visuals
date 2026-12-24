package ru.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public final class Settings {
    public static final List<Option> ALL = new ArrayList<>();

    /** Переключатель, если step == 0, иначе ползунок. */
    public static final class Option {
        public final String tab, key, name;
        public final float min, max, step;
        public float value;

        Option(String tab, String key, String name, float def, float min, float max, float step) {
            this.tab = tab; this.key = key; this.name = name;
            this.value = def; this.min = min; this.max = max; this.step = step;
            ALL.add(this);
        }
        public boolean on() { return value > 0.5f; }
        public boolean isToggle() { return step == 0; }
        public String text() {
            return step >= 1 ? String.valueOf((int) value) : String.format(Locale.ROOT, "%.2f", value);
        }
        public void change(int dir) {
            if (isToggle()) value = on() ? 0 : 1;
            else value = Math.max(min, Math.min(max, Math.round((value + dir * step) / step) * step));
            save();
        }
    }

    private static Option toggle(String tab, String key, String name, boolean def) {
        return new Option(tab, key, name, def ? 1 : 0, 0, 1, 0);
    }

    public static final Option TARGET = toggle("Визуалы", "target", "Таргет ESP", true);
    public static final Option TARGET_COLOR = new Option("Визуалы", "targetColor", "Цвет (1-5)", 1, 1, 5, 1);
    public static final Option TARGET_SIZE = new Option("Визуалы", "targetSize", "Радиус кольца", 0.8f, 0.4f, 1.6f, 0.1f);
    public static final Option TARGET_HUD = toggle("Визуалы", "targetHud", "Таргет HUD", true);

    public static final Option VIEW = toggle("Рука", "view", "View Model", true);
    public static final Option VIEW_X = new Option("Рука", "viewX", "Вбок", 0, -0.6f, 0.6f, 0.05f);
    public static final Option VIEW_Y = new Option("Рука", "viewY", "Вверх / вниз", 0, -0.6f, 0.6f, 0.05f);
    public static final Option VIEW_Z = new Option("Рука", "viewZ", "Дальше / ближе", 0, -0.6f, 0.6f, 0.05f);
    public static final Option VIEW_SCALE = new Option("Рука", "viewScale", "Размер", 1, 0.4f, 1.6f, 0.05f);

    public static final Option INFO = toggle("HUD", "info", "FPS, пинг, координаты", true);
    public static final Option KEYS = toggle("HUD", "keys", "Клавиши (WASD)", true);
    public static final Option ARMOR = toggle("HUD", "armor", "Прочность брони", true);

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("visuals.properties");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(file())) {
            p.load(in);
            for (Option o : ALL) {
                String v = p.getProperty(o.key);
                if (v != null) o.value = Math.max(o.min, Math.min(o.max, Float.parseFloat(v)));
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    private static void save() {
        Properties p = new Properties();
        for (Option o : ALL) p.setProperty(o.key, String.valueOf(o.value));
        try (var out = Files.newOutputStream(file())) {
            p.store(out, "visuals");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

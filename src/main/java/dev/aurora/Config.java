package dev.aurora;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Config {
    public static final String[] THEME_NAMES = {"Аврора", "Закат", "Лёд", "Мята"};
    private static final int[][] THEMES = {
            {0x8B5CF6, 0x22D3EE}, {0xF97316, 0xEC4899}, {0x60A5FA, 0xE0F2FE}, {0x34D399, 0xA7F3D0}};
    public static final String[] TIME_NAMES = {"как на сервере", "утро", "день", "закат", "ночь"};
    private static final long[] TIMES = {-1, 1000, 6000, 12500, 18000};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aurora_visuals.json");

    public Map<String, Boolean> modules = new LinkedHashMap<>();
    public int theme = 0;
    public int time = 0;

    public static Config data = load();

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null && c.modules != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[Aurora] config read failed: " + e);
        }
        return new Config();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (Exception e) {
            System.err.println("[Aurora] config write failed: " + e);
        }
    }

    public static boolean on(Module m) {
        return data.modules.getOrDefault(m.name(), m != Module.PLAYER_AURA);
    }

    public static void toggle(Module m) {
        data.modules.put(m.name(), !on(m));
        save();
    }

    /** Цвет темы: t от 0 до 1 — градиент между двумя цветами. Без альфа-канала. */
    public static int color(float t) {
        int[] c = THEMES[Math.floorMod(data.theme, THEMES.length)];
        int r = lerp(c[0] >> 16 & 255, c[1] >> 16 & 255, t);
        int g = lerp(c[0] >> 8 & 255, c[1] >> 8 & 255, t);
        int b = lerp(c[0] & 255, c[1] & 255, t);
        return r << 16 | g << 8 | b;
    }

    private static int lerp(int a, int b, float t) {
        return (int) (a + (b - a) * t);
    }

    public static long forcedTime() {
        return TIMES[Math.floorMod(data.time, TIMES.length)];
    }
}

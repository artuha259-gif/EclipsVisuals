package dev.eclips;

import java.util.*;

/** A toggleable feature with its settings. All modules are registered here. */
public class Module {
    public static final class Setting {
        public final String name; public final float min, max, def; public final boolean whole; public float value;
        Setting(String name, float def, float min, float max, boolean whole) {
            this.name = name; this.def = value = def; this.min = min; this.max = max; this.whole = whole;
        }
        public void set(float v) { v = Math.max(min, Math.min(max, v)); value = whole ? Math.round(v) : v; }
    }
    public static final List<Module> ALL = new ArrayList<>();
    public static final String[] CATEGORIES = {"HUD", "Particles", "World", "Trails", "Hand", "Utility", "Settings"};
    public final String name, category; public final boolean defaultOn; public boolean enabled;
    public final Map<String, Setting> settings = new LinkedHashMap<>();

    private Module(String category, String name, boolean on) {
        this.category = category; this.name = name; this.defaultOn = enabled = on; ALL.add(this);
    }
    private Module num(String n, float d, float a, float b) { settings.put(n, new Setting(n, d, a, b, false)); return this; }
    private Module whole(String n, int d, int a, int b) { settings.put(n, new Setting(n, d, a, b, true)); return this; }
    public float f(String n) { return settings.get(n).value; }
    public int i(String n) { return Math.round(f(n)); }
    /** ARGB from the module's Hue (and optional Alpha) settings. Hue 360 = rainbow. */
    public int color() {
        float h = f("Hue");
        h = h >= 360 ? (System.currentTimeMillis() % 4000) / 4000f : h / 360f;
        int a = settings.containsKey("Alpha") ? (int) (f("Alpha") * 255) : 255;
        return a << 24 | java.awt.Color.HSBtoRGB(h, .7f, 1f) & 0xFFFFFF;
    }

    public static final Module
        ISLAND = new Module("HUD", "Dynamic Island", true).num("X", .5f, 0, 1).num("Y", .02f, 0, 1).num("Scale", 1, .6f, 2).num("Alpha", .75f, .2f, 1),
        FPS = new Module("HUD", "FPS HUD", true).num("X", .01f, 0, 1).num("Y", .15f, 0, 1).whole("Hue", 210, 0, 360),
        CROSSHAIR = new Module("HUD", "Custom Crosshair", false).whole("Size", 5, 1, 15).whole("Gap", 2, 0, 10).whole("Hue", 200, 0, 360),
        PARTICLES = new Module("Particles", "World Particles", false).whole("Type", 0, 0, 7).whole("Count", 4, 1, 30)
            .num("Range", 12, 3, 32).num("Speed", .02f, 0, .2f).num("Size", 1, .3f, 3).whole("Hue", 260, 0, 360),
        TRAIL = new Module("Trails", "Player Trail", false).whole("Type", 0, 0, 5).whole("Density", 3, 1, 10).num("Size", 1, .3f, 3).whole("Hue", 360, 0, 360),
        HAT = new Module("Hand", "China Hat", false).num("Radius", .6f, .3f, 1.2f).num("Cone", .3f, .1f, .8f)
            .num("Offset", .02f, -.3f, .5f).num("Alpha", .65f, .1f, 1).whole("Hue", 230, 0, 360),
        HAND = new Module("Hand", "Custom Hand", false).num("X", 0, -1, 1).num("Y", 0, -1, 1).num("Z", 0, -1, 1)
            .num("Scale", 1, .3f, 2).num("RotX", 0, -180, 180).num("RotY", 0, -180, 180).num("RotZ", 0, -180, 180),
        TIME = new Module("World", "Custom Time", false).whole("Ticks", 13000, 0, 23999),
        WEATHER = new Module("World", "Custom Weather", false).num("Rain", 0, 0, 1),
        TINT = new Module("World", "Screen Tint", false).whole("Hue", 250, 0, 360).num("Alpha", .1f, 0, .4f),
        VIGNETTE = new Module("World", "Vignette", false).num("Alpha", .5f, .1f, 1),
        LOWFIRE = new Module("World", "Low Fire", false).num("Lower", .3f, 0, .6f),
        SWAP = new Module("Utility", "Item Swap", true).num("Cooldown", .25f, .1f, 2),
        THEME = new Module("Settings", "Theme", true).whole("Hue", 220, 0, 360).num("Alpha", .85f, .4f, 1).num("AnimSpeed", 1, .3f, 3);
}

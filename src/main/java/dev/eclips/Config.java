package dev.eclips;

import com.google.gson.*;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("eclipsvisuals.json");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Module m : Module.ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                m.settings.values().forEach(s -> { if (o.has(s.name)) s.set(o.get(s.name).getAsFloat()); });
            }
        } catch (Exception e) { System.err.println("[ECLIPS] Bad config: " + e); }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : Module.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            m.settings.values().forEach(s -> o.addProperty(s.name, s.value));
            root.add(m.name, o);
        }
        try { Files.writeString(FILE, root.toString()); }
        catch (Exception e) { System.err.println("[ECLIPS] Save failed: " + e); }
    }

    public static void reset() {
        for (Module m : Module.ALL) { m.enabled = m.defaultOn; m.settings.values().forEach(s -> s.value = s.def); }
        save();
    }
}

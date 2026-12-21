package dev.flake;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    /** Compatibility option: when true, combat modules only run in singleplayer. Default ON. */
    public static boolean singleplayerOnly = true;
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("flake-client.json");

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            JsonObject o = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (o.has("singleplayerOnly")) singleplayerOnly = o.get("singleplayerOnly").getAsBoolean();
            for (FModule m : FlakeClient.MODULES) {
                if (!o.has(m.name)) continue;
                JsonObject mo = o.getAsJsonObject(m.name);
                for (Setting s : m.settings) if (mo.has(s.name)) s.value = mo.get(s.name).getAsDouble();
            }
        } catch (Exception e) { System.err.println("[FLAKE] config load failed: " + e); }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("singleplayerOnly", singleplayerOnly);
            for (FModule m : FlakeClient.MODULES) {
                JsonObject mo = new JsonObject();
                for (Setting s : m.settings) mo.addProperty(s.name, s.value);
                o.add(m.name, mo);
            }
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(o));
        } catch (Exception e) { System.err.println("[FLAKE] config save failed: " + e); }
    }
}

package dev.pixy.capes.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** JSON config at .minecraft/config/pixycapes.json. Changes apply instantly (no restart). */
public final class PixyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pixycapes.json");
    private static PixyConfig instance = new PixyConfig();

    public boolean enabled = true;
    public String cape = CapeType.SHADOW.id;

    public static PixyConfig get() { return instance; }
    public CapeType capeType() { return CapeType.byId(cape); }
    public void setCape(CapeType t) { cape = t.id; save(); }
    public void setEnabled(boolean b) { enabled = b; save(); }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader r = Files.newBufferedReader(FILE)) {
                    PixyConfig c = GSON.fromJson(r, PixyConfig.class);
                    if (c != null) instance = c;
                }
            } else save();
        } catch (Exception e) {
            System.err.println("[PIXY Capes] Could not read config, using defaults: " + e);
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(instance, w);
        } catch (Exception e) {
            System.err.println("[PIXY Capes] Could not save config: " + e);
        }
    }
}

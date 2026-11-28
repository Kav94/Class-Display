// Class Display - Kav94
package com.kav94.class_display.config;

import com.kav94.class_display.ClassDisplayClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DisplaySettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static DisplaySettings current = new DisplaySettings();

    public boolean enabled = true;
    // vanilla hides your own nametag, this shows the badge above your head in 3rd person
    public boolean show_own_badge = true;
    public String no_class_icon = "class_display:textures/badge/no_class.png";
    public Map<String, String> icon_overrides = new LinkedHashMap<>();

    private DisplaySettings() {
    }

    public static DisplaySettings get() {
        return current;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("class_display.json");
    }

    public static void load() {
        Path path = file();
        if (Files.isRegularFile(path)) {
            try (Reader in = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                DisplaySettings read = GSON.fromJson(in, DisplaySettings.class);
                if (read != null) {
                    current = read;
                }
            } catch (Exception e) {
                ClassDisplayClient.LOG.warn("Could not read {}, using defaults", path, e);
            }
        }
        if (current.icon_overrides == null) {
            current.icon_overrides = new LinkedHashMap<>();
        }
        save();
    }

    private static void save() {
        Path path = file();
        try {
            Files.createDirectories(path.getParent());
            try (Writer out = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(current, out);
            }
        } catch (IOException e) {
            ClassDisplayClient.LOG.warn("Could not write {}", path, e);
        }
    }
}

package dev.nyx.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nyx.NyxClient;
import dev.nyx.gui.GuiState;
import dev.nyx.gui.WindowState;
import dev.nyx.module.Category;
import dev.nyx.module.Module;
import dev.nyx.module.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Saves/loads named profiles as JSON under .minecraft/config/nyx/. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("nyx");

    private Path file(String profile) {
        return dir.resolve(profile.replaceAll("[^a-zA-Z0-9_\\-]", "_") + ".json");
    }

    public boolean save(String profile) {
        JsonObject root = new JsonObject();

        JsonObject modules = new JsonObject();
        for (Module m : NyxClient.MODULES.all()) {
            JsonObject o = new JsonObject();
            if (m.isPersistent()) o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.getKey());
            JsonObject settings = new JsonObject();
            for (Setting<?> s : m.settings()) settings.add(s.name, s.save());
            o.add("settings", settings);
            modules.add(m.getName(), o);
        }
        root.add("modules", modules);

        JsonObject windows = new JsonObject();
        for (Category c : Category.values()) {
            WindowState w = GuiState.get(c);
            JsonObject o = new JsonObject();
            o.addProperty("x", w.x);
            o.addProperty("y", w.y);
            o.addProperty("w", w.w);
            o.addProperty("h", w.h);
            o.addProperty("open", w.open);
            windows.add(c.name(), o);
        }
        root.add("windows", windows);

        try {
            Files.createDirectories(dir);
            try (Writer w = Files.newBufferedWriter(file(profile), StandardCharsets.UTF_8)) {
                GSON.toJson(root, w);
            }
            return true;
        } catch (IOException e) {
            NyxClient.LOGGER.error("Failed to save profile {}", profile, e);
            return false;
        }
    }

    public boolean load(String profile) {
        Path f = file(profile);
        if (!Files.exists(f)) return false;
        try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(r);
            if (!parsed.isJsonObject()) return false;
            JsonObject root = parsed.getAsJsonObject();

            if (root.has("modules") && root.get("modules").isJsonObject()) {
                JsonObject modules = root.getAsJsonObject("modules");
                for (Module m : NyxClient.MODULES.all()) {
                    if (!modules.has(m.getName()) || !modules.get(m.getName()).isJsonObject()) continue;
                    JsonObject o = modules.getAsJsonObject(m.getName());
                    if (o.has("key")) m.setKey(o.get("key").getAsInt());
                    if (o.has("settings") && o.get("settings").isJsonObject()) {
                        JsonObject st = o.getAsJsonObject("settings");
                        for (Setting<?> s : m.settings()) if (st.has(s.name)) s.load(st.get(s.name));
                    }
                    if (m.isPersistent() && o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
                }
            }

            if (root.has("windows") && root.get("windows").isJsonObject()) {
                JsonObject windows = root.getAsJsonObject("windows");
                for (Category c : Category.values()) {
                    if (!windows.has(c.name())) continue;
                    JsonObject o = windows.getAsJsonObject(c.name());
                    WindowState w = GuiState.get(c);
                    if (o.has("x")) w.x = o.get("x").getAsFloat();
                    if (o.has("y")) w.y = o.get("y").getAsFloat();
                    if (o.has("w")) w.w = Math.max(WindowState.MIN_W, o.get("w").getAsFloat());
                    if (o.has("h")) w.h = Math.max(WindowState.MIN_H, o.get("h").getAsFloat());
                    if (o.has("open")) w.open = o.get("open").getAsBoolean();
                }
            }
            return true;
        } catch (Exception e) {
            NyxClient.LOGGER.error("Failed to load profile {}", profile, e);
            return false;
        }
    }

    public List<String> profiles() {
        List<String> out = new ArrayList<>();
        if (!Files.isDirectory(dir)) return out;
        try (Stream<Path> s = Files.list(dir)) {
            s.map(p -> p.getFileName().toString())
             .filter(n -> n.endsWith(".json"))
             .forEach(n -> out.add(n.substring(0, n.length() - 5)));
        } catch (IOException ignored) {}
        return out;
    }
}

package dev.nyx.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    public final List<String> modes;

    public ModeSetting(String name, String description, String def, String... modes) {
        super(name, description, def);
        this.modes = List.of(modes);
    }

    public boolean is(String mode) { return value.equalsIgnoreCase(mode); }
    public int index() { return Math.max(0, modes.indexOf(value)); }
    public void next() { value = modes.get((index() + 1) % modes.size()); }
    public void prev() { value = modes.get((index() - 1 + modes.size()) % modes.size()); }

    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) {
        if (e != null && e.isJsonPrimitive() && modes.contains(e.getAsString())) value = e.getAsString();
    }
}

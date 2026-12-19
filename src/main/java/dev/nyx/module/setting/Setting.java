package dev.nyx.module.setting;

import com.google.gson.JsonElement;

public abstract class Setting<T> {
    public final String name;
    public final String description;
    protected T value;
    private final T defaultValue;

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public T get() { return value; }
    public void set(T value) { this.value = value; }
    public void reset() { this.value = defaultValue; }

    public abstract JsonElement save();
    public abstract void load(JsonElement element);
}

package dev.nyx.module;

import dev.nyx.NyxClient;
import dev.nyx.event.ModuleToggleEvent;
import dev.nyx.module.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private record Subscription<E>(Class<E> type, Consumer<E> handler) {}

    private final String name;
    private final String description;
    private final Category category;
    private int key = -1;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();
    private final List<Subscription<?>> subscriptions = new ArrayList<>();

    // GUI animation state (0..1)
    public float toggleAnim;
    public float guiAnim;
    public boolean guiExpanded;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    /** Registers an event handler that is only active while this module is enabled. */
    protected <E> void listen(Class<E> type, Consumer<E> handler) {
        Subscription<E> s = new Subscription<>(type, handler);
        subscriptions.add(s);
        if (enabled) NyxClient.EVENTS.subscribe(type, handler);
    }

    private <E> void attach(Subscription<E> s) { NyxClient.EVENTS.subscribe(s.type(), s.handler()); }
    private <E> void detach(Subscription<E> s) { NyxClient.EVENTS.unsubscribe(s.type(), s.handler()); }

    public final void toggle() { setEnabled(!enabled); }

    public final void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) {
            for (Subscription<?> s : subscriptions) attach(s);
            onEnable();
        } else {
            for (Subscription<?> s : subscriptions) detach(s);
            onDisable();
        }
        NyxClient.EVENTS.post(new ModuleToggleEvent(this, value));
    }

    protected void onEnable() {}
    protected void onDisable() {}

    /** Whether the enabled state is written to / restored from configs. */
    public boolean isPersistent() { return true; }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public int getKey() { return key; }
    public void setKey(int key) { this.key = key; }
    public List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }
}

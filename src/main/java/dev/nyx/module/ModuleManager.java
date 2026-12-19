package dev.nyx.module;

import dev.nyx.module.impl.ClickGui;
import dev.nyx.module.impl.ModuleList;
import dev.nyx.module.impl.Sprint;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final List<Module> modules = new ArrayList<>();
    private final Map<Module, Boolean> held = new HashMap<>();

    public void init() {
        register(new ClickGui());
        register(new Sprint());
        register(new ModuleList());
        get(ModuleList.class).setEnabled(true); // default; configs may override
    }

    private void register(Module m) { modules.add(m); }

    public List<Module> all() { return modules; }

    public List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.getCategory() == c) out.add(m);
        return out;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (m.getClass() == type) return (T) m;
        throw new IllegalStateException("Module not registered: " + type.getName());
    }

    public Module byName(String name) {
        for (Module m : modules) if (m.getName().equalsIgnoreCase(name)) return m;
        return null;
    }

    /** Polls module keybinds. Edge-triggered; only fires while no screen is open. */
    public void pollKeys() {
        long window = mc.getWindow().getHandle();
        if (GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) != GLFW.GLFW_TRUE) return;
        for (Module m : modules) {
            int key = m.getKey();
            if (key < 0) { held.put(m, false); continue; }
            boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
            boolean was = held.getOrDefault(m, false);
            held.put(m, down);
            if (down && !was && mc.currentScreen == null) m.toggle();
        }
    }
}

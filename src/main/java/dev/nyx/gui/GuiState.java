package dev.nyx.gui;

import dev.nyx.module.Category;

import java.util.EnumMap;
import java.util.Map;

/** Persistent window layout for the ClickGUI (saved in configs). */
public final class GuiState {
    private static final Map<Category, WindowState> STATES = new EnumMap<>(Category.class);

    static {
        int i = 0;
        for (Category c : Category.values()) {
            WindowState s = new WindowState();
            s.x = 12 + i * 134;
            s.y = 14;
            STATES.put(c, s);
            i++;
        }
    }

    private GuiState() {}

    public static WindowState get(Category c) { return STATES.get(c); }
}

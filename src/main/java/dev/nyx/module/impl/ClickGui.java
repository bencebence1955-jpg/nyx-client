package dev.nyx.module.impl;

import dev.nyx.gui.ClickGuiScreen;
import dev.nyx.module.Category;
import dev.nyx.module.Module;
import dev.nyx.module.setting.BoolSetting;
import dev.nyx.module.setting.ModeSetting;
import dev.nyx.module.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

public final class ClickGui extends Module {
    private final ModeSetting accent = add(new ModeSetting("Accent", "Highlight color of the interface.",
            "Violet", "Violet", "Cyan", "Rose", "Emerald", "Amber"));
    public final BoolSetting dim = add(new BoolSetting("Dim background", "Darken the world behind the GUI.", true));
    public final NumberSetting speed = add(new NumberSetting("Animation speed", "How fast GUI animations play.", 12, 4, 30, 1));

    public ClickGui() {
        super("ClickGUI", "Opens the module window interface.", Category.RENDER);
        setKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    public int accentColor() {
        return switch (accent.get()) {
            case "Cyan" -> 0xFF22D3EE;
            case "Rose" -> 0xFFFB7185;
            case "Emerald" -> 0xFF34D399;
            case "Amber" -> 0xFFFBBF24;
            default -> 0xFF7C5CFF;
        };
    }

    @Override public boolean isPersistent() { return false; }

    @Override protected void onEnable() { mc.setScreen(new ClickGuiScreen()); }

    @Override protected void onDisable() {
        if (mc.currentScreen instanceof ClickGuiScreen s && !s.isClosing()) mc.setScreen(null);
    }
}

package dev.nyx.gui;

import dev.nyx.NyxClient;
import dev.nyx.module.Category;
import dev.nyx.module.Module;
import dev.nyx.module.impl.ClickGui;
import dev.nyx.util.Anim;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class ClickGuiScreen extends Screen {
    private final List<GuiWindow> windows = new ArrayList<>();
    private float open;
    private long last = System.nanoTime();
    private boolean closing;

    /** Module currently waiting for a key press to bind (null if none). */
    public Module bindTarget;
    /** Set by windows during render; drawn as a tooltip. */
    public String hoverText;

    public ClickGuiScreen() {
        super(Text.literal("Nyx"));
        for (Category c : Category.values()) windows.add(new GuiWindow(c));
    }

    public boolean isClosing() { return closing; }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1_000_000_000f);
        last = now;

        ClickGui cfg = NyxClient.MODULES.get(ClickGui.class);
        float rate = dt * cfg.speed.floatValue();
        open = Anim.approach(open, 1f, rate);
        float eased = 1f - (1f - open) * (1f - open);

        if (cfg.dim.get()) g.fill(0, 0, width, height, Theme.a(0xA0000000, eased));

        hoverText = null;
        for (GuiWindow w : windows) w.render(g, mouseX, mouseY, dt, eased, rate, this);

        if (hoverText != null) {
            int tw = textRenderer.getWidth(hoverText) + 8;
            int px = Math.min(mouseX + 10, width - tw - 2);
            int py = mouseY + 12;
            g.fill(px, py, px + tw, py + 13, 0xF00B0B0F);
            g.fill(px, py, px + 1, py + 13, Theme.accent());
            g.drawText(textRenderer, hoverText, px + 4, py + 3, Theme.TEXT, false);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        bindTarget = null;
        for (int i = windows.size() - 1; i >= 0; i--) {
            GuiWindow w = windows.get(i);
            if (w.mouseClicked(click.x(), click.y(), click.button(), this)) {
                windows.remove(i);
                windows.add(w); // bring to front
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        for (GuiWindow w : windows) w.mouseDragged(click.x(), click.y(), this);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        for (GuiWindow w : windows) w.mouseReleased();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        for (int i = windows.size() - 1; i >= 0; i--) {
            if (windows.get(i).mouseScrolled(mouseX, mouseY, vertical)) return true;
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (bindTarget != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) {
                bindTarget.setKey(-1);
            } else {
                bindTarget.setKey(key);
            }
            bindTarget = null;
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE || key == NyxClient.MODULES.get(ClickGui.class).getKey()) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        closing = true;
        ClickGui gui = NyxClient.MODULES.get(ClickGui.class);
        if (gui.isEnabled()) gui.setEnabled(false);
        NyxClient.CONFIG.save("default");
        super.removed();
    }
}

package dev.nyx.module.impl;

import dev.nyx.NyxClient;
import dev.nyx.event.Render2DEvent;
import dev.nyx.gui.Theme;
import dev.nyx.module.Category;
import dev.nyx.module.Module;
import dev.nyx.module.setting.BoolSetting;
import dev.nyx.module.setting.ModeSetting;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ModuleList extends Module {
    private final ModeSetting side = add(new ModeSetting("Side", "Which screen edge the list uses.", "Right", "Right", "Left"));
    private final BoolSetting shadow = add(new BoolSetting("Shadow", "Draw text with a shadow.", true));
    private final BoolSetting watermark = add(new BoolSetting("Watermark", "Show the client name in the corner.", true));

    public ModuleList() {
        super("ModuleList", "Shows enabled modules on the HUD.", Category.RENDER);
        listen(Render2DEvent.class, this::render);
    }

    private void render(Render2DEvent e) {
        if (mc.player == null || mc.options.hudHidden) return;
        DrawContext g = e.context;
        int sw = mc.getWindow().getScaledWidth();
        int accent = Theme.accent();
        boolean right = side.is("Right");

        if (watermark.get()) {
            String mark = NyxClient.NAME + " " + NyxClient.VERSION;
            g.drawText(mc.textRenderer, mark, right ? 4 : sw - mc.textRenderer.getWidth(mark) - 4, 4, accent, shadow.get());
        }

        List<Module> active = new ArrayList<>();
        for (Module m : NyxClient.MODULES.all()) if (m.isEnabled() && !(m instanceof ClickGui)) active.add(m);
        active.sort(Comparator.comparingInt((Module m) -> mc.textRenderer.getWidth(m.getName())).reversed());

        int y = right ? 4 : 16;
        for (Module m : active) {
            int tw = mc.textRenderer.getWidth(m.getName());
            int x = right ? sw - tw - 6 : 4;
            g.fill(x - 2, y - 1, x + tw + 2, y + 10, 0x90000000);
            g.fill(right ? sw - 2 : 0, y - 1, right ? sw : 2, y + 10, accent);
            g.drawText(mc.textRenderer, m.getName(), x, y, Theme.TEXT, shadow.get());
            y += 11;
        }
    }
}

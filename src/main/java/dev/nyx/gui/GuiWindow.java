package dev.nyx.gui;

import dev.nyx.NyxClient;
import dev.nyx.module.Category;
import dev.nyx.module.Module;
import dev.nyx.module.impl.ClickGui;
import dev.nyx.module.setting.BoolSetting;
import dev.nyx.module.setting.ModeSetting;
import dev.nyx.module.setting.NumberSetting;
import dev.nyx.module.setting.Setting;
import dev.nyx.util.Anim;
import dev.nyx.util.KeyNames;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** One draggable, resizable, scrollable, collapsible category window. */
public final class GuiWindow {
    static final int HEADER = 20, ROW = 17, SROW = 15, GRIP = 10;

    private enum Kind { MODULE, SETTING, BIND }
    private record Row(Kind kind, Module module, Setting<?> setting, int x, int y, int w, int h) {
        boolean hit(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final Category category;
    private final WindowState st;
    private final List<Row> rows = new ArrayList<>();

    private float openAnim;
    private float scroll;
    private boolean dragging, resizing;
    private float grabX, grabY;
    private Row sliderRow;
    private int lastX, lastY, lastW, lastH, bodyTop, bodyBottom;

    public GuiWindow(Category category) {
        this.category = category;
        this.st = GuiState.get(category);
        this.openAnim = st.open ? 1f : 0f;
    }

    private static void text(DrawContext g, String s, int x, int y, int color) {
        if ((color >>> 24) < 12) return; // vanilla treats near-zero alpha text as opaque
        g.drawText(MinecraftClient.getInstance().textRenderer, s, x, y, color, false);
    }

    private static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(s); }

    public void render(DrawContext g, int mx, int my, float dt, float alpha, float rate, ClickGuiScreen screen) {
        int accent = Theme.accent();
        openAnim = Anim.approach(openAnim, st.open ? 1f : 0f, rate);

        int x = Math.round(st.x), w = Math.round(st.w);
        int y = Math.round(st.y) + Math.round((1f - alpha) * -14f);
        int fullH = Math.round(st.h);
        int curH = HEADER + Math.round((fullH - HEADER) * openAnim);
        lastX = x; lastY = y; lastW = w; lastH = curH;
        bodyTop = y + HEADER;
        bodyBottom = y + curH;

        g.fill(x - 1, y - 1, x + w + 1, y + curH + 1, Theme.a(0x55000000, alpha));
        g.fill(x, y, x + w, y + curH, Theme.a(Theme.BG, alpha));
        g.fill(x, y, x + w, y + HEADER, Theme.a(Theme.HEADER, alpha));
        g.fill(x, y + HEADER - 1, x + w, y + HEADER, Theme.a(accent, alpha));
        text(g, category.displayName, x + 6, y + 6, Theme.a(Theme.TEXT, alpha));
        String ind = st.open ? "-" : "+";
        text(g, ind, x + w - 6 - width(ind), y + 6, Theme.a(Theme.DIM, alpha));

        rows.clear();
        if (openAnim > 0.02f) {
            g.enableScissor(x, bodyTop, x + w, bodyBottom);
            float cy = bodyTop - scroll;

            for (Module m : NyxClient.MODULES.byCategory(category)) {
                m.toggleAnim = Anim.approach(m.toggleAnim, m.isEnabled() ? 1f : 0f, rate);
                m.guiAnim = Anim.approach(m.guiAnim, m.guiExpanded ? 1f : 0f, rate);

                int ry = Math.round(cy);
                Row modRow = new Row(Kind.MODULE, m, null, x, ry, w, ROW);
                boolean inBody = my >= bodyTop && my < bodyBottom;
                boolean hov = inBody && modRow.hit(mx, my);
                if (hov) screen.hoverText = m.getDescription();

                int bg = Theme.mix(hov ? Theme.ROW_HOVER : Theme.ROW, Theme.mix(Theme.ROW, accent, 0.22f), m.toggleAnim);
                g.fill(x, ry, x + w, ry + ROW, Theme.a(bg, alpha));
                g.fill(x, ry, x + 2, ry + Math.round(ROW * m.toggleAnim), Theme.a(accent, alpha));
                text(g, m.getName(), x + 7, ry + 4, Theme.a(Theme.mix(Theme.DIM, Theme.TEXT, m.toggleAnim), alpha));
                String marker = m.guiExpanded ? "v" : ">";
                text(g, marker, x + w - 8 - width(marker), ry + 4, Theme.a(Theme.DIM, alpha));
                rows.add(modRow);
                cy += ROW;

                int total = (m.settings().size() + 1) * SROW;
                int vis = Math.round(total * m.guiAnim);
                if (vis > 0) {
                    int sy1 = Math.max(ry + ROW, bodyTop), sy2 = Math.min(ry + ROW + vis, bodyBottom);
                    if (sy2 > sy1) {
                        g.enableScissor(x, sy1, x + w, sy2);
                        int sy = ry + ROW;
                        boolean live = m.guiAnim > 0.95f;
                        for (Setting<?> s : m.settings()) {
                            Row r = new Row(Kind.SETTING, m, s, x, sy, w, SROW);
                            drawSetting(g, r, mx, my, alpha, accent, inBody, screen);
                            if (live) rows.add(r);
                            sy += SROW;
                        }
                        Row bind = new Row(Kind.BIND, m, null, x, sy, w, SROW);
                        drawBind(g, bind, mx, my, alpha, accent, inBody, screen);
                        if (live) rows.add(bind);
                        g.disableScissor();
                    }
                }
                cy += vis;
            }
            g.disableScissor();

            float contentH = cy + scroll - bodyTop;
            float maxScroll = Math.max(0f, contentH - (curH - HEADER));
            scroll = Math.max(0f, Math.min(maxScroll, scroll));

            if (openAnim > 0.9f) {
                int gx = x + w - 3, gy = y + curH - 3;
                int c = Theme.a(Theme.DIM, alpha);
                g.fill(gx - 1, gy - 1, gx, gy, c);
                g.fill(gx - 4, gy - 1, gx - 3, gy, c);
                g.fill(gx - 1, gy - 4, gx, gy - 3, c);
            }
        }
    }

    private void drawSetting(DrawContext g, Row r, int mx, int my, float alpha, int accent, boolean inBody, ClickGuiScreen screen) {
        boolean hov = inBody && r.hit(mx, my);
        if (hov) screen.hoverText = r.setting().description;
        g.fill(r.x(), r.y(), r.x() + r.w(), r.y() + r.h(), Theme.a(hov ? Theme.ROW_HOVER : Theme.SETTING, alpha));
        Setting<?> s = r.setting();
        int tx = r.x() + 8;
        if (s instanceof BoolSetting b) {
            text(g, s.name, tx, r.y() + 3, Theme.a(Theme.TEXT, alpha));
            int bx = r.x() + r.w() - 14, by = r.y() + 3;
            g.fill(bx, by, bx + 9, by + 9, Theme.a(0xFF2A2A35, alpha));
            if (b.get()) g.fill(bx + 2, by + 2, bx + 7, by + 7, Theme.a(accent, alpha));
        } else if (s instanceof NumberSetting n) {
            int fillW = Math.round((r.w() - 8) * (float) n.fraction());
            g.fill(r.x() + 4, r.y() + r.h() - 3, r.x() + r.w() - 4, r.y() + r.h() - 1, Theme.a(0xFF2A2A35, alpha));
            g.fill(r.x() + 4, r.y() + r.h() - 3, r.x() + 4 + fillW, r.y() + r.h() - 1, Theme.a(accent, alpha));
            String v = n.step >= 1 ? String.valueOf(n.intValue()) : String.format(Locale.ROOT, "%.2f", n.get());
            text(g, s.name, tx, r.y() + 2, Theme.a(Theme.TEXT, alpha));
            text(g, v, r.x() + r.w() - 6 - width(v), r.y() + 2, Theme.a(Theme.DIM, alpha));
        } else if (s instanceof ModeSetting md) {
            text(g, s.name, tx, r.y() + 3, Theme.a(Theme.TEXT, alpha));
            text(g, md.get(), r.x() + r.w() - 6 - width(md.get()), r.y() + 3, Theme.a(accent, alpha));
        }
    }

    private void drawBind(DrawContext g, Row r, int mx, int my, float alpha, int accent, boolean inBody, ClickGuiScreen screen) {
        boolean hov = inBody && r.hit(mx, my);
        if (hov) screen.hoverText = "Click, then press a key. ESC / Backspace clears the bind.";
        g.fill(r.x(), r.y(), r.x() + r.w(), r.y() + r.h(), Theme.a(hov ? Theme.ROW_HOVER : Theme.SETTING, alpha));
        boolean listening = screen.bindTarget == r.module();
        String v = listening ? "..." : KeyNames.name(r.module().getKey());
        text(g, "Bind", r.x() + 8, r.y() + 3, Theme.a(Theme.TEXT, alpha));
        text(g, "[" + v + "]", r.x() + r.w() - 6 - width("[" + v + "]"), r.y() + 3,
                Theme.a(listening ? accent : Theme.DIM, alpha));
    }

    public boolean contains(double mx, double my) {
        return mx >= lastX && mx < lastX + lastW && my >= lastY && my < lastY + lastH;
    }

    public boolean mouseClicked(double mx, double my, int button, ClickGuiScreen screen) {
        if (!contains(mx, my)) return false;

        if (my < lastY + HEADER) {
            if (button == 0) {
                dragging = true;
                grabX = (float) (mx - st.x);
                grabY = (float) (my - st.y);
            } else if (button == 1) {
                st.open = !st.open;
            }
            return true;
        }

        if (button == 0 && st.open && mx >= lastX + lastW - GRIP && my >= lastY + lastH - GRIP) {
            resizing = true;
            return true;
        }

        if (my < bodyTop || my >= bodyBottom) return true;
        for (Row r : rows) {
            if (!r.hit(mx, my)) continue;
            switch (r.kind()) {
                case MODULE -> {
                    Module m = r.module();
                    if (button == 0) {
                        if (m instanceof ClickGui) screen.close(); else m.toggle();
                    } else if (button == 1) {
                        m.guiExpanded = !m.guiExpanded;
                    }
                }
                case BIND -> { if (button == 0) screen.bindTarget = r.module(); }
                case SETTING -> {
                    Setting<?> s = r.setting();
                    if (s instanceof BoolSetting b && button == 0) b.toggle();
                    else if (s instanceof ModeSetting md) { if (button == 0) md.next(); else if (button == 1) md.prev(); }
                    else if (s instanceof NumberSetting && button == 0) { sliderRow = r; updateSlider(mx); }
                }
            }
            break;
        }
        return true;
    }

    private void updateSlider(double mx) {
        if (sliderRow == null || !(sliderRow.setting() instanceof NumberSetting n)) return;
        double frac = (mx - (sliderRow.x() + 4)) / (double) (sliderRow.w() - 8);
        frac = Math.max(0, Math.min(1, frac));
        n.set(n.min + frac * (n.max - n.min));
    }

    public void mouseDragged(double mx, double my, ClickGuiScreen screen) {
        if (dragging) {
            st.x = Math.max(0, Math.min(screen.width - 30, (float) mx - grabX));
            st.y = Math.max(0, Math.min(screen.height - HEADER, (float) my - grabY));
        } else if (resizing) {
            st.w = Math.max(WindowState.MIN_W, (float) (mx - st.x));
            st.h = Math.max(WindowState.MIN_H, (float) (my - st.y));
        } else if (sliderRow != null) {
            updateSlider(mx);
        }
    }

    public void mouseReleased() { dragging = false; resizing = false; sliderRow = null; }

    public boolean mouseScrolled(double mx, double my, double vAmount) {
        if (!contains(mx, my)) return false;
        scroll -= (float) vAmount * 14f;
        return true;
    }
}

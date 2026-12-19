package dev.nyx.gui;

import dev.nyx.NyxClient;
import dev.nyx.module.impl.ClickGui;

public final class Theme {
    private Theme() {}

    public static final int BG = 0xF0121216;
    public static final int HEADER = 0xFF18181F;
    public static final int ROW = 0xFF1A1A22;
    public static final int ROW_HOVER = 0xFF23232D;
    public static final int SETTING = 0xFF15151B;
    public static final int TEXT = 0xFFECECF4;
    public static final int DIM = 0xFF8B8B9C;

    public static int accent() { return NyxClient.MODULES.get(ClickGui.class).accentColor(); }

    /** Multiplies the alpha channel of an ARGB colour. */
    public static int a(int argb, float alpha) {
        int al = (int) ((argb >>> 24) * Math.max(0f, Math.min(1f, alpha)));
        return (al << 24) | (argb & 0xFFFFFF);
    }

    public static int mix(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (((c1 >>> 24) & 255) * (1 - t) + ((c2 >>> 24) & 255) * t);
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}

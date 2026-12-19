package dev.nyx.util;

public final class Anim {
    private Anim() {}

    /** Exponential smoothing step. rate = deltaSeconds * speed. */
    public static float approach(float current, float target, float rate) {
        float r = Math.min(1f, Math.max(0f, rate));
        float next = current + (target - current) * r;
        return Math.abs(target - next) < 0.001f ? target : next;
    }
}

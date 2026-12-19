package dev.nyx.event;

import net.minecraft.client.gui.DrawContext;

/** Posted every frame while the in-game HUD is rendered. */
public final class Render2DEvent extends Event {
    public final DrawContext context;
    public final float tickDelta;
    public Render2DEvent(DrawContext context, float tickDelta) {
        this.context = context;
        this.tickDelta = tickDelta;
    }
}

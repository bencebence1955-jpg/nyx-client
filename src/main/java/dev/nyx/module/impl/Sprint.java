package dev.nyx.module.impl;

import dev.nyx.event.TickEvent;
import dev.nyx.module.Category;
import dev.nyx.module.Module;
import dev.nyx.module.setting.BoolSetting;

public final class Sprint extends Module {
    private final BoolSetting hungerCheck = add(new BoolSetting("Hunger check",
            "Only sprint when food level allows it (vanilla rule).", true));

    public Sprint() {
        super("Sprint", "Automatically sprints while moving forward.", Category.MOVEMENT);
        listen(TickEvent.class, e -> {
            if (mc.player == null || mc.world == null) return;
            if (!mc.options.forwardKey.isPressed()) return;
            if (mc.player.isSneaking() || mc.player.horizontalCollision) return;
            if (hungerCheck.get() && mc.player.getHungerManager().getFoodLevel() <= 6) return;
            mc.player.setSprinting(true);
        });
    }
}

package dev.nyx;

import dev.nyx.config.ConfigManager;
import dev.nyx.event.EventBus;
import dev.nyx.event.Render2DEvent;
import dev.nyx.event.TickEvent;
import dev.nyx.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NyxClient implements ClientModInitializer {
    public static final String NAME = "Nyx";
    public static final String VERSION = "0.1.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    public static final EventBus EVENTS = new EventBus();
    public static ModuleManager MODULES;
    public static ConfigManager CONFIG;

    @Override
    public void onInitializeClient() {
        MODULES = new ModuleManager();
        CONFIG = new ConfigManager();
        MODULES.init();
        CONFIG.load("default");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MODULES.pollKeys();
            EVENTS.post(new TickEvent());
        });

        HudElementRegistry.addLast(Identifier.of("nyx", "hud"),
                (context, tickCounter) -> EVENTS.post(new Render2DEvent(context, tickCounter.getTickProgress(false))));

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> CONFIG.save("default"));
        LOGGER.info("{} {} initialised with {} modules", NAME, VERSION, MODULES.all().size());
    }
}

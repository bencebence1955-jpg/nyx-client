package dev.nyx.event;

import dev.nyx.NyxClient;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Minimal type-keyed event bus. Handlers are plain lambdas and are removed by identity. */
public final class EventBus {
    private record Handler(Consumer<?> original, Consumer<Object> invoker) {}

    private final Map<Class<?>, List<Handler>> handlers = new ConcurrentHashMap<>();

    public <E> void subscribe(Class<E> type, Consumer<E> handler) {
        handlers.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>())
                .add(new Handler(handler, o -> handler.accept(type.cast(o))));
    }

    public <E> void unsubscribe(Class<E> type, Consumer<E> handler) {
        List<Handler> list = handlers.get(type);
        if (list != null) list.removeIf(h -> h.original() == handler);
    }

    public <E extends Event> E post(E event) {
        List<Handler> list = handlers.get(event.getClass());
        if (list == null) return event;
        for (Handler h : list) {
            try {
                h.invoker().accept(event);
            } catch (Throwable t) {
                NyxClient.LOGGER.error("Event handler failed for {}", event.getClass().getSimpleName(), t);
            }
        }
        return event;
    }
}

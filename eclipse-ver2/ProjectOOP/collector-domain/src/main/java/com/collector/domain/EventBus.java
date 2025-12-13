package com.collector.domain;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Core EventBus - NO JavaFX dependency.
 * Thread-safe. Handlers run on the calling thread.
 */
public class EventBus {

    private static EventBus instance;

    private final Map<EventType, List<Consumer<Object>>> subscribers =
            new ConcurrentHashMap<>();

    private EventBus() {}

    public static synchronized EventBus getInstance() {
        if (instance == null) {
            instance = new EventBus();
        }
        return instance;
    }

    public void subscribe(EventType eventType, Consumer<Object> handler) {
        subscribers.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>())
                   .add(handler);
    }

    public void unsubscribe(EventType eventType, Consumer<Object> handler) {
        List<Consumer<Object>> handlers = subscribers.get(eventType);
        if (handlers != null) {
            handlers.remove(handler);
        }
    }

    /** Publish event: handlers run on the SAME thread that calls publish() */
    public void publish(EventType eventType, Object data) {
        List<Consumer<Object>> handlers = subscribers.get(eventType);
        if (handlers == null) return;

        for (Consumer<Object> handler : handlers) {
            try {
                handler.accept(data);
            } catch (Exception e) {
                System.err.println("Error handling event " + eventType + ": " + e.getMessage());
            }
        }
    }

    public void clear() {
        subscribers.clear();
    }
}

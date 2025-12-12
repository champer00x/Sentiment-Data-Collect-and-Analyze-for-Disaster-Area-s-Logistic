package com.collector.UI;

import com.collector.domain.EventBus;
import com.collector.domain.EventType;
import javafx.application.Platform;

import java.util.function.Consumer;

/**
 * UI adapter: subscribe/publish always marshaled to JavaFX Application Thread.
 */
public class FxEventBus {

    private final EventBus core;

    public FxEventBus(EventBus core) {
        this.core = core;
    }

    public void subscribeFx(EventType type, Consumer<Object> handler) {
        core.subscribe(type, data -> Platform.runLater(() -> handler.accept(data)));
    }

    public void publishFx(EventType type, Object data) {
        Platform.runLater(() -> core.publish(type, data));
    }

    /** Sometimes ML/background wants to publish without forcing FX thread */
    public void publishDirect(EventType type, Object data) {
        core.publish(type, data);
    }
}

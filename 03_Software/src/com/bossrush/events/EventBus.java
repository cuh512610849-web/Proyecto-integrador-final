package com.bossrush.events;

import java.util.ArrayList;
import java.util.List;

/** Sujeto del patrón Observer: desacopla el mundo de juego de la persistencia y la interfaz. */
public final class EventBus {
    private final List<GameListener> listeners = new ArrayList<>();

    public void subscribe(GameListener listener) {
        listeners.add(listener);
    }

    public void publish(GameEvent event, Object data) {
        for (GameListener l : new ArrayList<>(listeners)) {
            l.onEvent(event, data);
        }
    }

    public int listenerCount() {
        return listeners.size();
    }
}

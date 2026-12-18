package com.bossrush.events;

/** Observador de eventos del juego. */
@FunctionalInterface
public interface GameListener {
    void onEvent(GameEvent event, Object data);
}

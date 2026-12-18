package com.bossrush.events;

import java.util.ArrayDeque;
import java.util.Deque;

/** Observador que conserva los últimos mensajes para mostrarlos en el HUD. */
public final class EventLog implements GameListener {
    private static final int MAX = 4;
    private final Deque<String> messages = new ArrayDeque<>();

    @Override
    public void onEvent(GameEvent event, Object data) {
        String text = switch (event) {
            case BOSS_SPAWNED -> "Aparece " + data;
            case BOSS_FORM_CHANGED -> "La sombra muta: " + data;
            case BOSS_DEFEATED -> "Jefe derrotado";
            case PLAYER_HIT -> "Ember recibe dano";
            case RUN_ENDED -> "Fin de la partida";
            default -> null;
        };
        if (text != null) {
            messages.addLast(text);
            while (messages.size() > MAX) {
                messages.removeFirst();
            }
        }
    }

    public String[] lines() {
        return messages.toArray(new String[0]);
    }
}

package com.bossrush.core;

/** Estado de entrada independiente de Swing (permite pruebas sin interfaz gráfica). */
public final class InputState {
    public boolean up, down, left, right;
    public boolean attackPressed, dashPressed, startPressed, pausePressed;

    /** Limpia las entradas de tipo "flanco" (una sola vez por pulsación). */
    public void clearEdges() {
        attackPressed = false;
        dashPressed = false;
        startPressed = false;
        pausePressed = false;
    }
}

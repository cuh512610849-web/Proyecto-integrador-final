package com.bossrush.core;

/** Constantes globales del juego (resolución interna, arena y reglas base). */
public final class GameConfig {
    private GameConfig() { }

    public static final String VERSION = "1.0.0";
    public static final String TITLE = "Ember: Boss Rush de Sombras";

    /** Resolución interna pixel art; la ventana la escala por SCALE. */
    public static final int WIDTH = 320;
    public static final int HEIGHT = 180;
    public static final int SCALE = 3;

    public static final double ARENA_LEFT = 8;
    public static final double ARENA_TOP = 28;
    public static final double ARENA_RIGHT = 312;
    public static final double ARENA_BOTTOM = 172;

    public static final int PLAYER_MAX_HP = 5;
    public static final int HEAL_BETWEEN_BOSSES = 2;
    public static final double SWORD_DAMAGE = 2.0;
    public static final double INTRO_SECONDS = 2.0;
    public static final double BOSS_DOWN_SECONDS = 2.0;
    public static final double STEP = 1.0 / 60.0;
    public static final int MAX_MINIONS = 5;
}

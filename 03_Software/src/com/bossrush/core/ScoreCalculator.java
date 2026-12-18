package com.bossrush.core;

/** Cálculo puro y determinista del puntaje de una partida (RF-09). */
public final class ScoreCalculator {
    private ScoreCalculator() { }

    public static int compute(int bossesDefeated, int hitsTaken, double seconds, boolean victory) {
        int score = bossesDefeated * 1000 - hitsTaken * 75;
        if (victory) {
            score += 1500 + Math.max(0, 900 - (int) seconds) * 2;
        }
        return Math.max(0, score);
    }
}

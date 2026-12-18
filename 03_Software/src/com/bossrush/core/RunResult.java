package com.bossrush.core;

/** Resultado inmutable de una partida terminada. */
public record RunResult(String playerName, boolean victory, int bossesDefeated, int hitsTaken, double seconds, int score) { }

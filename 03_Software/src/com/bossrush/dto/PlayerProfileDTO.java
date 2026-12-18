package com.bossrush.dto;

/** DTO de lectura del perfil: solo datos seguros para la interfaz (sin campo de integridad). */
public record PlayerProfileDTO(String name, int runs, int victories, int bestScore, double bestTimeSeconds) { }

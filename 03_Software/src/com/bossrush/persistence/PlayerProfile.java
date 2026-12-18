package com.bossrush.persistence;

/** Entidad de dominio del perfil. El campo integrity es interno y nunca sale de la capa de negocio. */
public class PlayerProfile {
    public final String name;
    public int runs;
    public int victories;
    public int bestScore;
    public double bestTimeSeconds;
    public String integrity = "";

    public PlayerProfile(String name) {
        this.name = name;
    }
}

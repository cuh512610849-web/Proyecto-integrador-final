package com.bossrush.model;

/** Entidad circular posicionada en la arena (coordenadas en píxeles internos). */
public abstract class Entity {
    public double x;
    public double y;
    public double radius;

    protected Entity(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public double distanceTo(Entity other) {
        return Math.hypot(other.x - x, other.y - y);
    }

    public boolean overlaps(Entity other) {
        return distanceTo(other) < radius + other.radius;
    }
}

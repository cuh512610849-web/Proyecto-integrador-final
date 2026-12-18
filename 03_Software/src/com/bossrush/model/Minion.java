package com.bossrush.model;

/** Slime menor invocado por los jefes: persigue lentamente al jugador. */
public class Minion extends Entity {
    public static final double SPEED = 26;
    public double hp = 2;

    public Minion(double x, double y) {
        super(x, y, 5);
    }

    public void update(double dt, Entity target) {
        double dx = target.x - x;
        double dy = target.y - y;
        double d = Math.hypot(dx, dy);
        if (d > 0.001) {
            x += dx / d * SPEED * dt;
            y += dy / d * SPEED * dt;
        }
    }

    public boolean damage(double amount) {
        hp -= amount;
        return true;
    }

    public boolean isDead() {
        return hp <= 0;
    }
}

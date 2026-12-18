package com.bossrush.model;

import com.bossrush.core.GameConfig;

/** Proyectil de sombra o slime disparado por un jefe. */
public class Projectile extends Entity {
    public double vx;
    public double vy;
    public double life = 6.0;
    public final int damage = 1;

    public Projectile(double x, double y, double angle, double speed) {
        super(x, y, 2.5);
        this.vx = Math.cos(angle) * speed;
        this.vy = Math.sin(angle) * speed;
    }

    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        life -= dt;
    }

    public boolean isExpired() {
        return life <= 0 || x < GameConfig.ARENA_LEFT - 6 || x > GameConfig.ARENA_RIGHT + 6
                || y < GameConfig.ARENA_TOP - 6 || y > GameConfig.ARENA_BOTTOM + 6;
    }
}

package com.bossrush.model;

import com.bossrush.core.GameConfig;
import com.bossrush.core.InputState;

/** Ember, el príncipe: movimiento, esquiva (dash), espada e invulnerabilidad temporal. */
public class Player extends Entity {
    public static final double SPEED = 72;
    public static final double DASH_SPEED = 230;
    public static final double DASH_TIME = 0.16;
    public static final double DASH_COOLDOWN = 0.7;
    public static final double ATTACK_TIME = 0.18;
    public static final double ATTACK_COOLDOWN = 0.32;
    public static final double INVULN_TIME = 1.0;
    public static final double SWORD_REACH = 14;
    public static final double SWORD_RADIUS = 15;

    public final String name;
    public int hp = GameConfig.PLAYER_MAX_HP;
    public double facingX = 0;
    public double facingY = 1;
    public boolean moving;

    private double attackTimer;
    private double attackCooldown;
    private double dashTimer;
    private double dashCooldown;
    private double invulnTimer;
    private double dashDx;
    private double dashDy;
    private boolean swingConsumed = true;

    public Player(String name, double x, double y) {
        super(x, y, 5);
        this.name = name;
    }

    public void update(double dt, InputState in) {
        attackTimer = Math.max(0, attackTimer - dt);
        attackCooldown = Math.max(0, attackCooldown - dt);
        dashTimer = Math.max(0, dashTimer - dt);
        dashCooldown = Math.max(0, dashCooldown - dt);
        invulnTimer = Math.max(0, invulnTimer - dt);

        double mx = (in.right ? 1 : 0) - (in.left ? 1 : 0);
        double my = (in.down ? 1 : 0) - (in.up ? 1 : 0);
        double len = Math.hypot(mx, my);
        moving = len > 0;
        if (moving) {
            mx /= len;
            my /= len;
            facingX = mx;
            facingY = my;
        }
        if (in.dashPressed && dashCooldown <= 0 && dashTimer <= 0) {
            dashDx = moving ? mx : facingX;
            dashDy = moving ? my : facingY;
            dashTimer = DASH_TIME;
            dashCooldown = DASH_COOLDOWN;
        }
        if (dashTimer > 0) {
            x += dashDx * DASH_SPEED * dt;
            y += dashDy * DASH_SPEED * dt;
        } else {
            x += mx * SPEED * dt;
            y += my * SPEED * dt;
        }
        if (in.attackPressed && attackCooldown <= 0 && attackTimer <= 0 && dashTimer <= 0) {
            attackTimer = ATTACK_TIME;
            attackCooldown = ATTACK_COOLDOWN;
            swingConsumed = false;
        }
        x = Math.max(GameConfig.ARENA_LEFT + radius, Math.min(GameConfig.ARENA_RIGHT - radius, x));
        y = Math.max(GameConfig.ARENA_TOP + radius, Math.min(GameConfig.ARENA_BOTTOM - radius, y));
    }

    public boolean isAttacking() {
        return attackTimer > 0;
    }

    public boolean isDashing() {
        return dashTimer > 0;
    }

    public boolean isInvulnerable() {
        return invulnTimer > 0 || dashTimer > 0;
    }

    /** Verdadero solo una vez por golpe de espada; el mundo resuelve los impactos en ese instante. */
    public boolean consumeSwing() {
        if (attackTimer > 0 && !swingConsumed) {
            swingConsumed = true;
            return true;
        }
        return false;
    }

    public double swordX() {
        return x + facingX * SWORD_REACH;
    }

    public double swordY() {
        return y + facingY * SWORD_REACH;
    }

    public double attackProgress() {
        return 1.0 - attackTimer / ATTACK_TIME;
    }

    /** Aplica daño si no hay invulnerabilidad; devuelve si el daño se aplicó. */
    public boolean takeDamage(int amount) {
        if (isInvulnerable() || hp <= 0) {
            return false;
        }
        hp = Math.max(0, hp - amount);
        invulnTimer = INVULN_TIME;
        return true;
    }

    public void heal(int amount) {
        hp = Math.min(GameConfig.PLAYER_MAX_HP, hp + amount);
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean isBlinking() {
        return invulnTimer > 0 && dashTimer <= 0 && ((int) (invulnTimer * 20)) % 2 == 0;
    }
}

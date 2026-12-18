package com.bossrush.boss;

import com.bossrush.core.GameConfig;
import com.bossrush.model.Entity;

/** Catálogo de estrategias de ataque concretas. */
public final class AttackPatterns {
    private AttackPatterns() { }

    /** Abanico de disparos dirigidos al jugador. */
    public static AttackPattern aimed(int count, double spread, double speed) {
        return (boss, ctx) -> {
            Entity t = ctx.target();
            double base = Math.atan2(t.y - boss.y, t.x - boss.x);
            for (int i = 0; i < count; i++) {
                double off = count == 1 ? 0 : (i - (count - 1) / 2.0) * spread;
                ctx.spawnProjectile(boss.x, boss.y, base + off, speed);
            }
        };
    }

    /** Anillo de proyectiles en todas direcciones. */
    public static AttackPattern radial(int count, double speed) {
        return (boss, ctx) -> {
            for (int i = 0; i < count; i++) {
                ctx.spawnProjectile(boss.x, boss.y, i * 2 * Math.PI / count, speed);
            }
        };
    }

    /** Anillo que rota un poco en cada ejecución (espiral). */
    public static AttackPattern spiral(int count, double speed) {
        double[] angle = {0};
        return (boss, ctx) -> {
            angle[0] += 0.4;
            for (int i = 0; i < count; i++) {
                ctx.spawnProjectile(boss.x, boss.y, angle[0] + i * 2 * Math.PI / count, speed);
            }
        };
    }

    /** Embestida en línea recta hacia el jugador. */
    public static AttackPattern dash(double speed, double seconds) {
        return (boss, ctx) -> {
            Entity t = ctx.target();
            double dx = t.x - boss.x;
            double dy = t.y - boss.y;
            double d = Math.max(1, Math.hypot(dx, dy));
            boss.startDash(dx / d * speed, dy / d * speed, seconds);
        };
    }

    /** Invoca slimes menores junto al jefe. */
    public static AttackPattern summon(int count) {
        return (boss, ctx) -> {
            for (int i = 0; i < count; i++) {
                ctx.spawnMinion(boss.x + (i == 0 ? -8 : 8), boss.y + 8);
            }
        };
    }

    /** Se teletransporta lejos del jugador y dispara un abanico. */
    public static AttackPattern teleportShot(int count, double spread, double speed) {
        AttackPattern shot = aimed(count, spread, speed);
        return (boss, ctx) -> {
            Entity t = ctx.target();
            for (int i = 0; i < 10; i++) {
                double nx = GameConfig.ARENA_LEFT + 20 + ctx.random().nextDouble() * (GameConfig.ARENA_RIGHT - GameConfig.ARENA_LEFT - 40);
                double ny = GameConfig.ARENA_TOP + 20 + ctx.random().nextDouble() * (GameConfig.ARENA_BOTTOM - GameConfig.ARENA_TOP - 40);
                if (Math.hypot(nx - t.x, ny - t.y) >= 60) {
                    boss.x = nx;
                    boss.y = ny;
                    break;
                }
            }
            shot.execute(boss, ctx);
        };
    }
}

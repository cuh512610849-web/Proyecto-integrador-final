package com.bossrush.boss;

/** Estrategia de ataque de un jefe (patrón Strategy). */
@FunctionalInterface
public interface AttackPattern {
    void execute(Boss boss, BossContext ctx);
}

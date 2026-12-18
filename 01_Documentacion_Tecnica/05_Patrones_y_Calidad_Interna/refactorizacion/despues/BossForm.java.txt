package com.bossrush.boss;

import com.bossrush.core.FormKind;

/** Estado de apariencia/comportamiento de un jefe (patrón State). */
public interface BossForm {
    FormKind kind();

    /** Se invoca al entrar en la forma. */
    void enter(Boss boss);

    /** Movimiento e intangibilidad propios de la forma (no se invoca durante una embestida). */
    void update(Boss boss, BossContext ctx, double dt);

    double radiusScale();

    double attackInterval();

    /** Siguiente estrategia de ataque del ciclo de esta forma. */
    AttackPattern nextPattern();
}

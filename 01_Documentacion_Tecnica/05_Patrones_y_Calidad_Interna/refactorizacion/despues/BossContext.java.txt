package com.bossrush.boss;

import com.bossrush.events.GameEvent;
import com.bossrush.model.Entity;
import java.util.Random;

/** Servicios que el mundo ofrece a un jefe (inversión de dependencias: el jefe no conoce a World). */
public interface BossContext {
    Entity target();

    Random random();

    void spawnProjectile(double x, double y, double angle, double speed);

    void spawnMinion(double x, double y);

    void announce(GameEvent event, Object data);
}

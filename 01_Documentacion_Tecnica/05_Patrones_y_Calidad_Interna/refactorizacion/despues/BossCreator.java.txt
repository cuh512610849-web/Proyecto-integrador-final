package com.bossrush.boss;

/** Creador abstracto del patrón Factory Method: cada implementación construye un jefe concreto. */
@FunctionalInterface
public interface BossCreator {
    Boss create();
}

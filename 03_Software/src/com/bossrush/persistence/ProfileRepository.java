package com.bossrush.persistence;

import java.util.Optional;

/** Puerto de persistencia de perfiles (permite sustituir el almacenamiento sin tocar el juego). */
public interface ProfileRepository {
    Optional<PlayerProfile> find(String name);

    void save(PlayerProfile profile);
}

package com.bossrush.boss;

import java.util.List;

/** Lista ordenada de jefes de la partida; delega la construcción en los creadores (Factory Method). */
public class BossRoster {
    private final List<BossCreator> creators = List.of(
            new BossCreators.SombraErrante(),
            new BossCreators.MasaUmbria(),
            new BossCreators.VeloDelEco(),
            new BossCreators.HidraSombria(),
            new BossCreators.ReyInforme());

    public int size() {
        return creators.size();
    }

    public Boss create(int index) {
        if (index < 0 || index >= creators.size()) {
            throw new IllegalArgumentException("Jefe inexistente: " + index);
        }
        return creators.get(index).create();
    }
}

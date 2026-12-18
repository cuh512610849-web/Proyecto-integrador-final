package com.bossrush.boss;

import static com.bossrush.boss.AttackPatterns.aimed;
import static com.bossrush.boss.AttackPatterns.dash;
import static com.bossrush.boss.AttackPatterns.radial;
import static com.bossrush.boss.AttackPatterns.spiral;
import static com.bossrush.boss.AttackPatterns.summon;
import static com.bossrush.boss.AttackPatterns.teleportShot;

import com.bossrush.core.FormKind;
import java.util.List;

/** Creadores concretos de los cinco jefes (datos de diseño: vida, radio, formas y ataques). */
public final class BossCreators {
    private BossCreators() { }

    /** Jefe 1: sombra errante que muta a slime al 50 % de vida. */
    public static final class SombraErrante implements BossCreator {
        @Override
        public Boss create() {
            return new Boss(0, "Sombra Errante", 24, 14, FormKind.SOMBRA, 0.5, 0,
                    new SombraForm(1.6, List.of(aimed(1, 0, 80), dash(150, 0.45))),
                    new SlimeForm(2.0, List.of(aimed(3, 0.3, 80), summon(1))));
        }
    }

    /** Jefe 2: masa umbría, nace como slime y se disuelve en sombra. */
    public static final class MasaUmbria implements BossCreator {
        @Override
        public Boss create() {
            return new Boss(1, "Masa Umbria", 32, 16, FormKind.SLIME, 0.5, 0,
                    new SombraForm(1.3, List.of(aimed(3, 0.3, 85), dash(150, 0.45))),
                    new SlimeForm(2.2, List.of(radial(8, 65), summon(2))));
        }
    }

    /** Jefe 3: velo del eco, se teletransporta y dispara. */
    public static final class VeloDelEco implements BossCreator {
        @Override
        public Boss create() {
            return new Boss(2, "Velo del Eco", 40, 14, FormKind.SOMBRA, 0.5, 0,
                    new SombraForm(1.5, List.of(teleportShot(3, 0.3, 85), radial(10, 70))),
                    new SlimeForm(1.8, List.of(radial(12, 70), aimed(5, 0.5, 85))));
        }
    }

    /** Jefe 4: hidra sombría con disparos en espiral y órbitas de energía. */
    public static final class HidraSombria implements BossCreator {
        @Override
        public Boss create() {
            return new Boss(3, "Hidra Sombria", 48, 18, FormKind.SOMBRA, 0.45, 0,
                    new SombraForm(1.0, List.of(spiral(8, 70), aimed(3, 0.3, 85))),
                    new SlimeForm(1.4, List.of(summon(2), spiral(8, 70))));
        }
    }

    /** Jefe 5: rey informe que alterna sombra y slime cada 7 s. */
    public static final class ReyInforme implements BossCreator {
        @Override
        public Boss create() {
            return new Boss(4, "Rey Informe", 70, 20, FormKind.SOMBRA, 0, 7,
                    new SombraForm(1.0, List.of(teleportShot(3, 0.3, 90), spiral(10, 75), dash(150, 0.45))),
                    new SlimeForm(1.4, List.of(radial(12, 70), summon(2), aimed(5, 0.5, 90))));
        }
    }
}

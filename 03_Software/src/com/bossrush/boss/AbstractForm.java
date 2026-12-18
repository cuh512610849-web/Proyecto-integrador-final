package com.bossrush.boss;

import java.util.List;

/** Base común: ciclo de estrategias de ataque e intervalo configurables por jefe. */
abstract class AbstractForm implements BossForm {
    private final double interval;
    private final List<AttackPattern> patterns;
    private int next;

    protected AbstractForm(double interval, List<AttackPattern> patterns) {
        this.interval = interval;
        this.patterns = List.copyOf(patterns);
    }

    @Override
    public void enter(Boss boss) {
        next = 0;
    }

    @Override
    public double attackInterval() {
        return interval;
    }

    @Override
    public AttackPattern nextPattern() {
        return patterns.get(next++ % patterns.size());
    }
}
